Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
& .\scripts\doctor.ps1
if (-not (Test-Path .\gradlew.bat)) { throw 'Gradle wrapper missing. Run: gradle wrapper --gradle-version 8.13' }
& .\gradlew.bat --no-daemon assembleDebug
if ($LASTEXITCODE -ne 0) { throw 'Gradle build failed.' }
Write-Host 'APK: app\build\outputs\apk\debug\app-debug.apk' -ForegroundColor Green
