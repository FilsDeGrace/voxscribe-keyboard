# Voxscribe Android: repository research and technical direction

Research snapshot: 18 December 2026. This is an implementation note for the Voxscribe project, not a claim that any third-party source has been copied into this codebase.

## 1. Current codebase assessment

The original `voxscribe-keyboard` repository is a small native Android `InputMethodService` proof of concept. It correctly demonstrates cursor insertion with `InputConnection.commitText()`. It does not yet record audio or transcribe it. The current build remains deliberately permission-light: no microphone or network permission is requested.

The v0.2.0 update improves the app identity and the first-use experience, makes keyboard enablement/selection visible, and adds a working number/symbol page. It does not pretend to be a speech-to-text keyboard yet.

## 2. Open-source projects worth studying

### FUTO Voice Input — closest speech-input reference

Repository: https://github.com/futo-org/voice-input

FUTO Voice Input is a dedicated Android speech-to-text app designed to integrate with other keyboards and apps. Its public README describes two integration paths: the Android `android.speech.action.RECOGNIZE_SPEECH` intent and an IME subtype with `voice` mode. The project notes that keyboard compatibility varies: HeliBoard, FlorisBoard, AnySoftKeyboard, Unexpected Keyboard and AOSP-derived keyboards are listed as supported, while Gboard and Samsung Keyboard are listed as incompatible with third-party voice providers in the documented setup.

**What to borrow conceptually:** a clear separation between keyboard UI and speech-recognition engine; an explicit, user-started dictation session; a replaceable recognition backend; and compatibility testing across keyboard/editor combinations.

**What not to assume:** the old `abb128/whispervoiceinput` repository is only an early proof of concept. Use the current `futo-org/voice-input` project as the reference point. Do not copy source until its current license and the exact files to reuse have been reviewed.

### HeliBoard — keyboard ergonomics and mature IME patterns

Repository: https://github.com/HeliBorg/HeliBoard

HeliBoard is based on AOSP/OpenBoard and describes itself as privacy-conscious and offline-first. Its feature set includes customizable layouts, dictionaries, spell-check suggestions, emoji search, multilingual input, clipboard history and one-handed/split layouts.

**What to borrow conceptually:** a keyboard should be treated as a real input product, not only a microphone button. Layout handling, editor actions, accessibility, language behavior, and editor compatibility need their own design and test plan.

**Caution:** HeliBoard is a much larger keyboard codebase. Importing or forking it would materially change the project's scope and licensing obligations. For now, study its IME architecture and user experience rather than transplanting its implementation.

### FlorisBoard — Kotlin architecture reference

Repository: https://github.com/florisboard/florisboard

FlorisBoard is a Kotlin-based open-source Android keyboard. Its repository is useful for studying how a more complete keyboard divides input handling, layouts, settings and extensions.

**What to borrow conceptually:** separate the keyboard's visual layout from key actions, keep preferences out of the IME rendering code, and make layouts/configuration independently testable.

### HeliMic — interesting multi-provider ASR experiment

Repository: https://github.com/Duro02/HeliMic

HeliMic describes itself as a HeliBoard fork with traditional typing and configurable speech-recognition endpoints. It is a useful research lead for a provider-adapter approach. Its repository exposes a `LICENSE-CC-BY-SA-4.0` file name, so review the actual license and compatibility implications before reusing any source. It is not treated as a dependency in this release.

## 3. Android speech constraints that shape the design

Android's `SpeechRecognizer` requires the `RECORD_AUDIO` permission. Its API methods are main-thread APIs, and recognizer instances must be destroyed when no longer needed. Android's reference warns that implementations may stream audio to remote servers and that the API is not designed for continuous recognition.

On Android 14 and later, a microphone foreground service has additional declaration and permission requirements. The microphone foreground-service type requires `FOREGROUND_SERVICE_MICROPHONE` plus a granted `RECORD_AUDIO` permission, and microphone services are constrained by while-in-use permission rules. This rules out casually starting a background recorder from an invisible keyboard service.

**Design consequence:** request microphone permission from the visible Voxscribe app first; only start capture after an explicit user action while the keyboard is in use; show a visible recording state; stop/release the recorder on cancellation, editor changes and service teardown; do not record in the background without a separately justified foreground-service design.

## 4. Puter transcription integration

Puter's current `puter.ai.speech2txt()` documentation accepts audio as a `File`, `Blob`, Puter path, HTTPS URL, or data URL. It supports OpenAI, xAI and Gemini transcription providers, with provider-specific formats, limits and options. Puter.js is documented for JavaScript-capable environments such as websites, Node.js and Workers; it is not a native Kotlin SDK.

**Recommended integration direction:** keep audio capture and editor insertion native, and keep Puter authentication/transcription in a small JavaScript runtime hosted on a trusted HTTPS origin (the existing Voxscribe web app is the natural candidate). Pass only the selected recording bytes to the JS bridge, call `puter.ai.speech2txt()`, return the transcript to the native keyboard, and show an editable preview before committing it to the focused field.

Do not place a Puter auth token in the Android source code, build config, or APK. The bridge must be tested for WebView origin, sign-in persistence, lifecycle, payload size and network failure. Use short chunks for long dictations and clean up temporary audio after the result is handled.

## 5. Recommended implementation sequence

1. **Keyboard foundation (this release):** branded icon, setup state, dependable basic typing, number/symbol toggle, secure-field guard.
2. **Audio capture:** permission request from the visible app, native recorder abstraction, explicit start/stop/cancel, recording indicator and recoverable errors.
3. **Puter bridge:** authenticate on the Voxscribe HTTPS origin, send an audio `Blob`/data URL to `puter.ai.speech2txt()`, and return structured result/error messages.
4. **Transcript review:** preview/edit, insert at cursor, retry, copy, and cancel. Never silently inject a transcript before the user can review it.
5. **Second-brain handoff:** optionally save the recording/transcript to a chosen Voxscribe project after the user opts in.
6. **Keyboard maturity:** suggestions, autocorrect, multilingual layouts, clipboard, accessibility, performance and compatibility testing.

## 6. Minimum QA matrix for the next voice-enabled build

- Android 8, 11, 13, 14 and current Android release where practical.
- Voxscribe selected and not selected; permission granted, denied and permanently denied.
- Normal text, multiline text, search field, email field, numeric field, password field and app-specific custom editors.
- Short dictation, long dictation, silence, noisy room, cancellation, app backgrounding and network loss.
- WhatsApp, Telegram, browser address/search fields, notes app and the in-app test field.
- Confirm no audio remains after cancellation or transcription unless the user explicitly saves it.

## 7. Sources

- FUTO Voice Input README: https://github.com/futo-org/voice-input
- HeliBoard repository: https://github.com/HeliBorg/HeliBoard
- FlorisBoard repository: https://github.com/florisboard/florisboard
- HeliMic repository: https://github.com/Duro02/HeliMic
- Android SpeechRecognizer API: https://developer.android.com/reference/android/speech/SpeechRecognizer
- Android microphone foreground-service requirements: https://developer.android.com/develop/background-work/services/fgs/service-types#microphone
- Puter speech-to-text API: https://docs.puter.com/AI/speech2txt/
- Puter supported platforms: https://docs.puter.com/supported-platforms/
