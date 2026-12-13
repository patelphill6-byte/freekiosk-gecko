# FreeKiosk Gecko Fire-Test

[English](README.md)

> Quellcode für Beta 5, ohne ML Kit und Play Services. [Build und Lizenzhinweise](FIRE-TEST.md). Installierbare Dateien gehören in die [GitHub-Releases](https://github.com/patelphill6-byte/freekiosk-gecko/releases), nicht in das Git-Repository.

Nicht für jedes ältere Amazon Fire (früher Kindle Fire) ist LineageOS eine Option. Das ältere Android WebView unter Fire OS kann mit modernen Oberflächen wie Music Assistant oder Fluvy Probleme haben. Dieser inoffizielle [FreeKiosk](https://github.com/RushB-fr/freekiosk)-Fork bringt GeckoView mit, ohne Fire OS zu ersetzen. Auf dem getesteten Fire HD 10 funktionierte das Scrollen in Music Assistant mit Gecko. Fluvy war ein Anlass für den Fork, wurde mit diesem Build aber nicht separat getestet.

**Mit KI-Werkzeugen entwickelt.** KI kam bei der Entwicklung zum Einsatz. Dieser Fork fügt FreeKiosk keine KI-Funktionen hinzu.

**Dieser Fork wird nicht gewartet.** Es gibt keinen Support und keine zugesagten Sicherheitsupdates. Nicht für öffentlich erreichbare oder sicherheitskritische Installationen gedacht.

Ein Fire HD 10 läuft im privaten Praxistest bislang ohne beobachtete Fehler, einschließlich der umgelegten Lautstärketasten. Andere Modelle sind nicht praktisch getestet; siehe [Fire-Kompatibilität](docs/fire-compatibility.md).

## Was ist anders als bei FreeKiosk?

- **GeckoView 162** als Standard für Web-Dashboards und Kacheln. Android WebView bleibt auswählbar; bestimmte Funktionen, etwa lokale Dateien, PDF-/Druckpfade und konfigurierte HTTP-Authentifizierung, nutzen weiterhin WebView. Beide Browser führen getrennte Sitzungen. Gecko ersetzt nicht jede WebView-Sonderfunktion.
- **Physische Lautstärketasten umbelegbar:** Der sichtbare Kiosk kann Lauter/Leiser als lokalen HTTP(S)-Webhook statt an die Tablet-Lautstärke schicken. Ein Home-Assistant-Ziel ist frei wählbar. Kein Eingriff in die Webseiten nötig. [Einrichtung mit YAML](docs/home-assistant-volume.md).
- **Parallel installierbar:** Eigene App-ID `com.freekiosk.gecko.firetest`. Das originale FreeKiosk und seine Einstellungen bleiben getrennt. Es werden keine Einstellungen oder Device-Owner-Rechte übertragen. FreeKiosk Cloud und der Upstream-In-App-Updater sind in diesem Fork deaktiviert.
- Das Android-Buildsystem ist an GeckoView 162 angepasst. Der Mindeststand bleibt Android 8 (API 26); der Testbuild enthält ARM 32/64 Bit.

Beta 5 wurde auf einem Fire HD 10 erfolgreich im Alltag getestet: flüssige Bedienung, Medienwiedergabe, Scrollen im lokalen Medienkatalog, normales Dimmen und Lautstärketasten. Plex und Jellyfin sind Beispiele für Medienserver-Kataloge und wurden nicht separat getestet. Andere Fire-Modelle sind nicht praktisch bestätigt.

Tipp für schwächere Fire-Tablets: Bei Rucklern zunächst **„Kacheln geladen lassen“** ausschalten.


## Android WebView und GeckoView im Vergleich

**Android WebView** nutzt die Browser-Engine, die auf dem Tablet bereits verfügbar ist. Das hält die App kleiner und funktioniert weiterhin etwa für lokale Dateien oder PDF und Druck. Was moderne Dashboards erwarten, kann das WebView auf älteren Fire-OS-Versionen aber nicht immer leisten.

**GeckoView** bringt die Browser-Engine von Firefox direkt in der APK mit. So können Dashboards eine andere Engine nutzen, ohne das Tablet zu rooten, LineageOS zu installieren oder Fire OS auszutauschen. Auf dem getesteten Fire HD 10 funktionierte das Scrollen in Music Assistant mit Gecko wieder. Das ist keine Garantie für jede Weboberfläche.

Gecko und WebView verwalten Anmeldungen getrennt. Die eingebettete Engine macht die APK größer. Ein Update von Android WebView aktualisiert Gecko nicht; dafür wäre ein neuer Build des Forks nötig. Künftige Updates sind nicht zugesagt.

[Android WebView](https://developer.android.com/develop/ui/views/layout/webapps/webview) · [Mozilla GeckoView](https://source.firefox.dev/docs/mobile/android/geckoview/index.html)

## Selbst bauen

Basis: Upstream-Commit `8065c68e2330e06f6b312df5b816e4ba89cb33ec`. Voraussetzungen: Node 22, JDK 17, Android-Plattformen 36 und 37.2, Build Tools 35.0.0, 36.0.0 und 37.0.0, NDK 27.1.12297006 und CMake 3.22.1.

```sh
npm ci
npm run typecheck
npm test -- --runInBand
cd android
cp -n gradle.properties.template gradle.properties
./gradlew :app:assembleRelease -PnewArchEnabled=true -PreactNativeArchitectures=arm64-v8a,armeabi-v7a
```

Nur für eigene Tests: `adb install -r app/build/outputs/apk/release/app-release.apk`. Die eingecheckte **öffentliche Upstream-Debugsignatur** ist kein Vertrauensanker für öffentliche APKs. Ein Wechsel zu einem privaten Releaseschlüssel verhindert ein direktes Update solcher Testbuilds; zuerst die persönlichen Einstellungen sichern. Der öffentliche GitHub-Stand ist **Quellcode-only**; CI lädt keine APK hoch.

## Lizenzen und Herkunft

Das MIT-Copyright des Originals bleibt in [LICENSE](LICENSE). Mozilla GeckoView und andere Bibliotheken behalten ihre eigenen Lizenzen und Hinweise: [Third-party notices](THIRD-PARTY-NOTICES.md), [Veröffentlichungsprüfung](docs/release-license-review.md), [exakter Gecko-Quellnachweis](docs/gecko-source-provenance.md), [LGPL-Bibliotheken neu bauen und austauschen](docs/gecko-lgpl-rebuild.md). Nicht mit RushB, Mozilla oder Amazon verbunden.

[Originale FreeKiosk-README](https://github.com/RushB-fr/freekiosk/tree/8065c68e2330e06f6b312df5b816e4ba89cb33ec#readme) (beschreibt Upstream, nicht diesen Fork).
