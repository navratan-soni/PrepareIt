# StudyMind AI

**Turn photos of your notes, textbook pages, and PDFs into flashcards, quizzes, and summaries — with AI that runs entirely on your Android device, no internet required.**

![Home](docs/screenshots/home.png)

---

## Problem statement

Students revise from messy, scattered material — handwritten notes, photographed textbook pages, and PDFs. Turning that into active-recall study aids (flashcards, quizzes) is slow and manual. Cloud AI study tools exist, but they require an internet connection, send private study material to third-party servers, and often sit behind paywalls or API keys.

**StudyMind AI** removes those barriers: import a photo or PDF, and an on-device AI model generates flashcards, multiple-choice quizzes, and summaries locally — privately, offline, and for free.

## How it fits OpenSTEM

StudyMind AI is an open-source **education** tool for STEM learners:

- **Accessible & equitable** — works with no data plan, on a plane, in a lab, or anywhere connectivity is poor or costly. All inference is on-device.
- **Private by design** — study material never leaves the phone; there is no cloud backend and no analytics on document contents.
- **Open** — the app is Apache-2.0 licensed and built on open-weight models and open-source libraries (credited below), so it can be studied, extended, and reused.

## What it does

- 📷 **Import** a photo (Android Photo Picker) or a **PDF** (document picker), with an in-app preview.
- 🔎 **Extract text on-device** — OCR for images and scanned pages (ML Kit), direct text extraction for text PDFs (PdfBox). You can review and edit the extracted text before generating.
- 🧠 **Generate on-device** — flashcards, multiple-choice quizzes, and summaries from the extracted text, grounded in the source material.
- 🃏 **Study** — flip through flashcards, take interactive quizzes (with explanations and scoring), and copy summaries.
- 💾 **Save & revisit** — persist decks, quizzes, and summaries locally (Room); reopen decks, retake quizzes, and keep your scores across restarts.

![Review extracted text (offline)](docs/screenshots/review-ocr.png)
![Generated flashcard (offline)](docs/screenshots/flashcards.png)
![Saved library](docs/screenshots/saved-deck.png)

## Model / harness used

- **Model:** Gemma 3 1B IT (4-bit, `.task`) — open-weight, by Google.
  [litert-community/Gemma3-1B-IT](https://huggingface.co/litert-community/Gemma3-1B-IT) · [Gemma Terms of Use](https://ai.google.dev/gemma/terms)
- **Inference harness:** [MediaPipe LLM Inference API](https://ai.google.dev/edge/mediapipe/solutions/genai/llm_inference/android) (`com.google.mediapipe:tasks-genai`) — runs the model fully on-device (CPU), no network.
- **OCR:** [ML Kit Text Recognition](https://developers.google.com/ml-kit/vision/text-recognition/v2) (Latin model bundled in the APK, on-device).

> Verified running **fully offline** (airplane mode) on an `arm64-v8a` Android device/emulator.

## Track(s)

- **On-device / open-weight AI (Gemma)** — the defining feature is that all AI inference runs locally using an open-weight Gemma model, with no cloud API.

> _Note: confirm the exact track name(s) on the MLH event page and update this section before submission._

## Tech stack

- **Language:** Kotlin
- **UI:** Jetpack Compose (Material 3), Navigation Compose
- **Architecture:** MVVM, coroutines + Flow; inference isolated behind a `LocalInferenceEngine` interface and a `ModelSource` abstraction (so the model source/runtime can change without touching UI or generation logic)
- **On-device AI:** MediaPipe LLM Inference (Gemma 3 1B), ML Kit Text Recognition (OCR)
- **Documents:** Android Photo Picker, Storage Access Framework, PdfBox-Android, Android `PdfRenderer`
- **Persistence:** Room (KSP)
- **Min / target / compile SDK:** 26 / 36 / 37

## Project structure

```
app/src/main/java/com/navratan/prepareit/
  ai/        LocalInferenceEngine, MediaPipeInferenceEngine, ModelSource, LocalModelManager, AiGraph
  data/      DocumentContentExtractor (OCR/PDF), Room db + StudyRepository, DataGraph
  study/     PromptBuilder, ModelOutputParser, ModelOutputValidator, StudyGenerator
  ui/        home, importdoc, processing, generation, saved, model (Compose screens + view models)
```

## Setup and run

Prerequisites: Android Studio / Android SDK, JDK 17, and an `arm64-v8a` device or emulator with ≥ 4 GB RAM.

1. **Provision the model to the device** (development workflow). The model is Gemma-licensed, so accept the license once on Hugging Face, then use the helper script:
   ```bash
   # Gemma 3 1B (gated): accept the license, create a read token, then:
   HF_TOKEN=hf_xxx ./scripts/provision_model.sh gemma
   # or pass a .task file you downloaded in the browser:
   ./scripts/provision_model.sh /path/to/model.task
   ```
   This pushes the model to `/data/local/tmp/llm/model.task`.

2. **Build & install:**
   ```bash
   ./gradlew :app:assembleDebug
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```

3. **Use it:** launch the app → Create Flashcards / Quiz / Summary → import a photo or PDF → review the text → Generate.

4. **Tests:**
   ```bash
   ./gradlew :app:testDebugUnitTest          # parser/validator unit tests
   ./gradlew :app:connectedDebugAndroidTest  # on-device inference, OCR/PDF, persistence
   ```

## Open-source credits & licenses

| Component | Purpose | License |
|---|---|---|
| [Gemma 3 1B IT](https://huggingface.co/litert-community/Gemma3-1B-IT) | On-device LLM | [Gemma Terms of Use](https://ai.google.dev/gemma/terms) |
| MediaPipe `tasks-genai` | On-device LLM inference | Apache-2.0 |
| ML Kit Text Recognition | On-device OCR | Google ML Kit Terms (free, on-device) |
| [PdfBox-Android](https://github.com/TomRoush/PdfBox-Android) | PDF text extraction | Apache-2.0 |
| AndroidX / Jetpack Compose / Navigation / Room / Lifecycle | App framework & UI | Apache-2.0 |
| Kotlin stdlib & coroutines | Language & async | Apache-2.0 |
| org.json | JSON parsing | Public (JSON.org) |
| Poppins & Inter fonts | Typography | SIL Open Font License 1.1 |

Model weights are **not** committed to this repository; see the setup steps to provision them.

## Known limitations

- Runs on-device text generation with Gemma 3 1B; output quality is bounded by the small model, so generation is validated and malformed items are discarded rather than shown.
- Image **understanding** uses OCR (text), not vision; diagrams are not interpreted. Multimodal vision is a possible future upgrade.
- The model is provisioned via `adb push` for development; bundling it in the APK (or an in-app download) is future work.
- Verified on an emulator and `arm64-v8a`; benchmark on a physical device before quoting performance.

## License

Licensed under the **Apache License 2.0** — see [LICENSE](LICENSE).
Copyright 2026 Navratan Soni.
