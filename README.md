# Mobile Appium Framework

> **One screen model, one test suite, two drivers: the same tests run on an Android emulator, an iOS simulator and a device farm.**

[![CI](https://github.com/GeekingDEVIL/mobile-appium-framework/actions/workflows/ci.yml/badge.svg)](https://github.com/GeekingDEVIL/mobile-appium-framework/actions/workflows/ci.yml)
[![Allure report](https://img.shields.io/badge/Allure-report-6f2da8?logo=qameta&logoColor=white)](https://geekingdevil.github.io/mobile-appium-framework/)
![Java](https://img.shields.io/badge/Java-17-007396?logo=openjdk&logoColor=white)
![Appium](https://img.shields.io/badge/Appium-4%20%2F%20java--client%2011-662d91?logo=appium&logoColor=white)
![Android](https://img.shields.io/badge/Android-UiAutomator2-3DDC84?logo=android&logoColor=white)
![iOS](https://img.shields.io/badge/iOS-XCUITest-000000?logo=apple&logoColor=white)
![License](https://img.shields.io/badge/license-MIT-blue)

<p align="center">
  <img src="docs/images/allure-overview.png" alt="Allure overview: 52 test cases, 100% passed, environment showing Android Emulator, Android 14, android-emulator profile" width="920">
</p>
<p align="center"><em>Allure overview of the unit layer run in CI: 52 cases, device profile recorded in the environment block</em></p>

<table>
  <tr>
    <td align="center"><img src="docs/images/allure-suites.png" alt="Allure suites tree for the framework internals suite" width="920"><br><em>Suite tree: framework internals, one row per capability profile and locator strategy</em></td>
  </tr>
</table>

A cross-platform mobile test framework: **one screen model, one test suite, two drivers**. The same tests run on an
Android emulator in GitHub Actions, an iOS simulator on macOS, a device farm (BrowserStack, Sauce Labs) or a
Docker emulator, switched with flags, never with code changes.

The app under test is the [WebdriverIO native demo app](https://github.com/webdriverio/native-demo-app)
(React Native, Android + iOS builds published as release assets): login with validation, form widgets,
a carousel, a drag-and-drop puzzle, a web view, deep links.

## At a glance

| | |
| --- | --- |
| **What** | Cross-platform mobile test framework with platform-specific locators behind one screen interface |
| **Key numbers** | 19 device tests + 53 framework unit tests, Android and iOS, 3 run targets (emulator, simulator, cloud farm) |
| **Stack** | Java 17 · Appium 4 / java-client 11 · UiAutomator2 · XCUITest · TestNG · Allure · GitHub Actions |
| **What it proves** | Capabilities as profiles, a session factory that picks the driver, deep links over menu navigation, deterministic unit coverage of the framework itself |
| **Run it** | `make smoke` with an emulator up, or `make unit` with no device |

## Contents

- [What is in the box](#what-is-in-the-box)
- [Architecture](#architecture)
- [Run it](#run-it)
- [Test coverage](#test-coverage)
- [CI](#ci)
- [Design decisions](#design-decisions)
- [Author](#author)
- [License](#license)

## What is in the box

| Concern | How it is solved |
| --- | --- |
| **Cross-platform screens** | Every element carries `@AndroidFindBy` **and** `@iOSXCUITFindBy`; the Appium field decorator picks one at runtime. A unit test enforces that no element is missing either. |
| **Platform quirks in one place** | The few things that genuinely differ (alert title/message, picker widgets, React Native `testID` on Android, text locators) live in `NativeAlert`, `FormsScreen.selectDropdown` and `Locators`, not in tests. |
| **Gestures** | Swipe, scroll-until-visible, drag and drop, long press, tap at %: W3C Actions only, so they work on both drivers. Coordinate maths is a pure class with unit tests. |
| **Driver lifecycle** | Device profiles are JSON with `${ENV:-default}` placeholders; `CapabilityBuilder` turns them into `UiAutomator2Options` / `XCUITestOptions` and wraps cloud credentials in `bstack:options` / `sauce:options`. |
| **Appium server** | Started by the framework on a free port for local runs (`appium.start=true`), or pointed at a running one (`appium.url`), e.g. the Docker emulator container. |
| **Hybrid apps** | Context switching into `WEBVIEW_*` and back, by prefix, because the exact name is vendor-specific. |
| **App lifecycle & deep links** | `mobile: backgroundApp`, `queryAppState`, `terminateApp`, `activateApp`, `deepLink`, same code both platforms. |
| **Failure forensics** | Screenshot, page source and the device log tail (logcat / syslog) attached to Allure on every failure; a retry analyzer whose attempts are visible in the report. |
| **Quality gates** | `-Xlint:all -Werror`: the compiler is the linter. 53 device-free unit tests cover config precedence, profiles, capabilities, gesture maths, locators, retries, the screen contract and a real Appium server start. |

## Architecture

```mermaid
flowchart TB
    subgraph Tests["tests (TestNG + Allure)"]
        LT[LoginTests] --- FT[FormsTests] --- ST[SwipeTests] --- DT[DragTests] --- NT[NavigationTests] --- WT[WebViewTests]
    end
    subgraph Screens["screens (one model, two locator sets)"]
        TB[TabBar] --> LS[LoginScreen] & FS[FormsScreen] & SS[SwipeScreen] & DS[DragScreen] & WS[WebViewScreen]
        BS["BaseScreen<br/>@AndroidFindBy + @iOSXCUITFindBy"] -.-> TB & LS & FS & SS & DS & WS
    end
    subgraph Core["framework core"]
        G[Gestures<br/>W3C actions] --> GM[GestureMath<br/>pure, unit-tested]
        NA[NativeAlert] --- LOC[Locators]
        DL[DeepLink] --- AL[AppLifecycle]
        CFG["Config<br/>-D > MOBILE_* env > defaults"] --> DP["DeviceProfile JSON<br/>${ENV:-default}"]
        DP --> CB[CapabilityBuilder<br/>local · BrowserStack · Sauce]
        CB --> DF[DriverFactory]
        ASM[AppiumServerManager] --> DF
        DF --> DM[DriverManager<br/>thread-local]
    end
    subgraph Targets
        EMU[Android emulator<br/>GitHub Actions / Docker]
        SIM[iOS simulator<br/>macOS runner]
        FARM[BrowserStack / Sauce Labs]
    end
    Tests --> Screens --> Core
    DM --> EMU & SIM & FARM
    L[TestListener<br/>screenshot · page source · device log] -.-> Tests
```

## Run it

```bash
make unit                          # framework unit tests; no device, no Appium needed (server test skips if absent)

# Android: have an emulator or device visible to `adb devices`, Appium installed (npm i -g appium && appium driver install uiautomator2)
make app-android                   # downloads the APK into ./apps
make smoke                         # starts Appium itself, runs the smoke suite
mvn test -Dsuite=regression -Dplatform=android -Dprofile=android-emulator -DANDROID_DEVICE=emulator-5554

# iOS (macOS, Xcode, a booted simulator, appium driver install xcuitest)
make app-ios
mvn test -Dsuite=smoke -Dplatform=ios -Dprofile=ios-simulator -DIOS_DEVICE="iPhone 16" -DIOS_VERSION=18.2

# Device farm: same tests, different target
BROWSERSTACK_APP=bs://<app-id> mvn test -Dsuite=regression -Dplatform=android -Dprofile=android-browserstack \
  -Dtarget=browserstack -Dcloud.user=$BS_USER -Dcloud.key=$BS_KEY

# Docker: emulator + Appium in one container, tests in another (Linux host with KVM)
make app-android && docker compose up --build --abort-on-container-exit --exit-code-from tests
make report                        # Allure
```

Every switch is a system property or a `MOBILE_*` environment variable (`-Dappium.url` ⇔ `MOBILE_APPIUM_URL`):

| Key | Default | Meaning |
| --- | --- | --- |
| `suite` | `unit` | `unit`, `smoke` or `regression` (TestNG XML under `src/test/resources/suites`) |
| `platform` | `android` | `android` or `ios`; must match the profile |
| `profile` | `android-emulator` | JSON under `src/test/resources/devices` |
| `target` | `local` | `local`, `browserstack`, `saucelabs` |
| `appium.start` / `appium.url` | `true` / `http://127.0.0.1:4723` | start a server on a free port, or use this one |
| `app.path` | profile's `app` | path or URL of the build, overrides the profile |
| `wait.explicit.seconds`, `retry.count`, `gesture.max.swipes` | `15`, `1`, `8` | tuning |
| `cloud.user`, `cloud.key`, `cloud.region`, `build.name` | | device-farm credentials and labels |

### macOS and Windows

Java 17, Maven and Node 22.22 or newer (for Appium 4) are the prerequisites everywhere. macOS runs everything, and is
the only place the iOS suite can run, because simulators need Xcode. On Windows the `mvn` commands work in PowerShell
with an Android emulator from Android Studio (quote each `-D` argument); `make` and `scripts/download-app.sh` need Git
Bash or WSL2. The Docker emulator needs KVM, so use a Linux host for that route.

## Test coverage

| Class | Tests | Groups | What it proves |
| --- | --- | --- | --- |
| `LoginTests` | 6 | smoke, regression | success alert on valid login and sign-up; three validation cases from a data provider; password mismatch |
| `FormsTests` | 4 | smoke, regression | typed text echoed; switch state and label; dropdown (Android dialog vs iOS picker wheel); active button alert, inactive does nothing |
| `SwipeTests` | 2 | smoke, regression | carousel advances one card per swipe and comes back; vertical scroll reaches the logo below the fold |
| `DragTests` | 2 | smoke, regression | a piece snaps into its zone; the whole puzzle solves and resets |
| `NavigationTests` | 4 | smoke, regression | launches on Home; deep links `wdio://forms` and `wdio://login`; background/foreground keeps state; terminate/relaunch |
| `WebViewTests` | 1 | regression | switch to the `WEBVIEW_*` context, read title and URL, switch back |
| `unit/*` | 53 | unit | config precedence, device profiles, capabilities for all three targets, gesture maths, XPath quoting, retry analyzer, the screen contract, a real Appium server start and `/status` |

## CI

| Job | Runner | What happens |
| --- | --- | --- |
| **unit** | ubuntu | compile with `-Werror`, 53 unit tests, real Appium server start, JUnit summary, Allure results |
| **android** | ubuntu + KVM | Appium 4 + UiAutomator2, API 34 Pixel 6 emulator via `reactivecircus/android-emulator-runner` with a cached AVD snapshot, APK downloaded from the demo app release, smoke suite (regression via `workflow_dispatch`) |
| **ios** | macos-15 | weekly schedule or manual: Appium + XCUITest, boots an iPhone 16 simulator, runs the suite |
| **docker** | ubuntu | builds the runner image and runs the unit suite offline inside it |
| **allure-report** | ubuntu | merges unit + Android results, keeps history, publishes to GitHub Pages |

## Design decisions

- **One session per test.** Slower than one per class, but every test starts from the same app state and one
  failure cannot cascade. The Appium server lives for the whole suite, so the cost is session creation only.
- **Explicit waits only.** Implicit waits make every negative assertion slow and interact badly with explicit
  waits; `BaseScreen` wraps a single polling policy and screens expose `isPresent(locator, within)` for the
  negative cases.
- **W3C Actions for gestures, `mobile:` commands for app lifecycle.** Both are implemented by UiAutomator2 and
  XCUITest, so there is no `if (android)` in the gesture code. Vendor-specific scripts (`mobile: scrollGesture`,
  `mobile: scroll`) are faster on long lists and are the documented escape hatch.
- **React Native `testID` is a trap on Android.** It surfaces as `resource-id` *without* the package prefix,
  which UiAutomator2's `id` strategy would wrongly prepend. `Locators.testId` matches the attribute directly;
  elements with an accessibility label use the plain accessibility id on both platforms.
- **Gestures are checked by their result.** On a slow emulator the finger can rest just long enough before it
  lifts for Android to report zero speed, and a paging carousel then snaps back. `SwipeScreen` repeats a swipe
  that changed nothing, and page scrolls start below the carousel, which claims drags in every direction.
- **Verification on the receiver, enforcement in a test.** The `ScreenContractTest` reads the screen classes
  by reflection and fails the build if any element lacks an Android or iOS locator or is not private. The
  cross-platform promise is checked, not assumed.
- **The framework starts Appium.** CI needs no background process or port juggling; a `-Dappium.start=false`
  flips to an external server such as the Docker emulator image, where the app path must be visible to the
  Appium host, hence the shared `./apps` mount.
- **Compiler as linter.** `-Xlint:all -Werror` catches raw types, unchecked casts, deprecated API use and
  `this`-escapes at build time, so there is no separate lint stage to keep in sync.
- **iOS on a schedule.** macOS runners are slow and metered; the iOS job runs weekly and on demand, while
  Android gates every push. The suite itself does not know the difference.

## Author

**Akash Jadon** · SDET / QA Automation Engineer · Greater Noida (Delhi NCR), India

[![LinkedIn](https://img.shields.io/badge/LinkedIn-akash--jadon-0A66C2?logo=linkedin&logoColor=white)](https://www.linkedin.com/in/akash-jadon-708aa3144)
[![GitHub](https://img.shields.io/badge/GitHub-GeekingDEVIL-181717?logo=github&logoColor=white)](https://github.com/GeekingDEVIL)

Four-plus years owning end-to-end quality for fintech and crypto payment platforms (a self-hosted stablecoin payments
product, a crypto and NFT marketplace), five-plus in tech: UI, API, mobile and webhook automation with Playwright,
Selenium, Appium and Rest Assured, the CI pipelines and reports around them, and lately LLM safety evaluation. This
portfolio is how I work: every suite targets a real system, finds real defects, and ships with its pipeline and its report.

## License

[MIT](LICENSE). Use it, fork it, point it at your own app; attribution is appreciated but not required.
