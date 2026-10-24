package com.navratan.prepareit.data

import android.content.Context
import com.navratan.prepareit.data.db.StudyDatabase

/** Provides a single [StudyRepository] (and its Room database) for the whole process. */
object DataGraph {

    @Volatile
    private var repository: StudyRepository? = null

    fun studyRepository(context: Context): StudyRepository =
        repository ?: synchronized(this) {
            repository ?: StudyRepository(StudyDatabase.get(context).studyDao())
                .also { repository = it }
        }
}
