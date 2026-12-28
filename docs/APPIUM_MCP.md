# Enable appium-mcp in Cursor

MCP is for **building** tests (explore app, find locators, generate POM + Cucumber). **CI still runs** `mvn test` with no AI.

## 1. Node.js 22+

`appium-mcp` requires **Node 22.23.4+** (22.x LTS). Install from [nodejs.org](https://nodejs.org/) (LTS 22.x), then restart Cursor.

```powershell
node -v
```

## 2. MCP config

This repo includes **`.cursor/mcp.json`** and a **local** `appium-mcp` install (`npm install` in the project root). MCP runs:

`node node_modules/appium-mcp/dist/index.js`

—not `npx appium-mcp@latest` (that was corrupting the npm cache on Windows and failing with `TAR_ENTRY_ERROR` / `ENOTEMPTY`).

After cloning or pulling, run once:

```powershell
cd C:\Users\DC\Downloads\mobile-appium
npm install
```

Env in `.cursor/mcp.json`:

- `ANDROID_HOME` → your SDK  
- `CAPABILITIES_CONFIG` → `config/capabilities.json` (APK + `com.bynfor.dev`)

If Cursor does not load project MCP automatically:

1. **Cursor Settings → MCP → Add new MCP server** (or Edit)  
2. Match the same entry as `.cursor/mcp.json`  
3. Save and **toggle the server on**, then **Reload Window**

## 3. Device + app

- Android: phone connected, `adb devices` → `device`, `config/capabilities.json` paths match your APK  
- iOS: Mac + Simulator booted; follow `docs/IOS_SETUP.md` and point `capabilities.json` at your `.app`, UDID, and WDA paths  

Optional: keep `npx appium` running on **4723** if you use **remote** Appium mode in MCP; embedded mode can start sessions without a separate server.

## 4. Write tests with AI

In Cursor chat (Agent), for example:

> Use appium-mcp to open an Android session for our app, explore the login screen, then add a Cucumber feature, step definitions, and Android/iOS locator classes following `docs/FRAMEWORK_CONVENTIONS.md`.

The agent should:

1. Create/update `features/*.feature`  
2. Add `stepdefinitions/` → call `PageFactory`  
3. Add `pages/common/locators` + `pages/android/locators` (+ iOS when needed)  
4. Run **`mvn test -Pandroid-smoke`** (or your tags) to verify — not MCP at runtime  

## 5. Workflow (proposal doc)

| Phase | Tool |
|-------|------|
| Explore UI, generate locators/steps | **appium-mcp** + Cursor |
| Regression / CI | **Maven + Cucumber** |

See also `.cursor/rules/mobile-automation.mdc` (always-on conventions in this project).