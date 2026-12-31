Set-StrictMode -Version Latest
$ErrorActionPreference = 'Stop'
Write-Host 'CleanYourPhone environment check' -ForegroundColor Cyan
if (-not (Get-Command java -ErrorAction SilentlyContinue)) { throw 'Java not found. Install JDK 17 and reopen PowerShell.' }
java -version
if (-not $env:ANDROID_HOME) { throw "ANDROID_HOME is not set. Example: `$env:ANDROID_HOME = 'C:\Android\Sdk'" }
$sdkmanager = Join-Path $env:ANDROID_HOME 'cmdline-tools\latest\bin\sdkmanager.bat'
if (-not (Test-Path $sdkmanager)) { throw "Android SDK Command-line Tools not found: $sdkmanager" }
$adb = Join-Path $env:ANDROID_HOME 'platform-tools\adb.exe'
if (Test-Path $adb) { & $adb version } else { Write-Warning 'ADB missing. Install Platform-Tools.' }
Write-Host 'Environment check complete.' -ForegroundColor Green
