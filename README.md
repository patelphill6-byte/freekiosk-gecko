# FreeKiosk Gecko for Fire tablets

[Home Assistant setup](https://github.com/patelphill6-byte/freekiosk-gecko/wiki) · [Deutsch](https://github.com/patelphill6-byte/freekiosk-gecko/wiki/Deutsch) · [Original FreeKiosk](https://github.com/RushB-fr/freekiosk)

An unofficial, AI-assisted fork made to give an older Amazon Fire tablet a second life as a dashboard on a private home network. **This is an unmaintained hobby project.** No support or security updates are promised. Do not use it as an internet-facing or security-critical kiosk.

## What changed from FreeKiosk?

- **GeckoView for dashboards.** On the tested Fire HD 10, switching from the older Android WebView to Gecko made it possible to scroll through Music Assistant lists where scrolling previously did not work properly. The Fire build uses GeckoView `162.0.20261204170453`. Android WebView remains available and handles some paths, including local files and PDF/printing. Gecko and WebView do not share login sessions.
- **Volume buttons can control a speaker.** While the kiosk is visible, the physical buttons can send a local HTTP(S) webhook instead of adjusting tablet volume. Home Assistant can use it to control a supported speaker or receiver. The wiki includes a YAML example with placeholders.
- **Separate installation.** Beta 5 uses `com.freekiosk.gecko.firetest`. It can sit alongside original FreeKiosk without replacing it or copying its settings.
- **No Google Play Services or ML Kit.** QR setup and Gecko passkeys are disabled in this build. FreeKiosk Cloud and the upstream in-app updater are also disabled.

## Tested on Fire HD 10

Beta 5 ran smoothly on one Fire HD 10. Scrolling through a local media catalog, audio and video playback, screen dimming, and the remapped volume buttons were tested in everyday use. Web catalogs from media servers such as Plex or Jellyfin are possible dashboard pages; those two services were not tested separately. Other Fire models have not been tested. The build targets Android 8 (API 26) or later on ARMv7 or ARM64; meeting those requirements does not guarantee that a tablet will run it well. If an older tablet stutters, try switching off **Keep tiles loaded**.

## Release status and licensing

The Beta 5 source branch and APK are **not published here yet**. The default branch still contains the original code with this project overview. The regular Fire test used Mozilla’s original native libraries; separate experiments replacing those libraries are not part of that device test.

For upstream features and documentation, see [FreeKiosk](https://github.com/RushB-fr/freekiosk). The original [MIT license](LICENSE) and [third-party notices](THIRD-PARTY-NOTICES.md) remain in place. This fork is not affiliated with the FreeKiosk maintainers, Mozilla, or Amazon.
