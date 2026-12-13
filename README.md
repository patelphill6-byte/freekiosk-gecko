# FreeKiosk Gecko for Fire tablets

[Download Beta 5](https://github.com/patelphill6-byte/freekiosk-gecko/releases/tag/v2.1.1-beta.5-fire-test) · [Home Assistant setup](https://github.com/patelphill6-byte/freekiosk-gecko/wiki) · [Deutsch](https://github.com/patelphill6-byte/freekiosk-gecko/wiki/Deutsch) · [Original FreeKiosk](https://github.com/RushB-fr/freekiosk)

Some older Amazon Fire tablets (formerly Kindle Fire) are still useful as home dashboards, but LineageOS is not an option on every model. On tablets that have to stay on an older version of Fire OS, the available Android WebView can struggle with modern interfaces such as Fluvy and Music Assistant. This unofficial FreeKiosk fork bundles GeckoView so the dashboard can use a newer browser engine without replacing Fire OS. On the tested Fire HD 10, switching to Gecko fixed scrolling in Music Assistant. Fluvy helped motivate the fork but was not separately verified on this build.

**Built with AI tools.** AI was used during development; this fork does not add any AI features to FreeKiosk.

**This is an unmaintained hobby project for private home networks.** No support or security updates are promised. Do not use it as an internet-facing or security-critical kiosk.

## Music Assistant won’t scroll on Fire HD 10?

If Music Assistant’s lists do not scroll properly in the older Android WebView on your Fire HD 10, try the same dashboard tile with GeckoView. That fixed the scrolling issue on the device tested with this fork, without replacing Fire OS. See [Android WebView vs. GeckoView](#android-webview-vs-geckoview) for the trade-offs, or [download the Beta 5 APK](https://github.com/patelphill6-byte/freekiosk-gecko/releases/tag/v2.1.1-beta.5-fire-test).

## What changed from FreeKiosk?

- **Two browser engines for dashboard tiles.** The Fire build bundles GeckoView `162.0.20261204170453` and keeps Android WebView available where needed.
- **Volume buttons can control a speaker.** While the kiosk is visible, the physical buttons can send a local HTTP(S) webhook instead of adjusting tablet volume. Home Assistant can use it to control a supported speaker or receiver. The wiki includes a YAML example with placeholders.
- **Separate installation.** Beta 5 uses `com.freekiosk.gecko.firetest`. It can sit alongside original FreeKiosk without replacing it or copying its settings.
- **No Google Play Services or ML Kit.** QR setup and Gecko passkeys are disabled in this build. FreeKiosk Cloud and the upstream in-app updater are also disabled.

## Android WebView vs. GeckoView

**Android WebView** uses the web engine already available on the tablet. That keeps the app smaller and is still useful for local files and PDF/printing. On some older Fire OS versions, though, the available WebView can lag behind what modern dashboards expect.

**GeckoView** brings the Firefox engine inside the APK. It gives dashboard tiles a different rendering engine without rooting the tablet, installing LineageOS, or replacing Fire OS. On the tested Fire HD 10, switching to Gecko made Music Assistant’s lists scroll properly. This is a practical fix for that setup, not a promise that every web app will work better in Gecko.

The engines keep separate cookies and login sessions, so you may need to sign in again after switching. The bundled engine also makes the APK larger; it is updated by installing a newer build of this fork, not by updating Android WebView. This project does not promise future updates.

[Android WebView documentation](https://developer.android.com/develop/ui/views/layout/webapps/webview) · [Mozilla GeckoView documentation](https://source.firefox.dev/docs/mobile/android/geckoview/index.html)

## Tested on Fire HD 10

Beta 5 ran smoothly on one Fire HD 10. Scrolling through a local media catalog, audio and video playback, screen dimming, and the remapped volume buttons were tested in everyday use. You can point a tile at a media server’s web interface. Plex and Jellyfin are examples, not tested integrations. Other Fire models have not been tested. The build targets Android 8 (API 26) or later on ARMv7 or ARM64; meeting those requirements does not guarantee that a tablet will run it well. If an older tablet stutters, try switching off **Keep tiles loaded**.

## Release status and licensing

**[Beta 5 is available as a pre-release](https://github.com/patelphill6-byte/freekiosk-gecko/releases/tag/v2.1.1-beta.5-fire-test).** Download the APK there or browse the [Beta 5 source](https://github.com/patelphill6-byte/freekiosk-gecko/tree/v2.1.1-beta.5-fire-test). The default branch still contains the original code with this project overview. The regular Fire test used Mozilla’s original native libraries; separate experiments replacing those libraries are not part of that device test.

For upstream features and documentation, see [FreeKiosk](https://github.com/RushB-fr/freekiosk). The original [MIT license](LICENSE) and [third-party notices](THIRD-PARTY-NOTICES.md) remain in place. This fork is not affiliated with the FreeKiosk maintainers, Mozilla, or Amazon.
