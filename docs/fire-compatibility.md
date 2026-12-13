# Amazon Fire compatibility

[Deutsch](fire-compatibility.de.md)

The ARM build requires **Android 8 (API 26) or newer** and supports **32-bit ARM (`armeabi-v7a`) and 64-bit ARM (`arm64-v8a`)**. On the Amazon models below, the relevant systems are **Fire OS 7** (Android 9) and **Fire OS 8** (Android 11). The Android SDK version used to compile the app is not a tablet requirement.

| Fire tablet | Fire OS | Status |
| --- | --- | --- |
| Fire HD 10, one privately tested device | — | Gecko kiosk and volume-key remapping confirmed in everyday use; not a comprehensive device test |
| Fire HD 10 (2019, 2021/Plus, 2023) | 7 or 8 | Meets the system requirements; not all variants tested |
| Fire HD 8 (2018) | 7 after an update | Meets the system requirements only after updating; not tested |
| Fire HD 8 (2020/Plus, 2022/Plus, 2024) | 7 or 8 | Meets the system requirements; not tested |
| Fire 7 (2019) | 7 after an update | Meets the system requirements only after updating; its 1 GB of RAM is not recommended for demanding dashboards |
| Fire 7 (2022), Fire Max 11 (2023) | 8 | Meets the system requirements; not tested |
| Fire HD 10 (2017), older Kindle Fire/HDX, and all devices on Fire OS 6 or earlier | ≤ 6 | Not compatible: Android API level is too old |

These are not guarantees of smooth scrolling, kiosk lockdown, support for child profiles, or volume-button remapping. The buttons can be remapped only if Fire OS forwards the events to the visible kiosk. Find your model and Fire OS version under **Settings → Device Options** or **System Updates** on the tablet.

Sources: [Amazon Fire HD specifications](https://developer.amazon.com/docs/device-specs/ft-device-specifications-firehd-models) · [Amazon Fire specifications](https://developer.amazon.com/docs/device-specs/ft-device-specifications-fire-models) · [Amazon: models and available firmware](https://digprjsurvey.amazon.com/csad/help/node/G2JXLC4L34GX73TE).
