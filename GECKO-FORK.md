# FreeKiosk Gecko — experiment for local dashboards

This is an unofficial Android fork of [RushB-fr/FreeKiosk](https://github.com/RushB-fr/freekiosk)
at upstream commit `8065c68e2330e06f6b312df5b816e4ba89cb33ec`. It keeps the original
FreeKiosk shell and adds a GeckoView surface for HTTP(S) kiosks and dashboard tiles.
The separate Android application ID is `com.freekiosk.gecko`. No settings migration,
Device Owner transfer, or uninstall of stock FreeKiosk is part of the test.

## Build and installation

In a real GitHub fork, push the `geckoview` branch to run **FreeKiosk Gecko APK**
in Actions. If fork workflows are disabled, enable them in the fork's Actions page,
then open that workflow and select **Run workflow**, branch `geckoview`.
Download the ARM test artifact from the resulting run; it contains the standalone APK
and SHA-256. The GitHub CI APK is test-signed with the upstream repository's public
debug key; do not treat it as a trusted production release.

Local equivalent: Node 22, JDK 17, Android SDK 36, Build Tools 35.0.0 and 36.0.0,
NDK 27.1.12297006, CMake 3.22.1. Run:

```sh
npm ci
npm run typecheck
npm test -- --runInBand
cd android
cp -n gradle.properties.template gradle.properties
./gradlew :app:assembleRelease -PnewArchEnabled=true -PreactNativeArchitectures=arm64-v8a,armeabi-v7a
```

Android 8 or newer is required. Install alongside the original with
`adb install -r app/build/outputs/apk/release/app-release.apk`. Do not change
the tablet's launcher or device owner just to test this build.

## Test on Fire HD 10

1. Open **FreeKiosk Gecko**, enter the Home Assistant dashboard URL in its own
   Settings, and log in separately. The existing app and credentials are untouched.
2. **Display → Browser engine** offers GeckoView (default) or Android WebView.
   Check Music Assistant directly and in the dashboard: scroll vertically through
   the library, swipe horizontally in the web UI, search, and play a track.
3. For FreeKiosk's separate two-finger tile-switch gesture, enable it in Dashboard
   settings and configure at least two tiles. Check both directions; verify a
   one-finger scroll stays in the current page.
4. Verify the configured settings gesture, browser back, dashboard reload and
   the screensaver. For remote tests use distinct MQTT topic/client settings and
   REST port from stock FreeKiosk, if both apps are running. Check status and
   screen off/on before changing a Home Assistant automation.

MQTT, REST, device controls and the top-level gesture observer remain upstream
code; a physical-device test is still required. Gecko mode does not implement the
stock WebView's arbitrary JavaScript injection, custom zoom/user-agent, permission
auto-grants, or WebView-specific PDF/print bridging. URL filtering, configured Basic
Auth, kiosk printing and local files continue to use Android WebView. Gecko and
Android WebView keep separate browser profiles. The upstream cloud service and
in-app updater are disabled in this fork.

GeckoView is compiled code from Mozilla under the [Mozilla Public License 2.0](https://www.mozilla.org/MPL/2.0/).
This experiment pins [GeckoView 153.0.20260810162159](https://maven.mozilla.org/maven2/org/mozilla/geckoview/geckoview/153.0.20260810162159/)
for the upstream Android SDK 36 toolchain; it is **not the current engine**.
Use this version only to test trusted local dashboards. Upgrade the Android build
toolchain and GeckoView before any public browser rollout. Gecko's build reports Firefox 153.0.4. The corresponding source is available from
[Mozilla's Firefox 153.0.4 source archive](https://archive.mozilla.org/pub/firefox/releases/153.0.4/source/)
and [Mozilla's GeckoView repository artifact](https://maven.mozilla.org/maven2/org/mozilla/geckoview/geckoview/153.0.20260810162159/geckoview-153.0.20260810162159-sources.jar).
