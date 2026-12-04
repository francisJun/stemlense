# STEMLens

<div align="center">
  <img src="docs/assets/logo.png" alt="STEMLens Logo" width="128" />
  <br />
  <br />

  [![Kotlin Multiplatform](https://img.shields.io/badge/Kotlin-Multiplatform-7F52FF?style=for-the-badge&logo=kotlin)](https://kotlinlang.org/docs/multiplatform.html)
  ![Compose Multiplatform](https://img.shields.io/badge/Compose-Multiplatform-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white)
  ![Android](https://img.shields.io/badge/Android-3DDC84?style=for-the-badge&logo=android&logoColor=white)
  ![iOS](https://img.shields.io/badge/iOS-000000?style=for-the-badge&logo=apple&logoColor=white)
</div>

<div align="center">
  <h3>See Science Come Alive</h3>
  <p>An interactive AI-powered STEM learning companion for Android and iOS built with Kotlin Multiplatform &amp; Compose Multiplatform</p>
</div>

<br />

**STEMLens** turns everyday scientific objects and textbook diagrams into living, talking STEM characters. Point your camera at a heart diagram, microscope, circuit, plant, or molecule—or explore six ready-to-use specimens right out of the box—and STEMLens brings it to life so learners can tilt and inspect it, talk to it by voice or text, explore its parts, and test their understanding with conceptual quizzes.

> [!NOTE]
> **Built with the KMP Contest Starter Kit:** This project is built on top of the [Kotlin Multiplatform Contest Starter Kit](https://kotlinfoundation.org/kmp-contest-starter-kit-documentation) and customized end-to-end for STEMLens's mobile camera, on-device vision segmentation, Firebase AI Logic, expressive regional-accent speech, and interactive learning experience.

---

## 🎥 Video Demo

> [!TIP]
> Add your 3-minute screencast link here before submission (e.g., Google Drive or YouTube) demonstrating STEMLens on Android & iOS.

---

## 🧪 Judge's Walkthrough

Follow this quick flow to experience the core features of **STEMLens**:

1. **Explore Out of the Box (No Camera Required)**:
   - Open the **Explore** tab and tap any of the 6 curated specimens (*Human Heart*, *Compound Microscope*, *Simple Circuit*, *Water Molecule*, *Optical Prism*, or *Planetary Gear Set*).
   - Notice how each specimen opens immediately with its own character persona, voice, regional accent, structured study notes, and built-in offline quiz.
2. **Talk to the Subject**:
   - On the **Talk** tab, tap the speaker icon to hear the character introduce itself in its assigned voice and accent (for example, *Cor the Human Heart* in **Ghanaian English** or *Opti the Microscope* in **British English**), watching the object move in sync with the audio.
   - Ask a follow-up question by typing or tapping the microphone icon, or tap a suggested question chip.
   - Switch between **Character mode** and **AI Tutor mode**, or change explanation depth (**Simple**, **Standard**, **Advanced**).
3. **Inspect & Test Understanding**:
   - Switch to the **Learn** tab to explore verified scientific facts, clearly labeled analogies, and expandable structural components.
   - Switch to the **Quiz** tab to take a conceptual multiple-choice check with instant explanations and concept-level feedback.
4. **Scan Your Own STEM Object**:
   - Return to **Home** and tap **Open STEM Scanner**.
   - Center any textbook diagram or real-world object inside the viewfinder frame and capture. STEMLens separates the subject from its background on-device while identifying it and building its interactive learning session.
5. **Customize Learning & Voices**:
   - Open **Settings** to change **Learning Level**, toggle **Enable AI-powered text-to-speech**, choose a preferred **Character Accent** (including Ghanaian, British, American, Nigerian, Kenyan, Indian, and Australian English), adjust speech speed, or enable **Reduce motion**.
   - Visit **History** to revisit any past scanned subject offline.

---

## ✨ Key Features

### 1. Interactive STEM Scanner & Foreground Cutout
- Guided camera viewfinder (**CameraX** on Android, **AVFoundation** on iOS) with upright orientation handling and frame-aligned cropping.
- On-device foreground segmentation (**Google ML Kit** on Android, **Apple Vision** on iOS 17+) isolates the scanned subject over its scene with touch-drag parallax and audio-synced speaking motion.

### 2. Unique Character Personalities & Regional Accents
- Every subject becomes a distinct first-person educational character with its own personality, voice identity, and regional accent (including **Ghanaian English** `en-GH`).
- Powered by **Firebase AI Logic** (`gemini-3.5-flash-lite` for vision/chat/quizzes and `gemini-3.8-flash-lite-tts` for expressive AI voices), with local WAV audio caching and character-matched on-device TTS fallback.

### 3. Accuracy-First Learning (Talk, Learn & Quiz)
- Separates honest vision identification (with confidence & uncertainty notes), verified scientific facts, simplified analogies, and real structural components.
- Learners can switch between **Character mode** and **AI Tutor mode** and tailor explanation depth (**Simple**, **Standard**, **Advanced**).

### 4. Ready Out of the Box & Offline-Friendly
- Ships with **6 pre-scanned specimens** and built-in offline conceptual quizzes so learners can start immediately.
- All sessions, chat transcripts, quiz attempts, and generated voice clips are stored locally on device via **Room 3** and local cache.

---

## 🛠️ Tech Stack & KMP Architecture

| Layer | Technology |
|-------|------------|
| **Language** | Kotlin 2.4 (Kotlin Multiplatform) |
| **Platforms** | Android & iOS |
| **UI** | Compose Multiplatform (Material 3) |
| **Navigation** | Jetpack Navigation 3 (multiplatform, per-tab back stacks) |
| **Local Database** | Room 3 KMP (SQLite bundled) |
| **Preferences** | DataStore Preferences (multiplatform) |
| **Dependency Injection** | Koin Multiplatform |
| **AI & Voice** | Firebase AI Logic (Gemini), Android `TextToSpeech` / `SpeechRecognizer`, Apple `AVSpeechSynthesizer` / `SFSpeechRecognizer` |
| **Camera & Vision** | CameraX + ML Kit Subject Segmentation (Android), AVFoundation + Apple Vision (iOS) |
| **Image Loading** | Coil 3 |
| **Code Quality** | Spotless + ktlint |

### Project Structure

```text
MobileApp/
├── androidApp/                 # Android entry point, adaptive icons, splash theme, permissions
├── iosApp/                     # Xcode SwiftUI host + Swift bridges (FirebaseAI, Vision, AVFoundation)
├── designsystem/               # Shared Compose theme (STEMLens teal-slate palette, Poppins typography)
└── shared/
    └── src/
        ├── commonMain/         # Shared KMP business logic & Compose Multiplatform UI:
        │   ├── domain/model/   #   StemCategory, LearnerLevel, CharacterVoiceProfile, StemSession, ChatMessage, QuizModels
        │   ├── data/
        │   │   ├── source/ai/  #   StemAiService, StemPromptBuilder, StemAiResponseParser
        │   │   ├── source/local/ # Room 3 AppDatabase (v3), DAOs, Entities, PreScannedStemCatalog
        │   │   ├── source/segmentation/ # SubjectSegmenter contract
        │   │   ├── source/speech/       # TextToSpeechEngine (with speechLevel) & SpeechToTextEngine
        │   │   └── repository/ #   StemSessionRepository, StemChatRepository, StemQuizRepository, StemPreferencesRepository
        │   └── presentation/
        │       ├── components/ #   FloatingSubject25DCanvas, NativeCameraViewfinder, StemImageResolver
        │       ├── navigation/ #   Navigation 3 Routes, Navigator, 4-tab AppNavigation
        │       └── screens/    #   stemhome, explore, history, settings, scan, learning
        ├── androidMain/        # Firebase AI Logic, ML Kit, CameraX, Android TTS (WAV cache + RMS sync) & SpeechRecognizer
        └── iosMain/            # Kotlin/Native AVSpeechSynthesizer & SFSpeechRecognizer + SwiftLibDependencyFactory bridges
```

---

## 🚀 How to Run

> [!NOTE]
> **Ready to run out of the box:** All required service configurations are preconfigured in this repository—no API key setup or external account creation is needed.

### Prerequisites
- **Android Studio** (Ladybug or newer) with KMP support
- **Xcode 16+** on macOS (for iOS)
- **JDK 17+** (Gradle automatically provisions toolchains via foojay)

### 1. Clone the Repository
```bash
git clone <your-repo-url>
cd MobileApp
```

### 🤖 Android
Open the `MobileApp/` directory in **Android Studio**, select the `androidApp` run configuration, and click **Run** on an Android device or emulator.

*Or build and install from the command line (inside `MobileApp/`):*
```bash
./gradlew :androidApp:installDebug
```

To build the debug APK without installing:
```bash
./gradlew :androidApp:assembleDebug
```

### 🍎 iOS
1. Open `MobileApp/iosApp/iosApp.xcodeproj` in **Xcode**.
2. Select your Signing Team under **Signing & Capabilities** (if running on a physical device).
3. Choose an iPhone Simulator or physical iOS 17+ device and click **Run (▶️)**.

---

## 🔧 Troubleshooting

- **Gradle sync issues**: Run `./gradlew spotlessCheck` or `./gradlew :androidApp:assembleDebug` from `MobileApp/` to verify the toolchain and dependencies.
- **Camera or microphone prompts**: Grant camera and microphone permissions when prompted to test live scanning and voice questions. All 6 **Explore** specimens, study notes, and built-in quizzes also work without camera access.
- **Temporary AI rate limit**: If the free-tier AI quota is temporarily busy, wait a few seconds and retry—previously visited chats, **Learn** notes, and built-in **Quiz** decks remain available offline.
