Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
$adb = Join-Path $env:ANDROID_HOME 'platform-tools\adb.exe'
if (-not (Test-Path $adb)) { throw 'ADB not found. Install Android SDK Platform-Tools.' }
& $adb devices
& $adb install -r .\app\build\outputs\apk\debug\app-debug.apk
if ($LASTEXITCODE -ne 0) { throw 'Install failed. Check USB debugging and phone authorization.' }
& $adb shell am start -n com.cleanphone/.MainActivity
