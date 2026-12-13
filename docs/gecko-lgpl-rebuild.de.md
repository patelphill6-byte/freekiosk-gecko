# Gecko-LGPL-Bibliotheken neu bauen und austauschen

[English](gecko-lgpl-rebuild.md)

Für Entwickler, die die mitgelieferten Gecko-Bibliotheken ändern möchten. **Für die normale Installation ist nichts hiervon nötig.** Diese Anleitung ändert weder Home Assistant noch die Einstellungen des Original-FreeKiosk.

## 1. Den richtigen Quellstand verwenden

Der Fire-Test Beta 5 verwendet GeckoView **162.0.20261204170453**. Grundlage ist Mozillas Git-Commit [`28eab01ab96ba4885f9f693a946bf027b7d15658`](https://github.com/mozilla-firefox/firefox/commit/28eab01ab96ba4885f9f693a946bf027b7d15658) ([vollständiges Quellarchiv](https://codeload.github.com/mozilla-firefox/firefox/tar.gz/28eab01ab96ba4885f9f693a946bf027b7d15658), Mercurial `9fa68de01c402c443a7c85fd9b4d5f6ca3405a07`). **Nicht** das gleichnamige Firefox-Desktop-Quellarchiv verwenden. Die nativen Gecko-Dateien der Beta 5 stammen unverändert von Mozilla; die Google-abhängige Passkey-Anbindung ist im Java-Teil des Fire-Test-Quellstands deaktiviert. Für einen kompletten Fire-Test-Neubau sind deshalb zusätzlich die unter MPL veröffentlichten Java-Änderungen und die Build-Anleitung des konkreten Fire-Test-Quellstands nötig. Beim Austausch der drei nativen Dateien bleibt dieser Java-Teil der Eingabe-APK erhalten.

| Datei | Relevante Stellen im Mozilla-Quellbaum |
| --- | --- |
| `liblgpllibs.so` | `config/external/lgpllibs/`, `media/libsoundtouch/` (Mozillas WASI/RLBox-Buildpfad) |
| `libmozavcodec.so`, `libmozavutil.so` | `media/ffvpx/` (Mozillas FFmpeg-Variante; siehe `README_MOZILLA` und `COPYING.LGPLv2.1`) |

[Gecko-Quellnachweis](gecko-source-provenance.md) · Mozillas Lizenzinventar [ARM64](https://firefox-ci-tc.services.mozilla.com/api/queue/v1/task/EQdaYAemSZq6PFXu24B5WA/artifacts/public/build/licenses.json) und [ARMv7](https://firefox-ci-tc.services.mozilla.com/api/queue/v1/task/cKdo55v9Sei61u0N25zNAw/artifacts/public/build/licenses.json).

## 2. Native Bibliotheken bauen

Auf einem Linux-Buildrechner mit ausreichend freiem Speicher die [Mozilla-Voraussetzungen für einen lokalen GeckoView-Build](https://source.firefox.dev/docs/mobile/android/geckoview/contributor/geckoview-quick-start.html) im **oben gepinnten** Quellbaum einrichten. Bei `./mach bootstrap` den vollständigen Android-Build auswählen, **keinen Artifact-Build**: Der würde fertige native Bibliotheken einsetzen. Die automatisch eingerichtete Android-SDK/NDK-Konfiguration beibehalten, soweit sie für beide Targets passt. Eigene Änderungen an den Bibliotheksquellen vornehmen.

Für ARM64 und ARMv7 **getrennte** Mozconfigs und Objektverzeichnisse verwenden. Die folgenden Mindestoptionen in die jeweilige lokale Android-Konfiguration übernehmen, nicht blind die CI-Konfiguration auschecken: Letztere verweist auf Taskcluster-Verzeichnisse und interne API-Key-Dateien.

```sh
# ARM64: mozconfig.arm64
ac_add_options --enable-project=mobile/android
ac_add_options --target=aarch64-linux-android
mk_add_options MOZ_OBJDIR=@TOPSRCDIR@/obj-android-arm64
```

```sh
# ARMv7: mozconfig.armv7
ac_add_options --enable-project=mobile/android
ac_add_options --target=arm-linux-androideabi
mk_add_options MOZ_OBJDIR=@TOPSRCDIR@/obj-android-armv7
```

```sh
MOZCONFIG="$PWD/mozconfig.arm64" ./mach build
MOZCONFIG="$PWD/mozconfig.armv7" ./mach build
find obj-android-arm64 obj-android-armv7 \( -name liblgpllibs.so -o -name libmozavcodec.so -o -name libmozavutil.so \) -print
```

Aus den jeweiligen Android-Objektverzeichnissen die drei Zielbibliotheken nach `rebuilt/arm64-v8a/` bzw. `rebuilt/armeabi-v7a/` kopieren. Keine Host-/Desktop-Dateien oder Bibliotheken aus einer anderen Gecko-Version verwenden. Wer nur eine Architektur oder Bibliothek ändert, übernimmt die übrigen Dateien unverändert aus **derselben Eingabe-APK** (`unzip -j INPUT.apk 'lib/arm64-v8a/liblgpllibs.so' -d rebuilt/arm64-v8a`, entsprechend für die anderen Dateien).

Vor dem Paketbau Original und Neubau mit `llvm-readelf -h -d --dyn-syms --wide DATEI.so` vergleichen: ELF-Klasse, Zielarchitektur, SONAME, benötigte Bibliotheken und die von Gecko erwarteten Exporte müssen kompatibel sein. Der Helfer unten prüft die Architektur, kann aber keine Laufzeitkompatibilität garantieren. Wenn Änderungen das native Zusammenspiel brechen, nicht einzelne Dateien mischen: einen zusammenpassenden GeckoView-Build neu erstellen und gegen die passende FreeKiosk-Quelle bauen.

## 3. APK austauschen und selbst signieren

Python 3, JDK und [Android Build Tools](https://developer.android.com/tools/apksigner) mit `zipalign` und `apksigner` verwenden. Aus der Wurzel des FreeKiosk-Quellbaums ausführen; `INPUT.apk` steht für eine Kopie der Ausgangs-APK, nicht die installierte App.

```sh
python3 tooling/gecko-lgpl/replace-libraries.py INPUT.apk rebuilt unsigned.apk
zipalign -P 16 -f 4 unsigned.apk aligned.apk
keytool -genkeypair -storetype PKCS12 -keystore local-test.p12 \
  -alias gecko-test -keyalg RSA -keysize 3072 -validity 365
apksigner sign --ks local-test.p12 --ks-key-alias gecko-test \
  --min-sdk-version 26 --out gecko-local.apk aligned.apk
apksigner verify --verbose --print-certs --min-sdk-version 26 gecko-local.apk
zipalign -c -P 16 4 gecko-local.apk
```

Der Helfer ändert nur die sechs Bibliotheken und entfernt die alte Signatur. Android akzeptiert eine selbst signierte Fassung mit derselben App-ID **nicht als Update** der anders signierten Fassung. Nicht die funktionierende Kiosk-App deinstallieren, um das zu testen. Ein separates Testgerät verwenden oder für einen parallelen Test aus dem Quellcode mit anderer App-ID bauen und dabei auch Provider-IDs prüfen. Den eigenen Keystore privat halten.

## 4. Ergebnis prüfen und Release absichern

- Auf einem separaten Android-/Fire-Testgerät starten, prüfen, dass tatsächlich Gecko verwendet wird, und Ton sowie ein Video **in Gecko** wiedergeben. Ein Lautstärke-Webhook allein testet die ersetzten Medienbibliotheken nicht. Beim Test der ARM-Varianten die vom jeweiligen Gerät verwendete App-ABI prüfen.
- **Nachweis vorhanden:** Auf der ARM-Beta 4 wurden alle sechs Bibliotheken mit einer nicht geladenen Markierung verändert, ausgetauscht, neu signiert und bytegenau aus der Ausgabe zurückgelesen. In Beta 5 sind die betreffenden nativen Mozilla-Dateien identisch. Die beiden FFVPX-Bibliotheken wurden außerdem aus dem Quellcode für beide ARM-Architekturen neu gebaut und nach der Paketierung statisch geprüft. **Nicht nachgewiesen:** ob das Fire die neu gebauten Ersatzbibliotheken lädt und sie im Betrieb funktionieren. Auch der vollständige WASI/RLBox-Neubau der SoundTouch-Bibliothek `liblgpllibs.so` steht noch aus. Der Gerätetest von Beta 5 lief mit den originalen Mozilla-Bibliotheken.
- Für eine öffentliche APK den gewählten Weg nach [LGPL 2.1, insbesondere §§ 4 und 6](https://github.com/mozilla-firefox/firefox/blob/28eab01ab96ba4885f9f693a946bf027b7d15658/media/ffvpx/COPYING.LGPLv2.1) dokumentieren: passende Quellen und Lizenztexte bereitstellen, Änderungen für eigene Zwecke und die zur Fehlersuche daran nötige Rückentwicklung nicht untersagen und das notwendige Material für den Austausch bzw. die erneute Verknüpfung zugänglich machen. Für den veränderten Gecko-Java-Teil zusätzlich die tatsächlich ausgelieferten Änderungen samt MPL-Hinweisen bereitstellen ([MPL 2.0, § 3.2](https://www.mozilla.org/MPL/2.0/#distribution-of-executable-form)). Ein Verweis auf „Gecko 162“ und diese Anleitung allein sind keine Freigabe.
