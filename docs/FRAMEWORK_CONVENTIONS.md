# Framework conventions (Cucumber BDD + POM)

Use this document when generating tests with **appium-mcp** or other AI tooling. Runtime execution is plain Appium + Cucumber (no AI).

## Layout

```
src/test/resources/features/       Gherkin (.feature)
src/test/java/.../stepdefinitions/ Step definitions (@Given/@When/@Then)
src/test/java/.../pages/common/    Page objects (actions, shared flow)
src/test/java/.../pages/android/   Android locator classes only
src/test/java/.../pages/ios/       iOS locator classes only
src/test/java/.../hooks/           Driver lifecycle, screenshots
src/test/java/.../config/         Capabilities, TestConfig
src/test/java/.../runners/         JUnit Platform Cucumber suite
```

## Tags

| Tag | Use |
|-----|-----|
| `@android` | Scenario runs on Android (filter with Maven profile) |
| `@ios` | Scenario runs on iOS |
| `@smoke` | Quick health checks |
| `@regression` | Full regression |

Platform under test is set with `-Dplatform=android|ios` (Maven profiles `android` / `ios`).

## Page Object Model

1. **Locators** live in `pages/android/locators` or `pages/ios/locators` and implement a shared interface under `pages/common/locators`.
2. **Page classes** live in `pages/common`, take `AppiumDriver` + `Platform`, and pick locators at construction.
3. Steps call `PageFactory.loginPage()` (or similar), never raw `driver.findElement` in step defs.

## Locator priority (mandatory)

Follow **`.cursor/rules/locator-strategy.mdc`** and **`docs/LOCATOR_STRATEGY.md`**:

1. Accessibility ID → 2. Resource ID (Android) / accessibility on iOS → … → avoid XPath/text.

Mark fragile choices with `// FLAKY:` and the tier. Android Bynfor login uses **resource ID** (tier 2), not XPath — no `content-desc` on those fields in the current APK.

## Gherkin style

- One business intent per scenario; reuse steps across platforms.
- Platform-specific behaviour belongs in locators/page objects, not duplicate features.

## appium-mcp workflow

1. Point MCP at `config/capabilities.json` (see `.cursor/mcp.json.example`).
2. Explore the app with MCP session tools; prefer **accessibility id** locators.
3. Generate or update: locator interface → Android/iOS implementations → page class → step definitions → feature file.
4. Run locally: `mvn test -Pandroid-smoke` (deterministic CI path).