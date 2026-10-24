package com.navratan.prepareit.ui

import android.net.Uri
import com.navratan.prepareit.data.extract.DocumentType

/** Navigation routes for the app. */
object Destinations {
    const val HOME = "home"
    const val RESOURCES = "resources"
    const val ACTIVITY = "activity"

    const val ADD_RESOURCE = "add_resource"

    const val ARG_RESOURCE_ID = "resourceId"
    const val RESOURCE_DETAIL = "resource/{$ARG_RESOURCE_ID}"
    fun resourceDetailRoute(resourceId: Long) = "resource/$resourceId"

    const val IMPORT_ARG_TYPE = "type"
    const val IMPORT = "import/{$IMPORT_ARG_TYPE}"
    fun importRoute(type: GenerationType) = "import/${type.name}"

    const val ARG_TYPE = "type"
    const val ARG_KIND = "kind"
    const val ARG_URI = "uri"
    const val ARG_ID = "id"
    const val PROCESSING = "processing/{$ARG_TYPE}/{$ARG_KIND}/{$ARG_URI}"
    fun processingRoute(type: GenerationType, kind: DocumentType, uri: Uri) =
        "processing/${type.name}/${kind.name}/${Uri.encode(uri.toString())}"

    const val MODEL_CHECK = "model_check"

    const val RESULTS = "results/{$ARG_TYPE}"
    fun resultsRoute(type: GenerationType) = "results/${type.name}"

    const val SAVED_DETAIL = "saved/{$ARG_KIND}/{$ARG_ID}"
    fun savedDetailRoute(kind: String, id: Long) = "saved/$kind/$id"
}
