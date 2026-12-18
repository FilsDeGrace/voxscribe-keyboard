# Changelog

## 0.2.0 — Foundation and branding

- Added a real adaptive launcher icon plus a reusable Voxscribe brand mark.
- Reworked the onboarding screen and added live enabled/selected keyboard indicators.
- Reworked the keyboard header and sample action label.
- Implemented a working numbers/symbols page with `?123` and `ABC` toggles.
- Retained the secure-field guard and cursor insertion behavior.
- Retained the previous build fix: `android-actions/setup-android@v4`.
- Retained the previous Kotlin compile fix: `keyButton(..., textColor, ...)` with explicit `this.text` assignment.
- Added repository research and an incremental speech/Puter integration plan.

## 0.1.0 — Initial IME proof of concept

- Registered an Android `InputMethodService` and basic QWERTY keyboard.
- Demonstrated cursor insertion through `InputConnection.commitText()`.
