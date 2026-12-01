# PrepareIt

**Turn photos of your notes, textbook pages, and PDFs into flashcards and quizzes — with AI that can run entirely on your Android device, no internet required.**

<img src="docs/screenshots/home.png" alt="Home" width="280">

[![License: Apache 2.0](https://img.shields.io/badge/License-Apache_2.0-blue.svg)](LICENSE)
![Platform](https://img.shields.io/badge/platform-Android%2026%2B-green.svg)
![Kotlin](https://img.shields.io/badge/Kotlin-2.2-blueviolet.svg)

---

## Table of contents

- [What it does](#what-it-does)
- [Two AI modes](#two-ai-modes-offline--online)
- [Architecture](#architecture)
- [How the offline (on-device) model works](#how-the-offline-on-device-model-works)
- [How the online (Gemini) mode works](#how-the-online-gemini-mode-works)
- [Setup](#setup)
  - [Common prerequisites](#common-prerequisites)
  - [Enable offline mode](#enable-offline-mode-on-device-model)
  - [Enable online mode](#enable-online-mode-gemini-api)
  - [Switching modes](#switching-modes)
- [Caveats & device requirements](#caveats--device-requirements)
- [Project structure](#project-structure)
- [Build, run & test](#build-run--test)
- [Open-source credits & licenses](#open-source-credits--licenses)
- [License](#license)

---

## What it does

- 📷 **Import** a photo (Android Photo Picker) or a **PDF** (document picker), with an in-app preview.
- 🔎 **Extract text on-device** — OCR for images and scanned pages (ML Kit), direct text extraction for text PDFs (PdfBox). You can review and edit the extracted text before generating.
- 🧠 **Generate** flashcards and multiple-choice quizzes, grounded in the source material — on-device, or via the Gemini API if you opt in.
- 🃏 **Study** — flip through flashcards and take interactive quizzes (with explanations and scoring).
- 💾 **Save & revisit** — persist decks and quizzes locally (Room); reopen decks, retake quizzes, and keep scores across restarts.

<p>
  <img src="docs/screenshots/resource.png" alt="Resource detail" width="16%">
  <img src="docs/screenshots/flashcards.png" alt="Flashcard question" width="16%">
  <img src="docs/screenshots/flashcard-answer.png" alt="Flashcard answer" width="16%">
  <img src="docs/screenshots/quiz.png" alt="Quiz" width="16%">
  <img src="docs/screenshots/review-ocr.png" alt="Review extracted text" width="16%">
  <img src="docs/screenshots/config.png" alt="Config" width="16%">
</p>

---

## Two AI modes (offline & online)

PrepareIt ships with **one stable study-generation pipeline** that can be powered by two interchangeable backends. Only one file — [`AiGraph.kt`](app/src/main/java/com/navratan/prepareit/ai/AiGraph.kt) — decides which one is active; the UI and study logic never change.

| | **Offline — on-device** (default design) | **Online — Gemini API** |
|---|---|---|
| `AiGraph.BACKEND` | `LOCAL` | `GEMINI` |
| Model | Gemma 3 1B (`.task`, MediaPipe) **or** Gemma 4 E2B (`.litertlm`, LiteRT-LM) | Gemma 4 (hosted) |
| Network | **None** — fully offline & private | Required |
| API key | None | `GEMINI_API_KEY` (Google AI Studio) |
| Reads images/PDF directly? | No (text-only engines) | Yes (multimodal) |
| Model delivery | `adb push` to the device | Nothing to install |

Both modes feed the same **on-device text-extraction stage** by default, so your study material is turned into text locally before anything is generated. The online backend can optionally **bypass** extraction and read the raw image/PDF itself (see the diagram below).

---

## Architecture

Editable diagram: **[`docs/architecture.drawio`](docs/architecture.drawio)** (open with [draw.io / diagrams.net](https://app.diagrams.net)).

```mermaid
flowchart TD
    UI["UI (Compose)<br/>Home · Import · Review · Results · Saved · Config"] --> VM["ViewModels<br/>Extraction · Generation · Inference"]
    VM -->|"import image / PDF"| IMP["Photo Picker / PDF picker<br/>(URI + type)"]
    IMP --> DEC{"Direct media?<br/>INTERCEPT_WITH_MLKIT == false<br/>AND backend is multimodal"}

    DEC -->|"No — extract text first<br/>(default, works with any backend)"| EXT["DocumentContentExtractor<br/>(on-device)"]
    EXT --> OCR["ML Kit OCR<br/>images / scanned PDF pages"]
    EXT --> PDF["PdfBox<br/>text PDFs"]
    OCR -->|"extracted text"| SG["StudyGenerator<br/>PromptBuilder → Parser → Validator"]
    PDF -->|"extracted text"| SG
    DEC -->|"Yes — raw image/PDF to the model (Gemini)"| SG

    SG --> AG["AiGraph<br/>BACKEND = LOCAL | GEMINI"]
    AG --> MM["LocalModelManager<br/>(+ ModelSource: lifecycle & state)"]
    MM -->|"LOCAL"| EMP["MediaPipeInferenceEngine<br/>(text-only)"]
    MM -->|"LOCAL"| ELR["LiteRtLmInferenceEngine<br/>(text-only)"]
    MM -->|"GEMINI"| EGM["GeminiInferenceEngine<br/>(multimodal)"]
    EMP --> MT["model.task · Gemma 3 1B<br/>models/gemma · adb push"]
    ELR --> ML["model.litertlm · Gemma 4 E2B<br/>models/gemma · adb push"]
    EGM --> CL["Gemini API (cloud)<br/>Gemma 4 · needs network + key"]

    VM -->|"save / load"| REPO["StudyRepository · Room DB<br/>decks · quizzes · attempts"]
```

**Key seams (why it's easy to extend):**

- **`LocalInferenceEngine`** — the stable runtime interface. MediaPipe, LiteRT-LM, and Gemini all implement it; only multimodal engines set `supportsMedia = true`.
- **`ModelSource`** — decouples *where the model comes from* (a pushed device path, a packaged asset, a downloaded + verified file, or "remote") from how it's loaded.
- **`AiGraph`** — a tiny service locator that loads the model once per process and picks the backend. Swapping backends touches only this file.

---

## How the offline (on-device) model works

With `BACKEND = LOCAL`, generation runs 100% on the phone — no network, nothing leaves the device.

1. **Provisioning.** The model file lives in a shared, app-independent folder at `/sdcard/Documents/com.navratansoni/models/gemma/` and is pushed with `adb` during development (the same folder convention used by the organisation's other apps, so a model survives clearing app data or uninstalling). Weights are **not** committed to the repo. On Android 11+ the app needs "All files access" to read it (the in-app **Config** screen prompts for this); on Android 8–10 it requests the classic storage permission instead.
2. **Engine auto-selection** (`AiGraph.buildModelManager`, via `SharedModelStore`):
   - If a `.litertlm` file exists in `models/gemma/` → **LiteRT-LM** runs **Gemma 4 E2B** (`LiteRtLmInferenceEngine`, CPU backend by default so it also works on emulators; switch to GPU on capable hardware). When more than one is present, a name containing `e4b` is preferred, then `e2b`, then any other.
   - Otherwise, if a `.task` file exists there → **MediaPipe** (`tasks-genai`) runs **Gemma 3 1B** from it (`MediaPipeInferenceEngine`).
3. **Lifecycle.** `LocalModelManager` resolves the path via `ModelSource`, calls `initialize()` **once**, and surfaces `NotInitialized → Initializing → Ready → Generating` to the UI. The model is loaded into memory a single time and shared across screens.
4. **Text in, text out.** On-device engines are **text-only** (`supportsMedia = false`). Imported documents are therefore always turned into text first by the [extraction stage](#architecture) (ML Kit OCR / PdfBox), which you can review and edit, before the prompt is built and run.
5. **Generation.** `StudyGenerator` builds a task-specific prompt (`PromptBuilder`), runs it, then **parses and validates** the output (`ModelOutputParser` → `ModelOutputValidator`). Malformed items are discarded rather than shown, which keeps small-model output trustworthy.

### How the offline engine is chosen (MediaPipe/Gemma 3 1B vs. LiteRT‑LM/Gemma 4)

The choice is made **purely by which model file you pushed** — there is no device-capability or RAM auto-detection in code. In `AiGraph.buildModelManager()`, the app checks for a LiteRT model first and prefers it; otherwise it falls back to the MediaPipe `.task` model:

```kotlin
// AiGraph.kt (BACKEND == LOCAL)
val liteRtModel = SharedModelStore.findLiteRtModel()
if (liteRtModel != null) {
    LocalModelManager(DevicePathModelSource(liteRtModel.absolutePath), LiteRtLmInferenceEngine(appContext))
} else {
    val mediaPipeModel = SharedModelStore.findMediaPipeModel()?.absolutePath ?: DevicePathModelSource.defaultModelPath()
    LocalModelManager(DevicePathModelSource(mediaPipeModel), MediaPipeInferenceEngine(appContext))
}
```

```mermaid
flowchart TD
    A["BACKEND == LOCAL"] --> B{".litertlm in models/gemma/?"}
    B -->|"Yes"| C["LiteRtLmInferenceEngine<br/>Gemma 4 E2B · LiteRT-LM<br/>(you pushed a .litertlm — meant for 8 GB+ devices)"]
    B -->|"No"| D["MediaPipeInferenceEngine<br/>Gemma 3 1B · from model.task<br/>(default fallback)"]
```

So to **use Gemma 4 / LiteRT‑LM**, push a `.litertlm` to `/sdcard/Documents/com.navratansoni/models/gemma/`; to **use Gemma 3 1B / MediaPipe**, push a `.task` there instead and make sure no `.litertlm` is present. The same check drives the model name shown on the in-app **Config** screen.

You can sanity-check the raw model from the in-app **Model check** screen: *Load model* → *Run inference*.

---

## How the online (Gemini) mode works

With `BACKEND = GEMINI`, generation is served by Google's hosted Gemini API (serving Gemma 4). This is an **opt-in** backend for when you want higher quality or multimodal input and have connectivity.

1. **Auth.** `GeminiInferenceEngine` reads `GEMINI_API_KEY` (and optional `GEMINI_MODEL`) from `local.properties` via `BuildConfig`. If the key is blank, initialization fails with a clear message — it never silently calls out.
2. **Transport.** A single-turn `generateContent` request is sent to `https://generativelanguage.googleapis.com/v1beta/models/<model>:generateContent` using `HttpURLConnection` + `org.json` (no client SDK), with a capped `maxOutputTokens` and modest temperature.
3. **Multimodal / direct media.** Because Gemini is multimodal (`supportsMedia = true`), it can read documents directly. When `INTERCEPT_WITH_MLKIT = false` (and the backend is multimodal), `AiGraph.useDirectMedia()` is true and the app sends the **raw image/PDF bytes** (base64 `inline_data`) straight to the model — **bypassing ML Kit/PdfBox**. With a `LOCAL` (text-only) backend this flag is ignored and the app automatically falls back to on-device extraction, so it never breaks.
4. **Same pipeline.** The response flows back through the exact same parser/validator and UI as the offline path.

> 🔒 **Privacy note:** in online mode your study material (text, or the raw image/PDF when direct-media is on) is sent to Google's API. Offline mode keeps everything on the device.

---

## Setup

### Common prerequisites

- Android Studio (latest) / Android SDK, **JDK 17**.
- An Android **26+** device or emulator (`arm64-v8a` strongly recommended for on-device inference).
- `adb` on your `PATH`.

Clone and open the project, then pick **one** of the modes below.

### Enable offline mode (on-device model)

1. **Set the backend** in [`AiGraph.kt`](app/src/main/java/com/navratan/prepareit/ai/AiGraph.kt):
   ```kotlin
   private val BACKEND = Backend.LOCAL
   ```
2. **Provision a model to the device.** Gemma is gated, so accept its license once on Hugging Face, create a read token, then use the helper script:
   ```bash
   # Gemma 3 1B (gated) → pushes model.task (MediaPipe engine)
   HF_TOKEN=hf_xxx ./scripts/provision_model.sh gemma

   # …or a .task file you downloaded yourself:
   ./scripts/provision_model.sh /path/to/model.task

   # …or an ungated tiny model just to validate the pipeline:
   ./scripts/provision_model.sh qwen
   ```
   This pushes to the shared, app-independent folder `/sdcard/Documents/com.navratansoni/models/gemma/model.task` (used by all of the organisation's apps, so the model survives clearing app data or uninstalling). For **Gemma 4 / LiteRT-LM**, push a `.litertlm` file into the same folder instead — the app auto-detects it and prefers it.
   ```bash
   adb shell "mkdir -p /sdcard/Documents/com.navratansoni/models/gemma"
   adb push my-gemma4.litertlm /sdcard/Documents/com.navratansoni/models/gemma/
   ```
   On Android 11+ the app needs "All files access" to read this folder; the in-app **Config** screen shows the current access state and a *Grant access* button that opens the right Settings screen. On Android 8–10 it requests the classic `READ_EXTERNAL_STORAGE` permission instead.
3. **Build, install, use:**
   ```bash
   ./gradlew :app:assembleDebug
   adb install -r app/build/outputs/apk/debug/app-debug.apk
   ```
   Launch → *Create Flashcards / Quiz* → import a photo or PDF → review the text → *Generate*. No network needed.

### Enable online mode (Gemini API)

1. **Set the backend** in `AiGraph.kt`:
   ```kotlin
   private val BACKEND = Backend.GEMINI
   ```
2. **Add your key** to `local.properties` (git-ignored, never committed):
   ```properties
   GEMINI_API_KEY=your_google_ai_studio_key
   # optional override; defaults to gemma-4-26b-a4b-it
   GEMINI_MODEL=gemma-4-26b-a4b-it
   ```
   Get a key from [Google AI Studio](https://aistudio.google.com/app/apikey).
3. **Build & install** (as above). No model push required.
4. **(Optional) direct-media:** keep `INTERCEPT_WITH_MLKIT = false` in `AiGraph.kt` to let Gemini read the raw image/PDF; set it to `true` to force on-device text extraction first.

### Switching modes

Everything is controlled by two constants in `AiGraph.kt`:

| Constant | Values | Effect |
|---|---|---|
| `BACKEND` | `LOCAL` / `GEMINI` | On-device model vs. hosted Gemini |
| `INTERCEPT_WITH_MLKIT` | `true` / `false` | `true` = always extract text on-device first; `false` = send raw media to the model **if** the backend is multimodal (Gemini), else auto-fallback to extraction |

The in-app **Model/Config** screen shows a live snapshot of the active backend, model name, whether network is required, and whether ML Kit is intercepting or media is going direct.

---

## Caveats & device requirements

**Offline model must be pushed.**
The model weights are **not** bundled in the APK or committed to the repo. Until you `adb push` a model into the shared folder at `/sdcard/Documents/com.navratansoni/models/gemma/`, the `LOCAL` backend reports *"Model file not found… Add a Gemma .task or .litertlm model to /sdcard/Documents/com.navratansoni/models/gemma first."* (Bundling in the APK or an in-app download is future work.)

**Device RAM / architecture (on-device inference):**

| Model | Runtime | Rough requirement |
|---|---|---|
| Gemma 3 1B (`.task`, 4-bit) | MediaPipe | `arm64-v8a`, **≈ 4 GB+ RAM** |
| Gemma 4 E2B (`.litertlm`) | LiteRT-LM | **≈ 8 GB+ RAM** recommended |

Loading the model into memory is the heavy step; on a low-RAM device the OS may kill the app (OOM). The first load is the slowest (cold start can take tens of seconds).

**Emulator vs. real device:**

- **Emulators run CPU-only** — there's no OpenCL/GPU driver, so LLM inference uses the CPU backend and is **slow**. Give the AVD plenty of RAM and storage, and expect long generation times. (That's why `LiteRtLmInferenceEngine` defaults to `Backend.CPU()`.)
- Prefer an **`arm64-v8a` emulator image**; `x86_64` images can hit native-library mismatches with on-device LLM runtimes. `adb push` to the shared `models/gemma/` folder works on emulators too.
- **Real devices** are much faster and can use the **GPU backend** (switch `LiteRtLmInferenceEngine`'s `backend` to `Backend.GPU()` on capable hardware). Pushing to the shared folder works on normal, non-rooted devices; you'll still need to grant "All files access" once (Android 11+) or the storage permission (Android 8–10) from the in-app **Config** screen.
- Always **benchmark on a physical device** before quoting performance numbers.

**Gated weights & license.**
Gemma requires accepting the [Gemma Terms of Use](https://ai.google.dev/gemma/terms) on Hugging Face and a read token to download. Model weights are redistributed by you under Gemma's terms, not by this repo.

**Image understanding.**
In offline mode, images are read via **OCR (text)**, not vision — diagrams/figures aren't interpreted. Use online (Gemini) direct-media mode for true image understanding.

---

## Project structure

```
app/src/main/java/com/navratan/prepareit/
  ai/     LocalInferenceEngine · MediaPipeInferenceEngine · LiteRtLmInferenceEngine ·
          GeminiInferenceEngine · LocalModelManager · ModelSource · ModelState · AiGraph
  data/   DocumentContentExtractor (OCR/PDF) · Room db + StudyRepository · DataGraph
  study/  PromptBuilder · ModelOutputParser · ModelOutputValidator · StudyGenerator · StudyModels
  ui/     home · importdoc · processing · generation · saved · model
          + theme/ (design system) + components/ (PrepButton, PrepTopBar, MarkdownText, LottieLoader, …)
docs/     architecture.drawio · screenshots/
scripts/  provision_model.sh
```

---

## Build, run & test

```bash
# Build the debug APK
./gradlew :app:assembleDebug
adb install -r app/build/outputs/apk/debug/app-debug.apk

# Unit tests (prompt builder / parser / validator — pure JVM)
./gradlew :app:testDebugUnitTest

# Instrumented tests (on-device inference, OCR/PDF extraction, Room persistence)
./gradlew :app:connectedDebugAndroidTest
```

---

## Open-source credits & licenses

| Component | Purpose | License |
|---|---|---|
| [Gemma 3 1B IT](https://huggingface.co/litert-community/Gemma3-1B-IT) / Gemma 4 | On-device & hosted LLM | [Gemma Terms of Use](https://ai.google.dev/gemma/terms) |
| MediaPipe `tasks-genai` | On-device LLM inference | Apache-2.0 |
| [LiteRT-LM](https://github.com/google-ai-edge/LiteRT) (`litertlm-android`) | On-device LLM inference | Apache-2.0 |
| Gemini API | Hosted (online) inference | [Google APIs Terms](https://developers.google.com/terms) |
| ML Kit Text Recognition | On-device OCR | Google ML Kit Terms (free, on-device) |
| [PdfBox-Android](https://github.com/TomRoush/PdfBox-Android) | PDF text extraction | Apache-2.0 |
| AndroidX / Jetpack Compose / Navigation / Room / Lifecycle | App framework & UI | Apache-2.0 |
| [Lottie for Compose](https://github.com/airbnb/lottie-android) | Loading animations | Apache-2.0 |
| Kotlin stdlib & coroutines | Language & async | Apache-2.0 |
| org.json | JSON parsing | Public (JSON.org) |
| Poppins & Inter fonts | Typography | SIL Open Font License 1.1 |

Model weights are **not** committed to this repository; see [Setup](#setup) to provision them.

---

## License

Licensed under the **Apache License 2.0** — see [LICENSE](LICENSE).
Copyright 2026 Navratan Soni.
