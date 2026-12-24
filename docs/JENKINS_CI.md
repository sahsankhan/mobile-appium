# Jenkins CI — Bynfor Appium mobile automation

Aligned with **bynfor-v3-automation** (Robot) Jenkins style: `Operr_Jenkins`, `CASES`, `SEND_CHAT`, `bynfor-chat-report`.

## Job setup

1. **New Item** → **Pipeline** → name: `bynfor appium mobile automation`
2. **Pipeline** → Definition: **Pipeline script**
3. Paste [`jenkins-pipeline-script.groovy`](jenkins-pipeline-script.groovy)
4. **Build with Parameters** → `MAVEN_PROFILE` and/or `CASES` (one `MOB-RR-###` per line)

## Jenkins agent requirements (emulator — no USB phone)

The pipeline **starts an Android emulator** on the Jenkins machine each build. Your laptop phone is **not** used.

**One-time on the Jenkins Linux agent** (IT / whoever owns `192.168.120.170`):

| Tool | Notes |
|------|--------|
| JDK 17 | Maven tests |
| Maven 3.9+ | `mvn` on PATH |
| Node.js 22+ | `npx appium@2.19.0` |
| Android SDK | `ANDROID_HOME` with cmdline-tools, emulator, KVM (`/dev/kvm`) |
| APK | Path in `config.properties` (`android.app.path`, e.g. `apps/app-dev.apk`) |

First emulator start may take several minutes (SDK image download). After that, each job boots AVD `bynfor-ci` headless, Appium **installs the APK from that path**, tests run, emulator is killed.

## Credentials (same pattern as web job)

| ID | Type | Purpose |
|----|------|---------|
| `Operr_Jenkins` | GitHub PAT | Clone repo (already used on web job) |
| `bynfor-mobile-config-properties` | **Secret file** | `config.properties` for the agent (APK path, `android.udid`, users) |
| `bynfor-chat-report` | Username/password | Chat post when timer or `SEND_CHAT=true` |

APK: keep under `apps/` on the agent or path referenced in `config.properties` (`android.app.path`).

## Maven profiles (parameter)

| Profile | ~83-case suites |
|---------|-----------------|
| `android-smoke` | `@smoke` + `@android` |
| `qa-account-onboarding` | MOB-RR-001–008, 172 |
| `qa-mobile-native` | MOB-RR-129–140 |
| `qa-buyer-purchase` | MOB-RR-009–020 |
| `qa-referrals-distributor` | MOB-RR-174–193 |
| `qa-offers` | MOB-RR-031, 034, 036, 039, 042 |
| `qa-ahsna-commerce` | Sealed bid, returns, rewards pack |
| `regression` | `@regression` |

## Plugins

- **HTML Publisher** (Cucumber report)
- **JUnit** (Surefire XML)
- **Pipeline**, **Git**, **Credentials**

## Reports

- **Cucumber HTML** sidebar link after build
- Archived: `target/screenshots/`, `target/surefire-reports/`, `appium.log`