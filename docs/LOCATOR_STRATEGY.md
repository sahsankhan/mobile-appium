# Locator strategy

## What Bynfor login uses today

| Element | Strategy used | Tier | Notes |
|---------|---------------|------|--------|
| Email, password, Sign in, Forgot, Register (Android) | **Resource ID** (`AppiumBy.id`) | **2** | No `content-desc` on those controls in dev build — resource ID is the best available, not XPath. |
| iOS login (placeholder) | **Predicate `CONTAINS` on label** | **5 — FLAKY** | Replace with accessibility IDs when iOS build exists. |
| Smoke anchor (`AndroidAppShellLocators`) | **UiAutomator `textContains`** (optional config) | **5 — FLAKY** | Prefer `smoke.anchor.resource.id` or accessibility id when set. |
| System permission dialogs (`LoginPage`) | **XPath contains text** | **5** | OK for OS dialogs only; do not use for app screens. |

**We did not use XPath** for Bynfor login fields. **We did not use accessibility id** there because MCP showed empty `content-desc` on those elements (only e.g. `Show password` has accessibility id).

## Priority order (always pick the lowest tier number that works)

| Tier | Strategy | Android | iOS |
|------|-----------|---------|-----|
| 1 | Accessibility ID | `AppiumBy.accessibilityId(content-desc)` | `AppiumBy.accessibilityId(...)` |
| 2 | Stable ID | `AppiumBy.id(resource-id)` | Bundle id + accessibility identifier |
| 3 | Exact name/label | UiAutomator `resourceId` only | `name ==` / `label ==` predicate |
| 4 | Structured predicate | UiAutomator combining **id** + class | Predicate with `name`/`label` |
| 5 | Text / XPath | Avoid | Avoid |

## Flaky patterns (do not use for app UI)

- `//android.widget.EditText[1]` or `(//…)[2]`
- `new UiSelector().textContains("Sign in")`
- `new UiSelector().text("Sign in")` when strings are translated
- `instance(0)` on duplicated resource ids
- iOS `label CONTAINS[c]` for primary flows
- Waiting on animations without explicit wait on target element

## Stable patterns

```java
// Tier 1 — preferred when dev exposes it
AppiumBy.accessibilityId("login_email");

// Tier 2 — Bynfor dev (current)
AppiumBy.id("com.bynfor.dev:id/edt_Email");
```

## Config overrides (optional)

In `config.properties`:

```properties
# Prefer resource-id anchor for smoke instead of visible text
smoke.anchor.resource.id=com.bynfor.dev:id/edt_Email
```

## Ask from app team

For each interactive control: **unique accessibility identifier** (same on Android & iOS where possible). That keeps one locator style at tier 1.