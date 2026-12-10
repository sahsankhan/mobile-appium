# Terminal 2: run after Appium is up and `adb devices` shows your phone
$defaultSdk = Join-Path $env:LOCALAPPDATA "Android\Sdk"
if (-not $env:ANDROID_HOME -and (Test-Path $defaultSdk)) {
  $env:ANDROID_HOME = $defaultSdk
  $env:ANDROID_SDK_ROOT = $defaultSdk
}
if ($env:ANDROID_HOME) {
  $env:ANDROID_SDK_ROOT = $env:ANDROID_HOME
}
Set-Location (Resolve-Path "$PSScriptRoot\..")
$mvn = Get-Command mvn -ErrorAction SilentlyContinue
if (-not $mvn) {
  $bundled = "C:\Users\DC\Desktop\All-Frameworks\.tools\apache-maven-3.9.9\bin\mvn.cmd"
  if (Test-Path $bundled) { $mvn = $bundled } else { throw "Maven not found. Install Maven or add mvn to PATH." }
} else {
  $mvn = $mvn.Source
}
& $mvn test -Pandroid-smoke
Write-Host "Report: target\cucumber-reports\cucumber.html"