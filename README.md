# FreeKiosk Gecko Fire-Test

[Deutsch](README.de.md) · [Build and licensing notes](FIRE-TEST.md) · [Releases](https://github.com/patelphill6-byte/freekiosk-gecko/releases)

Some older Amazon Fire tablets (formerly Kindle Fire) are still useful as home dashboards, but LineageOS is not an option on every model. Older versions of Android WebView on Fire OS can struggle with modern web interfaces such as Music Assistant or Fluvy. This unofficial [FreeKiosk](https://github.com/RushB-fr/freekiosk) fork bundles GeckoView so dashboards can use a newer browser engine without replacing Fire OS. On the tested Fire HD 10, switching to Gecko fixed scrolling in Music Assistant. Fluvy helped motivate the fork but was not separately verified on this build.

**Built with AI tools.** AI was used during development; this fork does not add any AI features to FreeKiosk.

**This fork is not maintained.** There is no support and no commitment to provide security updates. It is not intended for internet-facing or security-critical installations.

## What changed from FreeKiosk?

- **GeckoView 162** is the default for web dashboards and tiles. Android WebView is still available and handles certain features such as local files, PDF and print workflows, and configured HTTP authentication. The two browsers keep separate sessions. Gecko does not replace every WebView-specific feature.
- **Remap the physical volume buttons.** While the kiosk is visible, Volume Up and Volume Down can call a local HTTP(S) webhook instead of changing the tablet volume. Home Assistant can route the buttons to a device of your choice. No changes to the displayed pages are needed. [Setup with YAML](docs/home-assistant-volume.md).
- **Install alongside the original.** Its separate app ID is `com.freekiosk.gecko.firetest`. The original FreeKiosk and its settings stay separate; no settings or device-owner privileges are transferred. FreeKiosk Cloud and the upstream in-app updater are disabled.
- The Fire build removes ML Kit and Google Play Services. QR setup and Gecko passkeys are unavailable. The Android build is adapted for GeckoView 162. The minimum is still Android 8 (API 26), and the build contains both 32-bit and 64-bit ARM binaries.

Beta 5 was tested in everyday use on one Fire HD 10: scrolling through a local media catalog, media playback, normal dimming, and the remapped volume buttons all worked. You can point a tile at a media server’s web interface. Plex and Jellyfin are examples, not tested integrations. Other models have not been tested in practice. See [Fire compatibility](docs/fire-compatibility.md).

If an older tablet stutters, try switching off **Keep tiles loaded** first.


## Android WebView vs. GeckoView

**Android WebView** uses the web engine already available on the tablet. That keeps the app smaller. It is still useful for local files and PDF/printing, but the WebView available on older Fire OS versions can lag behind what modern dashboards expect.

**GeckoView** bundles the browser engine used by Firefox inside the APK. That gives the dashboard a different engine without rooting the tablet, installing LineageOS, or replacing Fire OS. On the tested Fire HD 10, switching to Gecko made Music Assistant’s lists scroll properly. This does not guarantee that every web app will work better in Gecko.

Gecko and WebView keep separate login sessions. The bundled engine adds to the APK size; it is updated by installing a newer build of this fork, not by updating Android WebView. This project does not promise future updates.

[Android WebView documentation](https://developer.android.com/develop/ui/views/layout/webapps/webview) · [Mozilla GeckoView documentation](https://source.firefox.dev/docs/mobile/android/geckoview/index.html)

## Build it yourself

Based on upstream commit `8065c68e2330e06f6b312df5b816e4ba89cb33ec`. Requirements: Node 22, JDK 17, Android platforms 36 and 37.2, Build Tools 35.0.0, 36.0.0, and 37.0.0, NDK 27.1.12297006, and CMake 3.22.1. The Gecko preparation step needs `ANDROID_HOME` (or `ANDROID_SDK_ROOT`) with Android platform 37.2 installed.

```sh
npm ci
bash tooling/fire-test/prepare-geckoview.sh
npm run typecheck
npm test -- --runInBand
cd android
cp -n gradle.properties.template gradle.properties
./gradlew :app:assembleRelease -PnewArchEnabled=true -PreactNativeArchitectures=arm64-v8a,armeabi-v7a
```

For your own testing only: `adb install -r app/build/outputs/apk/release/app-release.apk`. The checked-in **public upstream debug signing key** is not a suitable trust anchor for a public APK. A build signed with a different key cannot update an existing installation with the same app ID; back up your personal settings first. CI does not upload APKs. Installable release files belong under Releases, not in Git.

## Licenses and provenance

The original MIT copyright notice remains in [LICENSE](LICENSE). Mozilla GeckoView and the other libraries retain their own licenses and notices: [Third-party notices](THIRD-PARTY-NOTICES.md), [release license review](docs/release-license-review.md), [exact Gecko source provenance](docs/gecko-source-provenance.md), and [how to rebuild and replace LGPL libraries](docs/gecko-lgpl-rebuild.md). This project is not affiliated with RushB, Mozilla, or Amazon.

The [original FreeKiosk README](https://github.com/RushB-fr/freekiosk/tree/8065c68e2330e06f6b312df5b816e4ba89cb33ec#readme) describes upstream, not this fork.
