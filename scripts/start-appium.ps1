# Terminal 1: keep this running while tests execute
$defaultSdk = Join-Path $env:LOCALAPPDATA "Android\Sdk"
$stubSdk = (Resolve-Path "$PSScriptRoot\..\.android-sdk").Path
if ($env:ANDROID_HOME -and (Test-Path $env:ANDROID_HOME)) {
  Write-Host "Using ANDROID_HOME=$env:ANDROID_HOME"
} elseif (Test-Path $defaultSdk) {
  $env:ANDROID_HOME = $defaultSdk
  $env:ANDROID_SDK_ROOT = $defaultSdk
  Write-Host "Using Android Studio SDK at $env:ANDROID_HOME"
} else {
  $env:ANDROID_HOME = $stubSdk
  $env:ANDROID_SDK_ROOT = $stubSdk
  Write-Warning "Using minimal .android-sdk stub. Install Android Studio Build-Tools (see docs/ANDROID_SETUP.md)."
}
Set-Location (Resolve-Path "$PSScriptRoot\..")
Write-Host "ANDROID_HOME=$env:ANDROID_HOME"
$listening = Get-NetTCPConnection -LocalPort 4723 -State Listen -ErrorAction SilentlyContinue
if ($listening) {
  Write-Host "Appium already listening on http://127.0.0.1:4723 — skip starting a second server."
  exit 0
}
Write-Host "Starting Appium 2.19 on http://127.0.0.1:4723 ..."
npx --yes appium@2.19.0 --port 4723