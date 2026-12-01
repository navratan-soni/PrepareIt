package com.navratan.prepareit.ai

import android.Manifest
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.Settings
import java.io.File

/**
 * The one place on the phone where every app of the organisation finds its models:
 *
 *     /sdcard/Documents/com.navratansoni/models/<family>/<file>
 *     e.g. .../models/gemma/gemma-4-E2B-it.litertlm
 *
 * The folder belongs to no app, so clearing PrepareIt's data or uninstalling it never deletes a
 * model. Models are put there by hand (adb push or a file manager); PrepareIt never copies,
 * imports, or deletes anything in it. This mirrors the convention used by the organisation's other
 * apps (see `peti/orgmodels`), reimplemented here directly because PrepareIt's toolchain (AGP,
 * Kotlin, LiteRT-LM versions) differs from that shared module's requirements.
 */
object SharedModelStore {

    /** Path of the model folder inside shared storage. Same for every app; do not change per app. */
    const val ROOT_RELATIVE = "Documents/com.navratansoni/models"

    /** Family folder that holds Gemma models for PrepareIt. */
    const val GEMMA_FAMILY = "gemma"

    private const val LITERTLM_EXTENSION = "litertlm"
    private const val TASK_EXTENSION = "task"

    /** The model root, for example /storage/emulated/0/Documents/com.navratansoni/models. */
    @Suppress("DEPRECATION")
    fun root(): File = File(Environment.getExternalStorageDirectory(), ROOT_RELATIVE)

    /** The folder for one family, for example ".../models/gemma". */
    fun familyDir(family: String): File = File(root(), family)

    /** Path shown to people, for example "/sdcard/Documents/com.navratansoni/models/gemma". */
    fun displayPath(family: String? = null): String =
        "/sdcard/$ROOT_RELATIVE" + (family?.let { "/$it" } ?: "")

    /** True when this app may currently read the model folder. */
    fun hasStorageAccess(context: Context): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            Environment.isExternalStorageManager()
        } else {
            context.checkSelfPermission(Manifest.permission.READ_EXTERNAL_STORAGE) ==
                PackageManager.PERMISSION_GRANTED
        }

    /**
     * On Android 11+, the Settings screen where the user turns on "All files access" for this
     * app; start it with `startActivity`. Null on older versions, where the app instead requests
     * [Manifest.permission.READ_EXTERNAL_STORAGE] at runtime.
     */
    fun storageAccessIntent(context: Context): Intent? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.R) return null
        val forApp = Intent(Settings.ACTION_MANAGE_APP_ALL_FILES_ACCESS_PERMISSION)
            .setData(Uri.parse("package:${context.packageName}"))
        return if (forApp.resolveActivity(context.packageManager) != null) {
            forApp
        } else {
            Intent(Settings.ACTION_MANAGE_ALL_FILES_ACCESS_PERMISSION)
        }
    }

    /**
     * Picks a readable `.litertlm` file in `models/gemma`, preferring a name containing "e4b",
     * then "e2b", then any other match. Null if the folder is missing, inaccessible, or empty.
     */
    fun findLiteRtModel(): File? = findBestFile(GEMMA_FAMILY, LITERTLM_EXTENSION, listOf("e4b", "e2b"))

    /** Picks a readable `.task` file in `models/gemma`, for the MediaPipe fallback engine. */
    fun findMediaPipeModel(): File? = findBestFile(GEMMA_FAMILY, TASK_EXTENSION)

    private fun findBestFile(family: String, extension: String, preferredTokens: List<String> = emptyList()): File? {
        val candidates = familyDir(family)
            .listFiles { file -> file.isFile && file.canRead() && file.extension.equals(extension, ignoreCase = true) }
            ?.toList()
            .orEmpty()
        if (candidates.isEmpty()) return null
        for (token in preferredTokens) {
            candidates.firstOrNull { it.name.contains(token, ignoreCase = true) }?.let { return it }
        }
        return candidates.first()
    }
}
