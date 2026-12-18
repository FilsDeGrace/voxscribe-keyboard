# Voxscribe Keyboard — Android foundation build 0.2.0

Voxscribe is a voice-first Android keyboard project. This release improves the native app shell and keyboard usability while keeping the current build honest about what is and is not implemented.

## Included in 0.2.0

- Branded adaptive launcher icon and in-app/keyboard mark.
- New onboarding screen with live checks for whether Voxscribe is enabled and selected.
- Clear enable/select actions and a cursor-insertion test field.
- Cleaner keyboard header and more consistent action controls.
- Functional `?123` / `ABC` symbol-page toggle.
- Existing cursor insertion via `InputConnection.commitText()`.
- Secure-field guard remains in place for the sample insertion action.
- Android SDK setup workflow remains on `android-actions/setup-android@v4`.
- The Kotlin `keyButton` parameter is named `textColor`, avoiding the previous `Button.text` name collision.

## Not in this build yet

- Microphone permission or audio capture.
- Puter.js sign-in or speech-to-text.
- Editable transcript review and voice-result insertion.
- Recording library / project sync with the Voxscribe second-brain workspace.
- Autocorrect, suggestions, glide typing, emoji panel, clipboard history, or multilingual layouts.

The sample action is only a keyboard insertion test. It is not voice transcription.

## Build with GitHub Actions

The included workflow builds a debug APK on each push to `main` or `master`, and also supports manual runs.

1. Push this project to your GitHub repository.
2. Open **Actions** and choose **Build Voxscribe Keyboard APK**.
3. Open the successful run and download the `voxscribe-keyboard-debug` artifact.
4. Extract the artifact ZIP and install `app-debug.apk` on Android.

The workflow uses JDK 17, Android SDK platform 36, Android Gradle Plugin 8.13.2, Kotlin 2.2.21, and Gradle 8.13. It produces a debug APK, not a Play Store-signed release.

## Enable and test

1. Open **Voxscribe** from the launcher.
2. Tap **Enable Voxscribe Keyboard** and enable it in Android settings.
3. Return to Voxscribe and tap **Choose Voxscribe Keyboard**.
4. Select Voxscribe in Android's keyboard picker.
5. Tap the test field and position the cursor.
6. Tap **Insert sample text** on the keyboard. Confirm that it inserts at the cursor.
7. Use `?123` to open the symbols/numbers page and `ABC` to return.
8. Test in ordinary text fields in other apps. Password fields should not expose the sample insertion action.

## Privacy

This build requests no microphone, network, contacts, accessibility, or overlay permissions. It does not record audio or inspect surrounding text. The sample sentence is inserted only when the user explicitly taps the sample button.
