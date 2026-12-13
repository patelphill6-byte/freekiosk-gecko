# FreeKiosk Gecko — experiment for local dashboards

This is an unofficial Android fork of [RushB-fr/FreeKiosk](https://github.com/RushB-fr/freekiosk)
at upstream commit `8065c68e2330e06f6b312df5b816e4ba89cb33ec`. It keeps the original
FreeKiosk shell and adds a GeckoView surface for HTTP(S) kiosks and dashboard tiles.
The separate Android application ID is `com.freekiosk.gecko`. No settings migration,
Device Owner transfer, or uninstall of stock FreeKiosk is part of the test.

## Build and installation

In a real GitHub fork, push the `geckoview-current` branch to run **FreeKiosk Gecko APK**
in Actions. If fork workflows are disabled, enable them in the fork's Actions page,
then open that workflow and select **Run workflow**, branch `geckoview-current`.
Download the ARM test artifact from the resulting run; it contains the standalone APK
and SHA-256. The GitHub CI APK is test-signed with the upstream repository's public
debug key; do not treat it as a trusted production release.

Local equivalent: Node 22, JDK 17, Android compile SDK 37.2, Build Tools 35.0.0, 36.0.0 and 37.0.0,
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
   Leave **Dashboard → Keep tiles loaded** off on the Fire HD 10.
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

### Physical volume buttons

In **Security → Volume Control**, choose **Send to webhook** and enter a local
HTTP(S) URL. When the Android activity receives a physical volume key while
FreeKiosk displays its own content, it sends a POST with
`Content-Type: application/json` and `{"direction":"up"}` or
`{"direction":"down"}`. It does not change the tablet's volume for that press.
This works across Gecko, Android WebView and the built-in player, not in external
apps or with keys that Android handles without delivering them to FreeKiosk.
Normal, locked and minimum modes still work as before. Use the test buttons before
saving, and treat a private webhook address like a password; it is not exported.
Requests do not follow redirects or auto-retry.

The existing five-press Volume Up shortcut still opens the PIN screen if enabled;
the first four presses can change the remote volume. Use your normal touch
gesture to enter settings without raising the target volume. For Home Assistant,
use a POST-only local webhook and map `trigger.json.direction` to the chosen
`media_player.volume_up` and `media_player.volume_down` actions.

GeckoView is compiled code from Mozilla under the [Mozilla Public License 2.0](https://www.mozilla.org/MPL/2.0/).
This build pins the stable Mozilla artifact
[GeckoView 162.0.20261204170453](https://maven.mozilla.org/maven2/org/mozilla/geckoview/geckoview/162.0.20261204170453/).
Compile SDK 37.2 is a build requirement, not a device requirement. The APK still
declares Android 8 (API 26) as its minimum. Corresponding sources:
[Firefox 162.0 source archive](https://archive.mozilla.org/pub/firefox/releases/162.0/source/) and
[GeckoView sources](https://maven.mozilla.org/maven2/org/mozilla/geckoview/geckoview/162.0.20261204170453/geckoview-162.0.20261204170453-sources.jar).
