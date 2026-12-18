# Voxscribe Keyboard — Android IME proof of concept

This is the first native Android companion for Voxscribe. It is intentionally a small, separate project from the existing PWA.

## What this first build proves

- Android registers Voxscribe as a real system Input Method Editor (IME).
- The user can enable it in Android settings and select it from the keyboard picker.
- It provides a basic QWERTY layout, space, punctuation, backspace, enter and keyboard switching.
- The **Insert test transcript** action calls Android's `InputConnection.commitText()` to insert a fixed demo sentence at the focused cursor.
- The voice/demo insertion control is disabled in recognised password fields.

## Explicitly not implemented yet

- Microphone recording or microphone permissions.
- Puter.js authentication or speech transcription.
- Audio file storage or second-brain project sync.
- Floating overlay bubble.
- Number/symbol keyboard page, suggestions, autocorrect or multilingual layouts.

This separation is deliberate: first prove that Android routes text into the correct text field. Then add audio recording; then add Puter transcription and a review-before-insert step.

## Build options

### Option A — Code on the Go (on your Android phone)

1. Install the current **Code on the Go** release from https://appdevforall.org/code-on-the-go/ . It is the actively maintained successor to AndroidIDE.
2. Extract this project folder to device storage.
3. Open Code on the Go, choose **Open existing project**, and select this folder (the one containing `settings.gradle.kts`).
4. Let it sync Gradle, then build/run the `app` debug variant.
5. The debug APK should be generated under `app/build/outputs/apk/debug/`.

Code on the Go's published requirements list Android 9+, about 3.5 GB storage and 1.5 GB free RAM minimum (4 GB free RAM recommended). On a memory-constrained phone, use the cloud build option below instead.

### Option B — GitHub Actions cloud build (recommended for lower-memory phones)

1. Create an empty GitHub repository named `voxscribe-keyboard`.
2. In Termux, extract this ZIP and enter the `voxscribe-android` directory.
3. Initialise and push the source:

   ```sh
   git init
   git add .
   git commit -m "Initial Voxscribe Android IME proof of concept"
   git branch -M main
   git remote add origin https://github.com/YOUR_USERNAME/voxscribe-keyboard.git
   git push -u origin main
   ```

4. Open the repository on GitHub, go to **Actions**, and open **Build Voxscribe Keyboard APK**.
5. Download the `voxscribe-keyboard-debug` artifact from the successful run. Extract the artifact ZIP to get `app-debug.apk`.
6. Install the APK on your phone. Allow installation from the browser/files app when Android asks.

The included workflow builds only a debug APK. It does not sign a Play Store release.

## Test the keyboard

1. Open **Voxscribe Keyboard**.
2. Tap **1. Enable Voxscribe Keyboard** and enable it in Android settings.
3. Return to the app and tap **2. Choose Voxscribe Keyboard**.
4. Select Voxscribe.
5. Tap the test text field.
6. Put the cursor somewhere in the text and tap **Insert test transcript** on the keyboard.
7. Verify the sentence appears exactly at the cursor. Test WhatsApp and Telegram after the in-app test works.
8. Tap **Next keyboard** to return to your previous keyboard.

## Project details

- Package/application ID: `com.voxscribe.keyboard`
- Minimum Android: API 26 (Android 8.0)
- Compile SDK: 36
- Target SDK: 35
- Android Gradle Plugin: 8.13.2
- Gradle: 8.13
- Kotlin: 2.2.21

## Privacy in this prototype

No microphone permission, Internet permission, accessibility service, contacts permission, or overlay permission is requested. The IME does not inspect surrounding text. It only sends characters the user types or the fixed test phrase the user explicitly taps.
=======
# voxscribe-keyboard
