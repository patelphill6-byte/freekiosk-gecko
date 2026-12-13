# FreeKiosk Gecko Fire-Test · 2.1.1-beta.5

[Deutsch](#deutsch)

An unofficial [FreeKiosk](https://github.com/RushB-fr/freekiosk) fork that gives older Amazon Fire tablets a second life as dashboards on a private home network. **This fork is not maintained.** There is no support and no commitment to security updates.

**Built with AI tools.** AI was used during development; this fork does not add any AI features to FreeKiosk.

## What’s included

- GeckoView `162.0.20261204170453` for dashboards. Android WebView is still available for the relevant views. This build has no ML Kit or Google Play Services; QR setup and Gecko passkeys are disabled.
- While the kiosk is visible, the physical volume buttons can send a Home Assistant webhook instead of changing the tablet volume. See [the wiki](https://github.com/patelphill6-byte/freekiosk-gecko/wiki) for an example automation with placeholders.
- Installs alongside original FreeKiosk and Beta 4. Settings and webhook URLs do not transfer. Android cannot install a differently signed APK as an update to an app with the same app ID.
- Requires Android 8 (API 26) or later, on ARMv7 or ARM64. Tested in everyday use on one Fire HD 10: scrolling in Music Assistant and a local media catalog, audio and video playback, screen dimming, and volume buttons. Other Fire models have not been tested in practice.

## APK verification

For the original Beta 5 test APK `FreeKiosk-Gecko-Fire-Test-2.1.1-beta.5-ARM.apk`:

- SHA-256: `17a905d427118a6f35721ef055a11512951648fea691dd46216f90e336888abf`
- Signing certificate SHA-256: `5bea5a1e13cde4150bbb4a47539ca4d85113b18570be912af8c5bbbe9c5dfa40`

This is the separate Beta 5 test signer, not the upstream debug key. If you re-sign the APK, its file hash and certificate fingerprint will differ.

## What developers can replace

The APK contains `libmozavutil.so`, `libmozavcodec.so`, and `liblgpllibs.so` (which includes SoundTouch) for both ARM architectures. The replacement helper accepts compatible builds of these libraries; the APK then needs to be signed again. **No replacement is required for normal installation.**

| Library | Verified | Not yet verified |
| --- | --- | --- |
| `libmozavutil.so`, `libmozavcodec.so` | Rebuilt from modified Mozilla sources for both ARM variants. Exported interfaces were compared, the files were inserted into a copy of the APK, and the checksums and new signature were verified. | Runtime behavior on a Fire using the replacements. |
| `liblgpllibs.so` (SoundTouch) | Replacement and re-signing with a marked copy of the stock file. | A complete rebuild using Mozilla’s WASI/RLBox path and a Fire runtime test of that rebuild. |

The release APK uses Mozilla’s original native libraries, not the experimental replacements. The Fire HD 10 test refers to those original libraries.

## Source, licenses, and rebuilding

- The [complete corresponding Mozilla source archive](https://codeload.github.com/mozilla-firefox/firefox/tar.gz/28eab01ab96ba4885f9f693a946bf027b7d15658) is pinned to [commit `28eab01ab96ba4885f9f693a946bf027b7d15658`](https://github.com/mozilla-firefox/firefox/commit/28eab01ab96ba4885f9f693a946bf027b7d15658). The Firefox desktop archive with the same version number is not the matching source.
- Use this release’s tagged source for FreeKiosk, the two modified Gecko Java files, the build and replacement tools, and the license notices. See `FIRE-TEST.md` for building FreeKiosk and `docs/gecko-lgpl-rebuild.md` for rebuilding and replacing Gecko libraries.
- Licenses: [MPL 2.0](https://www.mozilla.org/MPL/2.0/), [LGPL 2.1 (Mozilla source tree)](https://github.com/mozilla-firefox/firefox/blob/28eab01ab96ba4885f9f693a946bf027b7d15658/media/ffvpx/COPYING.LGPLv2.1), and the fork’s MIT license and `THIRD-PARTY-NOTICES.md`. This release does not restrict recipients from modifying the LGPL components or reverse engineering to debug those modifications.

---

## Deutsch

Inoffizieller Fork von [FreeKiosk](https://github.com/RushB-fr/freekiosk), um älteren Amazon-Fire-Tablets als Dashboard im eigenen Heimnetz ein zweites Leben zu geben. Dieses Projekt wird nicht gewartet. Es gibt keinen Support und keine zugesagten Sicherheitsupdates.

**Mit KI-Werkzeugen entwickelt.** KI kam bei der Entwicklung zum Einsatz. Dieser Fork fügt FreeKiosk keine KI-Funktionen hinzu.

### Was drin ist

- GeckoView `162.0.20261204170453` als Browser für Dashboards; Android WebView bleibt für die entsprechenden Ansichten verfügbar. Kein ML Kit und keine Google Play Services. QR-Einrichtung und Gecko-Passkeys sind deaktiviert.
- Die physischen Lautstärketasten können bei sichtbarer Kiosk-App statt des Tablets z. B. einen Lautsprecher über einen Home-Assistant-Webhook steuern. Die [Wiki-Anleitung](https://github.com/patelphill6-byte/freekiosk-gecko/wiki) zeigt ein YAML-Beispiel mit Platzhaltern.
- Separat installierbar neben Original-FreeKiosk und Beta 4. Einstellungen und Webhook-Adressen werden nicht übernommen. Ein Update über eine anders signierte APK mit derselben App-ID ist nicht möglich.
- Android 8 (API 26) oder neuer mit ARMv7 oder ARM64. Auf einem Fire HD 10 getestet: Scrollen in Music Assistant und in einem lokalen Medienkatalog, Audio- und Videowiedergabe, Bildschirmdimmen und Lautstärketasten. Andere Fire-Modelle sind nicht praktisch getestet.

### APK prüfen

Für die unveränderte Beta-5-Test-APK `FreeKiosk-Gecko-Fire-Test-2.1.1-beta.5-ARM.apk`:

- SHA-256: `17a905d427118a6f35721ef055a11512951648fea691dd46216f90e336888abf`
- SHA-256 des Signaturzertifikats: `5bea5a1e13cde4150bbb4a47539ca4d85113b18570be912af8c5bbbe9c5dfa40`

Das ist der separate Beta-5-Testsignierer, nicht der Upstream-Debugschlüssel. Wer die APK neu signiert, erhält eine andere Datei-Prüfsumme und einen anderen Zertifikat-Fingerabdruck.

### Was sich für Entwickler austauschen lässt

Die APK enthält in beiden ARM-Varianten `libmozavutil.so`, `libmozavcodec.so` und `liblgpllibs.so` (mit SoundTouch). Das Austauschskript nimmt passende Bibliotheken entgegen; danach wird die APK neu signiert. Für die normale Installation ist kein Austausch nötig.

| Bibliothek | Geprüft | Noch nicht geprüft |
| --- | --- | --- |
| `libmozavutil.so`, `libmozavcodec.so` | Aus geändertem Mozilla-Quellcode für beide ARM-Varianten gebaut. Exportierte Schnittstellen verglichen, in eine Kopie der APK eingesetzt, Prüfsummen und die neue Signatur verifiziert. | Laufzeit mit diesen Ersatzdateien auf dem Fire. |
| `liblgpllibs.so` (SoundTouch) | Austausch und Neusignierung mit einer markierten Kopie der Originaldatei geprüft. | Vollständiger Neubau mit Mozillas RLBox/WASI-Konfiguration und Laufzeit mit dem Neubau auf dem Fire. |

Die für dieses Release vorgesehene APK enthält die unveränderten nativen Mozilla-Bibliotheken, keine der experimentellen Ersatzdateien. Der Fire-HD-10-Praxistest bezieht sich auf diese Originalbibliotheken.

### Quellen, Lizenzen und eigener Build

- Der [exakte Mozilla-Quellcode](https://codeload.github.com/mozilla-firefox/firefox/tar.gz/28eab01ab96ba4885f9f693a946bf027b7d15658) entspricht [Commit `28eab01ab96ba4885f9f693a946bf027b7d15658`](https://github.com/mozilla-firefox/firefox/commit/28eab01ab96ba4885f9f693a946bf027b7d15658). Das gleichnamige Firefox-Desktop-Quellarchiv ist nicht der passende Stand.
- Zum passenden Release-Quellstand gehören der FreeKiosk-Code, die zwei Gecko-Java-Änderungen unter MPL, die Build- und Austauschskripte und die Lizenzhinweise. Die Anleitung im Quellcode steht unter `docs/gecko-lgpl-rebuild.md`; der Build der App ist in `FIRE-TEST.md` dokumentiert.
- Lizenzen: [MPL 2.0](https://www.mozilla.org/MPL/2.0/), [LGPL 2.1 (Mozilla-Quellbaum)](https://github.com/mozilla-firefox/firefox/blob/28eab01ab96ba4885f9f693a946bf027b7d15658/media/ffvpx/COPYING.LGPLv2.1) und die MIT-Lizenz bzw. `THIRD-PARTY-NOTICES.md` des Forks. Eigene Änderungen an den LGPL-Komponenten und die dafür nötige Fehlersuche werden nicht eingeschränkt.
