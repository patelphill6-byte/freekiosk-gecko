# FreeKiosk Gecko Fire-Test · 2.1.1-beta.5

[Deutsch](FIRE-TEST.de.md)

**Source and build instructions for the tested Beta 5.** The app ID is `com.freekiosk.gecko.firetest` rather than `com.freekiosk.gecko`. You do not need to uninstall original FreeKiosk or Beta 4. Sign-in, start page, and webhook URL are not imported from another installation. Do not set this build as device administrator or as the default launcher while using Beta 4. Test only one of the two apps in the foreground at a time; do not activate duplicate automations or server ports.

GeckoView 162 remains the default. This build includes neither Google Play Services (including FIDO) nor ML Kit. QR-code setup and Gecko passkeys are disabled. Home Assistant, Music Assistant, and your media server do not need to be changed; enter their addresses manually in this separate test app.

## Try it on a Fire tablet

1. Install the APK and open **FreeKiosk Gecko Fire-Test**. Enter the Home Assistant address manually. Check sign-in and dashboard tiles, then try scrolling in Music Assistant or your media server’s web interface. Leave **Keep tiles loaded** off to start.
2. Open **Security → Volume Control → Send to webhook** and enter your webhook URL. See the [Home Assistant automation with placeholders](docs/home-assistant-volume.md) for an example that controls a speaker or receiver. Try **Test quieter** first, then test the physical buttons on two different tiles.
3. Close and reopen the test app. Optionally play FLAC or video in the Gecko kiosk. This build does **not** contain experimental LGPL replacements. Its device test does not establish that newly compiled replacement libraries actually run.

## Build it yourself

See the [README](README.md) for prerequisites. You will also need Bash, Python 3, Curl, and Unzip. Preparation requires `ANDROID_HOME` (or `ANDROID_SDK_ROOT`) with `platforms;android-37.2` installed:

```sh
npm ci
bash tooling/fire-test/prepare-geckoview.sh
npm run typecheck
npm test -- --runInBand
cd android
cp -n gradle.properties.template gradle.properties
./gradlew :app:assembleRelease -PnewArchEnabled=true -PreactNativeArchitectures=arm64-v8a,armeabi-v7a
```

A locally built APK cannot update an app with the same ID if it was signed with a different key. If you have not configured a release keystore, Gradle falls back to the public upstream debug key. Use a private release keystore if you distribute your own build. Do not publish private URLs, keystores, or keys.

## Source and licenses

All 30 native Gecko libraries for ARM remain unchanged. The basis is this [exact Mozilla source tree](https://github.com/mozilla-firefox/firefox/commit/28eab01ab96ba4885f9f693a946bf027b7d15658) ([full source download](https://codeload.github.com/mozilla-firefox/firefox/tar.gz/28eab01ab96ba4885f9f693a946bf027b7d15658)). The two modified Java sources under the MPL and the procedure to generate the modified AAR are in `tooling/fire-test/`. The VisionCamera patch is in `patches/`. See [Gecko source provenance](docs/gecko-source-provenance.md) for evidence that the underlying native components are unchanged, and the [LGPL guide](docs/gecko-lgpl-rebuild.md) for replacement instructions.
