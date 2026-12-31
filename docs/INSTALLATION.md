# Installation

## GitHub Actions
Open Actions → Android CI → latest successful run → download CleanYourPhone-debug-apk. Extract the ZIP and install app-debug.apk. Android may ask the browser/file manager to allow installation from that source.

## ADB
1. Phone: Settings → About phone → Software information → tap Build number seven times.
2. Settings → Developer options → USB debugging → On.
3. Connect by USB, accept the RSA authorization prompt.
4. Run scripts/install.ps1 from the project root.

Choose CleanYourPhone as Home using Settings → Apps → Choose default apps → Home app. Revert to One UI Home from the same menu.
