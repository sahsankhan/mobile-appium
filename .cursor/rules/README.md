# Cursor rules for mobile-appium

| Rule file | Topic |
|-----------|--------|
| `mobile-automation.mdc` | Cucumber + POM structure, tags, Bynfor defaults |
| `locator-strategy.mdc` | Locator priority, flaky anti-patterns |
| `appium-mcp-authoring.mdc` | MCP vs Maven, when to use each |
| `test-execution.mdc` | adb, Appium, `mvn test`, reports |
| `mcp-persist-cucumber.mdc` | After MCP explore → Agent must write `.feature` + POM |

All use `alwaysApply: true` so every Agent session in this project follows them.