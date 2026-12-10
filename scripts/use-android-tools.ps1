# Run in any terminal:  . .\scripts\use-android-tools.ps1
$adbDir = "C:\Users\DC\Downloads\scrcpy-win64-v5.0.1\scrcpy-win64-v5.0.1"
$projectTools = Join-Path $PSScriptRoot "..\tools" | Resolve-Path

if ($env:PATH -notlike "*$adbDir*") {
  $env:PATH = "$adbDir;$projectTools;$env:PATH"
}

Write-Host "adb:" (Get-Command adb -ErrorAction SilentlyContinue | Select-Object -ExpandProperty Source)
adb devices