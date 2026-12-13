# Amazon-Fire-Kompatibilität

[English](fire-compatibility.md)

Der ARM-Build benötigt **Android 8 (API 26) oder neuer** und unterstützt **ARM 32 Bit (`armeabi-v7a`) und ARM 64 Bit (`arm64-v8a`)**. Bei den hier gelisteten Amazon-Modellen kommen praktisch **Fire OS 7** (Android 9) oder **Fire OS 8** (Android 11) infrage. Die zum Kompilieren benötigte Android-SDK-Version ist keine Anforderung an das Tablet.

| Fire-Tablet | Fire OS | Status |
| --- | --- | --- |
| Fire HD 10, ein privat getestetes Gerät | — | Gecko-Kiosk und Lautstärkeumleitung im Alltag vom Tester bestätigt; kein vollständiger Gerätetest |
| Fire HD 10 (2019, 2021/Plus, 2023) | 7 bzw. 8 | Systemanforderungen erfüllt; nicht alle Varianten getestet |
| Fire HD 8 (2018) | 7 nach Update | Erfüllt die Systemanforderungen erst nach Update; nicht getestet |
| Fire HD 8 (2020/Plus, 2022/Plus, 2024) | 7 bzw. 8 | Systemanforderungen erfüllt, nicht getestet |
| Fire 7 (2019) | 7 nach Update | Systemanforderungen erst nach Update erfüllt; mit 1 GB RAM keine Empfehlung für schwere Dashboards |
| Fire 7 (2022), Fire Max 11 (2023) | 8 | Systemanforderungen erfüllt, nicht getestet |
| Fire HD 10 (2017), alte Kindle Fire/HDX und alle Geräte auf Fire OS 6 oder älter | ≤ 6 | Nicht kompatibel, Android-API zu alt |

Das sind keine Versprechen für flüssiges Scrollen, Kiosk-Sperren, Kinderprofile oder die Lautstärketasten. Letztere sind nur umbelegbar, wenn das Fire OS sie an den sichtbaren Kiosk weitergibt. Modell und Fire-OS-Version stehen auf dem Tablet unter **Einstellungen → Geräteoptionen** bzw. **Systemupdates**.

Quellen: [Amazon Fire HD: technische Daten](https://developer.amazon.com/docs/device-specs/ft-device-specifications-firehd-models) · [Amazon Fire: technische Daten](https://developer.amazon.com/docs/device-specs/ft-device-specifications-fire-models) · [Amazon: Modelle und verfügbare Firmware](https://digprjsurvey.amazon.com/csad/help/node/G2JXLC4L34GX73TE).
