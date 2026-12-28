# iOS setup (macOS + Simulator)

iOS automation runs on a Mac with Xcode. The working target used here is the **iPhone 17** Simulator and the simulator build `apps/Bynfor DEV.app` (`com.bynfordev`). A real device `.ipa` is not required for this flow.

`src/test/resources/config/config.properties` is gitignored. Copy the example and fill in **your** simulator UDID and paths.

## Prerequisites

| Tool | Used here | Check |
|------|-----------|--------|
| macOS + Xcode | Xcode 26.3 | `xcodebuild -version` |
| JDK 17+ | JDK 20 | `java -version` |
| Maven 3.9+ | 3.9.4 | `mvn -version` |
| Node.js | 20.19.5 for Appium | `node -v` |
| Appium 2/3 | 3.9.1 | `appium -v` |
| XCUITest driver | 11.17.7 | `appium driver list --installed` |
| Tesseract | 5.3.2 | `tesseract --version` |
| Python 3 + `ddddocr` | `/usr/bin/python3` | `python3 -c "import ddddocr"` |

Install Appium and the iOS driver once:

```bash
npm install -g appium
appium driver install xcuitest
```

Install CAPTCHA OCR once:

```bash
brew install tesseract
/usr/bin/python3 -m pip install ddddocr
```

`CaptchaOcrReader` looks for `tesseract` on `PATH`, then `scripts/dddd-captcha.py` via a Python that can `import ddddocr`.

## 1. Xcode and Simulator

1. Install Xcode from the App Store and open it once so the license and extra components install.
2. Install an iOS Simulator runtime if needed: **Xcode → Settings → Platforms**.
3. List simulators and copy the UDID of the device you will use:

```bash
xcrun simctl list devices available
```

Example from this Mac:

```
iPhone 17 (4090A368-7567-41BC-A4A7-C779701F2B60) (Shutdown)
```

4. Boot that simulator and leave Simulator.app open:

```bash
xcrun simctl boot 4090A368-7567-41BC-A4A7-C779701F2B60
open -a Simulator
xcrun simctl list devices booted
```

The booted device must show `(Booted)`. Keep using the same UDID in config; do not switch simulators mid-setup.

## 2. App build

1. Put the **simulator** `.app` under `apps/`. This repo ignores `*.app/`, so the binary is not committed.
2. Confirm the bundle id:

```bash
/usr/libexec/PlistBuddy -c 'Print :CFBundleIdentifier' "apps/Bynfor DEV.app/Info.plist"
# com.bynfordev
```

Appium installs this `.app` when the session starts. `ios.app.path` can be relative to the repo root.

## 3. Local config

```bash
cp src/test/resources/config/config.properties.example \
   src/test/resources/config/config.properties
```

Set at least:

```properties
appium.host=127.0.0.1
appium.port=4723

ios.app.path=apps/Bynfor DEV.app
ios.bundle.id=com.bynfordev
ios.device.name=iPhone 17
ios.platform.version=26.3
ios.udid=<YOUR_SIMULATOR_UDID>

# First run: leave these unset/false so Appium builds WebDriverAgent.
# After the first successful session, point at the DerivedData folder Xcode created.
# ios.wda.usePrebuilt=true
# ios.wda.derivedDataPath=/Users/<YOU>/Library/Developer/Xcode/DerivedData/WebDriverAgent-<HASH>
ios.wda.launch.timeout.seconds=240

no.reset=false
element.timeout.seconds=90
smoke.wait.seconds=120
smoke.expect.text=Login
```

Find the WDA DerivedData folder after the first successful Appium session:

```bash
ls -d ~/Library/Developer/Xcode/DerivedData/WebDriverAgent-*/Build/Products/Debug-iphonesimulator/WebDriverAgentRunner-Runner.app
```

Then set `ios.wda.usePrebuilt=true` and `ios.wda.derivedDataPath` to the `WebDriverAgent-<HASH>` directory (not the `.app` itself). Prebuilt WDA avoids a long Xcode rebuild on every run.

Optional signed-in / register values (do not commit real secrets):

```properties
test.register.email.domain=1secmail.com
test.register.password=<QA_PASSWORD>
test.user.username=<SAVED_USERNAME>
test.user.email=<SAVED_EMAIL>
test.user.password=<QA_PASSWORD>
```

The Bynfor dev build blocks `yopmail`. Use `1secmail.com` or another Temp Mail domain the environment allows.

## 4. Start Appium

Terminal 1 — leave this running:

```bash
appium --port 4723
```

Confirm:

```bash
curl -s http://127.0.0.1:4723/status
```

The JSON should include `"ready":true`. Maven talks to this server; it does not start Appium for you.

## 5. Run tests

Terminal 2, from the repo root:

```bash
# Compile only (no simulator)
mvn test-compile

# iOS smoke (@smoke and @ios)
mvn test -Pios-smoke

# All runnable iOS cases (WIP stays skipped)
mvn test -Dplatform=ios -Dcucumber.filter.tags='@ios and not @wip'

# iOS QA slices
mvn test -Pios-qa-account-onboarding
mvn test -Pios-qa-mobile-native
mvn test -Pios-qa-seller-lifecycle
```

Reports:

- Cucumber HTML: `target/cucumber-reports/cucumber.html`
- Screenshots: `target/screenshots/`

Use `test.screenshot.mode=steps` while debugging, `failure` for normal runs.

## 6. appium-mcp (optional, authoring only)

MCP is for exploring the Simulator and writing locators. It is **not** used by `mvn test`.

1. Node **22.23.4+** is required for `appium-mcp` (`docs/APPIUM_MCP.md`).
2. `npm install` in the repo root.
3. Edit `.cursor/mcp.json` and `config/capabilities.json` with **this Mac’s** absolute paths:
   - `node` binary
   - `node_modules/appium-mcp/dist/index.js`
   - `apps/Bynfor DEV.app`
   - simulator UDID
   - prebuilt `WebDriverAgentRunner-Runner.app` if you use `usePrebuiltWDA`
4. Keep Appium on **4723** if MCP attaches to a remote session.

If MCP `select_device` reports no iOS simulators, boot the UDID with `simctl` first, then attach to `http://127.0.0.1:4723`.

## Checks before a run

```bash
xcrun simctl list devices booted          # chosen UDID is Booted
ls "apps/Bynfor DEV.app"                  # simulator build present
curl -s http://127.0.0.1:4723/status      # Appium ready
test -f src/test/resources/config/config.properties
```

Do not start a second Appium session or MCP inspect while Maven already owns the Simulator.

## Common failures

| Symptom | What to check |
|---------|----------------|
| Session not created | Simulator not booted, wrong `ios.udid`, Appium not on 4723 |
| WDA launch timeout | First build needs Xcode; raise `ios.wda.launch.timeout.seconds`; then switch to prebuilt WDA |
| App not installed | `ios.app.path` must be the simulator `.app`, bundle `com.bynfordev` |
| Register CAPTCHA fails | Tesseract missing, `ddddocr` not installed for `/usr/bin/python3`, software keyboard covering the image |
| Password AutoFill overlay | Driver already sets `appium:autoFillPasswords=false`; dismiss **Not Now** if it still appears |
| `config.properties` ignored | File must live at `src/test/resources/config/config.properties` |
