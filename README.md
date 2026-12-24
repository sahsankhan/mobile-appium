# Mobile Appium — Cucumber BDD + POM

Native **Android** and **iOS** automation aligned with the Mobile Automation Proposal: **Appium**, **Cucumber**, **Page Object Model**, **Cucumber HTML** reports, and **appium-mcp** for AI-assisted authoring in Cursor.

**Stack:** Java 17 · Maven · Appium Java Client · Cucumber-JVM · JUnit Platform (no WebdriverIO).

## Project structure

```
src/test/resources/features/              # Gherkin
src/test/java/.../stepdefinitions/        # Cucumber steps
src/test/java/.../pages/common/           # Page objects (actions)
src/test/java/.../pages/android/locators/ # Android locators only
src/test/java/.../pages/ios/locators/      # iOS locators only
src/test/java/.../hooks/                  # Driver lifecycle
src/test/java/.../config/                 # DriverManager, TestConfig
src/test/java/.../runners/RunCucumberTest.java
src/test/resources/config/config.properties
config/capabilities.json                  # appium-mcp device capabilities
docs/FRAMEWORK_CONVENTIONS.md             # AI + human authoring rules
```

## Prerequisites

- JDK 17+
- Maven 3.9+
- Appium 2/3 server (or device cloud URL in `config.properties`)
- Android SDK (`adb`) and/or Xcode (iOS on macOS)
- **Node 22+** only for **appium-mcp** in Cursor (not for running tests)

Install Appium drivers (if using a local server):

```bash
npx appium driver install uiautomator2
npx appium driver install xcuitest
```

Platform setup:

- Android (Windows + phone): `docs/ANDROID_SETUP.md`
- iOS (macOS + Simulator): `docs/IOS_SETUP.md`

## Configuration

1. Copy `src/test/resources/config/config.properties.example` to `src/test/resources/config/config.properties` and edit local paths.
2. Place builds under `apps/` (Android `.apk`, iOS Simulator `.app`).
3. Start Appium on port **4723**: `appium --port 4723`

## Run tests

```bash
# Android smoke (@smoke and @android)
mvn test -Pandroid-smoke

# iOS smoke (@smoke and @ios) — Mac, Simulator booted, Appium on 4723
mvn test -Pios-smoke

# All runnable iOS cases (skips @wip)
mvn test -Dplatform=ios -Dcucumber.filter.tags='@ios and not @wip'

# Custom tags + platform
mvn test -Pandroid -Dcucumber.filter.tags="@regression and @android"
```

**Reports:** `target/cucumber-reports/cucumber.html`  
**Failure screenshots:** Cucumber report attachment + `target/screenshots/`

## Tags

| Tag | Purpose |
|-----|---------|
| `@android` / `@ios` | Platform filter |
| `@smoke` | Quick checks |
| `@regression` | Full suite |

Set platform with Maven profile `-Pandroid` or `-Pios` (`-Dplatform=...`).

## appium-mcp (Cursor)

Used to explore the app and generate locators, page objects, and steps. **Regression runs in CI use Maven only** (no AI at runtime).

1. Copy `.cursor/mcp.json.example` → merge into Cursor **Settings → MCP**.
2. Set `ANDROID_HOME` and absolute path to `config/capabilities.json`.
3. Update `config/capabilities.json` with your `.apk` / `.ipa` paths (absolute paths work best on Windows).
4. Follow `docs/FRAMEWORK_CONVENTIONS.md` when promoting MCP output into this repo.

## Adding tests

1. Add a `.feature` under `features/`.
2. Implement steps in `stepdefinitions/` calling `PageFactory`.
3. Add `common/locators` interface + `android` / `ios` implementations + `common` page class.

See `features/examples/login.feature.example` for a login flow template.