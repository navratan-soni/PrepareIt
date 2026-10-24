# StudyMind AI (PrepareIt)

Offline, on-device AI study assistant for Android. All AI inference runs locally on the device — no cloud AI APIs, no remote inference, no API keys at runtime.

> **Current state:** the on-device inference layer is implemented and verified end-to-end, including a fully offline (airplane-mode) run. Document import, OCR/PDF handling, flashcards, quizzes, and Room persistence are not implemented yet.

---

## Verified on-device inference

| Check | Result |
|---|---|
| Runtime integration compiles & links | `./gradlew :app:assembleDebug` succeeds |
| Model loads on device from a local file | loaded from `/data/local/tmp/llm/model.task` |
| On-device text generation (not mocked) | real model response produced |
| Runs with no network | re-verified with the device in airplane mode |

**Test environment:** Android emulator, API 37, `arm64-v8a`, ~4 GB RAM (Apple-silicon host).
**Automated check:** `app/src/androidTest/.../LocalInferenceSmokeTest.kt`.

Example prompt -> model output captured from logcat:

```
Prompt:   In one sentence, what is a Kotlin coroutine?
Response: A Kotlin coroutine is a runtime model that provides a flexible, asynchronous,
          and non-blocking execution model for tasks, enabling developers to write code
          that can handle multiple operations concurrently without the need for threads
          explicitly.
```

Emulators are not an officially supported inference target for the runtime, so treat emulator timings as indicative only; benchmark on a physical device.

---

## Technology

- **Inference runtime:** MediaPipe LLM Inference API — `com.google.mediapipe:tasks-genai:0.10.35`. API: `LlmInference.createFromOptions(...)` -> `generateResponse(prompt)`.
- **Model format:** `.task` (LiteRT bundle), loaded from an absolute on-device file path.
- **Model:** Gemma 3 1B IT, 4-bit — [`litert-community/Gemma3-1B-IT`](https://huggingface.co/litert-community/Gemma3-1B-IT) (~650 MB). Gated: requires a Hugging Face login and acceptance of the Gemma license before download. The download token is a development-time credential only; it is never used at runtime and inference is fully local.

An ungated small model ([`litert-community/Qwen2.5-0.5B-Instruct`](https://huggingface.co/litert-community/Qwen2.5-0.5B-Instruct), `.task` q8) can be used to exercise the runtime without a token. The app code and runtime are identical for either model; swapping models requires no code change (see `ModelSource`).

### Image/multimodal support
The current implementation covers text-to-text inference. Image understanding requires a vision-capable model and the image/session APIs, and must be validated separately before the app relies on it. OCR plus text generation is the reliable primary path for text-heavy material in the meantime.

---

## Architecture

The inference stack is isolated behind small interfaces in `app/src/main/java/com/navratan/prepareit/ai/`, so the delivery mechanism and runtime can change without affecting UI or study-generation logic:

- `LocalInferenceEngine` — runtime-agnostic inference contract (`initialize` / `generateText` / `close`).
- `MediaPipeInferenceEngine` — the MediaPipe implementation.
- `ModelSource` — resolves *where* the model file comes from.
  - `DevicePathModelSource` resolves a model provisioned to `/data/local/tmp/llm/model.task` (development workflow).
  - Alternative sources (copying the model out of packaged assets, or resolving a downloaded and integrity-checked file) implement the same interface without changing callers.
- `LocalModelManager` — owns the lifecycle and exposes explicit states: `NotInitialized -> Initializing -> Ready -> Generating / Error`. Initializes once; no per-request reloads.

---

## Build and run

Prerequisites: Android SDK, JDK 17, an `arm64-v8a` device or emulator with >=4 GB RAM.

1. **Provision a `.task` model to the device.** Use the helper script:
   ```bash
   # Gemma (gated): accept the license on Hugging Face, create a read token, then:
   HF_TOKEN=hf_xxx ./scripts/provision_model.sh gemma

   # or a local file you downloaded in the browser:
   ./scripts/provision_model.sh /path/to/model.task

   # or the ungated validation model (no token needed):
   ./scripts/provision_model.sh qwen
   ```
   The script downloads/locates the model and pushes it to `/data/local/tmp/llm/model.task`.

2. **Build & install:**
   ```bash
   ./gradlew :app:assembleDebug
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

3. **Run the screen:** launch the app, tap **Load model**, then **Run inference**.

4. **Run the integration test:**
   ```bash
   ./gradlew :app:connectedDebugAndroidTest \
     -Pandroid.testInstrumentationRunnerArguments.class=com.navratan.prepareit.LocalInferenceSmokeTest
   ```

5. **Verify offline:** enable airplane mode on the device and repeat step 3 or 4.

---

## Model licensing

Gemma models are distributed under the [Gemma Terms of Use](https://ai.google.dev/gemma/terms). Review and accept the terms before downloading or distributing the weights. The weights are not committed to this repository.

---

## Known limitations

- Only text generation is implemented and verified; multimodal (image) inference is not.
- The model is provisioned to a device path for development. Packaging the model with the application (bundling in assets or a verified download flow) is not implemented.
- Inference has been validated on an emulator; a physical-device run is recommended before quoting performance.
- Application features (document import, PDF/OCR, flashcards, quizzes, summaries, Room persistence) are not implemented yet.
