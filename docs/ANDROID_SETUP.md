# Android setup (Windows)

Your phone is connected when `adb devices` shows `device`. Appium also needs **Android SDK Build-Tools** (`apksigner.jar`), not only `adb`.

## Recommended: Android Studio

1. Install [Android Studio](https://developer.android.com/studio).
2. Open **Settings → Languages & Frameworks → Android SDK**:
   - **SDK Platforms**: at least one API level (e.g. API 34).
   - **SDK Tools**: check **Android SDK Build-Tools**, **Android SDK Platform-Tools**, **Android SDK Command-line Tools**.
3. Note the SDK path (usually `C:\Users\<YOU>\AppData\Local\Android\Sdk`).

## Environment variables (User)

| Variable | Value |
|----------|--------|
| `ANDROID_HOME` | `C:\Users\<YOU>\AppData\Local\Android\Sdk` |
| `ANDROID_SDK_ROOT` | same as `ANDROID_HOME` |

Add to **Path**: `%ANDROID_HOME%\platform-tools`

Restart **Cursor** after changing env vars.

**This machine:** SDK command-line tools are already installed at `%LOCALAPPDATA%\Android\Sdk` with **platform-tools**, **build-tools 35.0.0**, and **platform android-34**. User env vars `ANDROID_HOME` / `ANDROID_SDK_ROOT` and `%ANDROID_HOME%\platform-tools` on `PATH` are set (restart Cursor to pick them up everywhere).

The repo `.android-sdk` folder is an old stub and is no longer used when the real SDK exists.

## Verify

```powershell
adb devices
# should list your device

dir "$env:ANDROID_HOME\build-tools"
# should list a version folder containing apksigner.bat
```

## Register test email domain

The dev APK **blocks yopmail**; other **Temp Mail** domains (e.g. `1secmail.com`, or a domain shown on [temp-mail.org](https://temp-mail.org)) work for QA sign-up.

In `src/test/resources/config/config.properties`:

```properties
test.register.email.domain=1secmail.com
test.register.password=Jk8!mNx2
```

Each run generates a **unique** `auto.<id>@domain` address. Change `test.register.email.domain` if your manual test used a different Temp Mail host.

## Screenshots during test runs

Set in `config.properties`:

```properties
test.screenshot.mode=steps
```

Each Cucumber step saves a PNG under **`target/screenshots/`** (names like `android-step-003-after-….png`) and attaches it to **`target/cucumber-reports/cucumber.html`** — open the report in a browser and expand the scenario to see images after each step.

Use `failure` for CI (only on failed scenarios), or `off` to disable.

## Register flow (CAPTCHA OCR)

The `@register-login` scenario screenshots `com.bynfor.dev:id/captchaView` and reads the code with **Tesseract** (case-sensitive, same as on screen).

Install once on Windows:

```powershell
winget install --id UB-Mannheim.TesseractOCR -e
```

Optional in `config.properties`: `tesseract.executable=C:\\Program Files\\Tesseract-OCR\\tesseract.exe`

Override OCR manually with `test.register.captcha=...` if needed.

## Run tests

```powershell
# Terminal 1
.\scripts\start-appium.ps1

# Terminal 2
.\scripts\run-android-smoke.ps1
```

Report: `target\cucumber-reports\cucumber.html`