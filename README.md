# CleanYourPhone

AMOLED-first, distraction-resistant Android launcher prototype for Samsung Galaxy devices.

## Prototype 0.1
- Native Kotlin + Jetpack Compose launcher shell.
- Minimal black home screen and searchable installed-app drawer.
- Setup screen showing usage-access status and guidance.
- GitHub Actions compiles a debug APK and uploads it as an artifact.

This is a launcher foundation, not yet a complete app blocker. Hiding an app in this launcher's drawer does not block launches from Settings, notifications, widgets, links or another launcher. Enforcement will be added only through transparent, Android-supported mechanisms.

## Build and download
Push to `main` or manually run Android CI from Actions. Download `CleanYourPhone-debug-apk` from the completed run.

## Local Windows build without Android Studio
Install JDK 17, Android SDK Command-line Tools and Platform Tools. Set `ANDROID_HOME`, install platform 36 and Build Tools 36.0.0, then generate a wrapper once with `gradle wrapper --gradle-version 8.13`. Run `scripts/build.ps1`.

## Install
Enable Developer options and USB debugging, connect the phone, accept the RSA prompt and run `scripts/install.ps1`. Alternatively, install the downloaded APK. Set it as default Home in Settings → Apps → Choose default apps → Home app. Revert to One UI Home from that same page.

## Important boundaries
Usage access is user-granted and observational, not blocking. Notification access is separate. YouTube Shorts is not separately targetable by ordinary launcher APIs; selecting YouTube means selecting the full YouTube app. No AccessibilityService workaround is used.
