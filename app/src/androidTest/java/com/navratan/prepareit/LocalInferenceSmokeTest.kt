package com.navratan.prepareit

import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.navratan.prepareit.ai.DevicePathModelSource
import com.navratan.prepareit.ai.MediaPipeInferenceEngine
import com.navratan.prepareit.ai.SharedModelStore
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Integration test: loads the locally provisioned model and runs an on-device
 * generation. Requires a `.task` model present on the device in the shared folder at
 * [SharedModelStore.displayPath] (models/gemma; see README). No network is used.
 */
@RunWith(AndroidJUnit4::class)
class LocalInferenceSmokeTest {

    @Test
    fun loadsModelAndGeneratesRealResponse() = runBlocking {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val engine = MediaPipeInferenceEngine(context)

        val modelPath = DevicePathModelSource().resolveModelPath()
        Log.i(TAG, "Loading model from $modelPath")
        engine.initialize(modelPath)
        assertTrue("Engine should be ready after initialize", engine.isReady)

        val response = engine.generateText("In one sentence, what is a Kotlin coroutine?")
        Log.i(TAG, "MODEL_RESPONSE_START>>>$response<<<MODEL_RESPONSE_END")

        assertTrue("Model response should not be blank", response.isNotBlank())
        engine.close()
    }

    private companion object {
        const val TAG = "LocalInferenceSmoke"
    }
}
