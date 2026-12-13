# FreeKiosk Gecko Fire-Test · 2.1.1-beta.5

[English](FIRE-TEST.md)

**Quellstand und Build-Anleitung für die getestete Beta 5.** App-ID `com.freekiosk.gecko.firetest` statt `com.freekiosk.gecko`. Das originale FreeKiosk und Beta 4 müssen nicht deinstalliert werden. Anmeldung, Startseite und die Webhook-Adresse werden nicht aus einer anderen Installation übernommen. Nicht als Geräteadministrator oder Standard-Launcher einrichten, solange Beta 4 benutzt wird. Nur eine der beiden Apps im Vordergrund testen; keine doppelten Automationen oder Serverports aktivieren.

GeckoView 162 bleibt der Standard. Diese Fassung enthält weder Google Play Services (einschließlich FIDO) noch ML Kit. Einrichtung per QR-Code und Gecko-Passkeys sind deaktiviert. Home Assistant, Music Assistant und der eigene Medienserver benötigen keine Änderungen; die passenden Adressen werden im Test separat von Hand eingetragen.

## Auf dem Fire ausprobieren

1. APK installieren und **FreeKiosk Gecko Fire-Test** öffnen. Home-Assistant-Adresse manuell eintragen. Anmeldung und Kacheln prüfen. Dann in Music Assistant oder im Webkatalog des eigenen Medienservers scrollen. **„Kacheln geladen lassen“** zunächst ausgeschaltet lassen.
2. Unter **Sicherheit → Lautstärkeregelung → An Webhook senden** die Adresse des eigenen Webhooks eintragen. Als Empfänger genügt eine passende [Home-Assistant-Automation mit Platzhaltern](docs/home-assistant-volume.de.md). Zuerst **Leiser testen**, dann die physischen Tasten in zwei unterschiedlichen Kacheln prüfen.
3. Die Test-App schließen und neu starten. Optional FLAC-/Videowiedergabe im Gecko-Kiosk testen. Eine native LGPL-Ersatzbibliothek ist **nicht** Teil dieser Fassung: Sie dient dem ersten Gerätetest des separaten Builds, noch nicht dem Laufzeittest einer neu kompilierten Ersatzbibliothek.

## Selbst bauen

Voraussetzungen wie in der [README](README.de.md), zusätzlich Bash, Python 3, Curl und Unzip. Die Vorbereitung benötigt `ANDROID_HOME` (oder `ANDROID_SDK_ROOT`) mit `platforms;android-37.2`:

```sh
npm ci
bash tooling/fire-test/prepare-geckoview.sh
npm run typecheck
npm test -- --runInBand
cd android
cp -n gradle.properties.template gradle.properties
./gradlew :app:assembleRelease -PnewArchEnabled=true -PreactNativeArchitectures=arm64-v8a,armeabi-v7a
```

Ohne eigenen Release-Keystore signiert Gradle mit dem öffentlichen Debug-Schlüssel des Originals. Eine anders signierte APK kann die veröffentlichte Beta nicht direkt aktualisieren. Für die Weitergabe eines eigenen Builds einen privaten Release-Keystore verwenden. Keine privaten Keystores, URLs oder Schlüssel veröffentlichen.

## Quellen und Lizenz

Alle 30 nativen Gecko-Bibliotheken für ARM bleiben unverändert. Basis: [exakter Mozilla-Quellbaum](https://github.com/mozilla-firefox/firefox/commit/28eab01ab96ba4885f9f693a946bf027b7d15658), [vollständiger Download](https://codeload.github.com/mozilla-firefox/firefox/tar.gz/28eab01ab96ba4885f9f693a946bf027b7d15658). Die zwei unter der MPL geänderten Java-Dateien und die Erzeugung des geänderten AAR sind unter `tooling/fire-test/` im Quellpaket enthalten. Der VisionCamera-Patch liegt unter `patches/`. Unter `docs/gecko-source-provenance.md` steht der Nachweis der unveränderten nativen Mozilla-Basis. Die APK wird getrennt vom Quellcode als Datei in den GitHub-Releases verteilt. Den Austausch nativer LGPL-Dateien beschreibt die [LGPL-Anleitung](docs/gecko-lgpl-rebuild.de.md).
