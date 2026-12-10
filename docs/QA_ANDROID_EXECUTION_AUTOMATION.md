# Android Execution → automation backlog

Source of truth: **`Android Execution`** sheet in `docs/Bynfor_Mobile_Detailed_QA_Test_Plan.xlsm` (not Mobile Dashboard rollups).

## Module order (critical first)

| Order | Suite (Android Execution) | Rows (unique MOB-RR) | Automation folder / tag |
|------:|---------------------------|---------------------:|-------------------------|
| 1 | **Account & Onboarding** | 9 | `@qa-suite-account-onboarding` → `features/qa/android-execution/account-onboarding/` |
| 2 | **Mobile Native** | 12 | `@qa-suite-mobile-native` → `features/qa/android-execution/mobile-native/` |
| 3 | Buyer Purchase | 12 | `@qa-suite-buyer-purchase` |
| 4 | Offers | 12 | … |
| 5+ | Remaining suites | … | Same pattern |

Filter a module:

```powershell
mvn test -Pandroid "-Dcucumber.filter.tags=@android and @qa-suite-account-onboarding and not @wip"
```

## Case ID tags

Every scenario from the sheet uses **`@MOB-RR-###`** so results map to Android Execution column A.

## Account & Onboarding status

| Case ID | Sheet objective (short) | Automation |
|---------|-------------------------|------------|
| MOB-RR-001 | Register buyer + verify + login | **Automated** — `@register-login` + profile anchor `@MOB-RR-001` |
| MOB-RR-002 | Reset password by email | **Automated** — forgot-password UI through submit screen |
| MOB-RR-003 | Reset password by phone/OTP | **Automated** — phone option on reset screen (no live OTP) |
| MOB-RR-004 | Become seller / store | **Automated** — drawer → Store Information |
| MOB-RR-005 | Listing verification fee | **Automated** — add listing → store/plan dialog |
| MOB-RR-006 | $300 unverified bid limit | **Partial** — open featured product from home |
| MOB-RR-007 | Membership upgrade | **Partial** — account member label visible |
| MOB-RR-008 | Role separation | **Partial** — partnership + Partner Center nav |
| MOB-RR-172 | Membership refund | `@wip` — finance refund flow |

Re-export module rows: `python scripts/export-android-execution-module.py "Account & Onboarding"`

## Mobile Native status

| Case ID | Sheet objective (short) | Automation |
|---------|-------------------------|------------|
| MOB-RR-129 | Fresh install / login / logout / relaunch session | **Automated** — logout + `terminateAndRelaunch` → login |
| MOB-RR-139 | Accessibility / critical controls | **Partial** — login controls + bottom-nav shell (not TalkBack audit) |
| MOB-RR-131 | Background during checkout | **Automated** — background/resume home (checkout still manual) |
| MOB-RR-130 | App upgrade | **Partial** — relaunch while signed-in (no old APK install) |
| MOB-RR-132 | Force-close during payment | `@wip` — payment gateway |
| MOB-RR-133 | Wi-Fi / cellular switch | **Partial** — airplane toggle + relaunch smoke |
| MOB-RR-134 | Push / deep link | **Partial** — `https://bynfor.com` VIEW intent (not FCM) |
| MOB-RR-135 | Camera permission | **Automated** — deny camera → store picture → picker/permission |
| MOB-RR-136 | Microphone permission | **Automated** — deny mic → Live Chat tab smoke |
| MOB-RR-137 | Interrupted upload | **Partial** — Moments tab + dismiss overlay |
| MOB-RR-138 | 3DS / browser return | `@wip` |
| MOB-RR-140 | Clock / timezone | `@wip` |

```powershell
mvn test -Pqa-mobile-native
```

Re-export: `python scripts/export-android-execution-module.py "Mobile Native"`