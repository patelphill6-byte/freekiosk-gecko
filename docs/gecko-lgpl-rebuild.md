# Rebuilding and replacing Gecko's LGPL libraries

[Deutsch](gecko-lgpl-rebuild.de.md)

This guide is for developers who want to modify the Gecko libraries that ship with this app. **Nothing here is required for a normal installation.** These steps do not change Home Assistant or the settings of the original FreeKiosk app.

## 1. Start from the matching source

Fire-Test Beta 5 uses GeckoView **162.0.20261204170453**, based on Mozilla Git commit [`28eab01ab96ba4885f9f693a946bf027b7d15658`](https://github.com/mozilla-firefox/firefox/commit/28eab01ab96ba4885f9f693a946bf027b7d15658) ([full source archive](https://codeload.github.com/mozilla-firefox/firefox/tar.gz/28eab01ab96ba4885f9f693a946bf027b7d15658), Mercurial `9fa68de01c402c443a7c85fd9b4d5f6ca3405a07`). **Do not** use the Firefox desktop source archive with the same version number. Beta 5 uses Mozilla's native Gecko files unchanged but disables Google-dependent passkeys in the Java portion. A full rebuild of Fire-Test also requires the published MPL Java changes and the instructions for that exact Fire-Test revision. Replacing the three native libraries leaves the Java portion of the input APK unchanged.

| File | Relevant parts of the Mozilla source tree |
| --- | --- |
| `liblgpllibs.so` | `config/external/lgpllibs/`, `media/libsoundtouch/` (Mozilla’s WASI/RLBox build path) |
| `libmozavcodec.so`, `libmozavutil.so` | `media/ffvpx/` (Mozilla's FFmpeg variant; see `README_MOZILLA` and `COPYING.LGPLv2.1`) |

[Gecko source provenance](gecko-source-provenance.md) · Mozilla's license inventories: [ARM64](https://firefox-ci-tc.services.mozilla.com/api/queue/v1/task/EQdaYAemSZq6PFXu24B5WA/artifacts/public/build/licenses.json) and [ARMv7](https://firefox-ci-tc.services.mozilla.com/api/queue/v1/task/cKdo55v9Sei61u0N25zNAw/artifacts/public/build/licenses.json).

## 2. Build the native libraries

On a Linux build machine with sufficient free disk space, follow [Mozilla's prerequisites for building GeckoView locally](https://source.firefox.dev/docs/mobile/android/geckoview/contributor/geckoview-quick-start.html) using the **pinned source tree above**. With `./mach bootstrap`, select a full Android build, **not an artifact build**, which would reuse prebuilt native libraries. Keep the bootstrap-provided Android SDK/NDK configuration where appropriate for both targets. Make your changes to the library source.

Use **separate** Mozconfigs and object directories for ARM64 and ARMv7. Include the following minimum options in each local Android configuration. Do not copy the CI configuration verbatim: it refers to Taskcluster directories and internal API key files.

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

Copy the three target libraries from each Android object directory into `rebuilt/arm64-v8a/` and `rebuilt/armeabi-v7a/`, respectively. Do not use host or desktop libraries, or libraries from a different Gecko version. If you change only one architecture or one library, preserve the other files by extracting them from the **same input APK** (`unzip -j INPUT.apk 'lib/arm64-v8a/liblgpllibs.so' -d rebuilt/arm64-v8a`, and likewise for the other files).

Before packaging, compare the original and rebuilt files with `llvm-readelf -h -d --dyn-syms --wide FILE.so`: ELF class, target architecture, SONAME, linked dependencies, and the symbols expected by Gecko must be compatible. The helper below checks the architecture but cannot guarantee runtime compatibility. If your changes break native compatibility, do not mix individual files; rebuild GeckoView as a matching set and build it with the matching FreeKiosk source.

## 3. Replace the libraries and sign the APK

Use Python 3, a JDK, and [Android Build Tools](https://developer.android.com/tools/apksigner) with `zipalign` and `apksigner`. Run these commands from the FreeKiosk source root. `INPUT.apk` is a copy of the input APK, not the installed app.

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

The helper replaces only the six library files and removes the old signature. Android will **not accept a self-signed APK as an update** to a differently signed APK with the same app ID. Do not uninstall a functioning kiosk app to test a replacement. Use a separate device, or build from source under a separate app ID for a parallel installation and check the provider IDs too. Keep your keystore private.

## 4. Verify the result and document distribution

- On a separate Android or Fire device, confirm the kiosk is actually using Gecko and try audio and video playback **inside Gecko**. Exercising only a volume webhook does not test the replacement media libraries. Check the app ABI used by the device.
- **Verified so far:** All six Beta 4 library files were modified with a non-loaded marker, replaced, re-signed, extracted, and checked byte for byte. Beta 5 contains the same native Mozilla files. Both FFVPX libraries were also rebuilt for both ARM architectures and passed static/package checks. **Not verified:** Fire runtime with the rebuilt replacement libraries, or a full source rebuild of the SoundTouch-containing `liblgpllibs.so` using Mozilla's WASI/RLBox path. The Beta 5 device test used the original Mozilla libraries.
- For public APK distribution, document how [LGPL 2.1, especially §§ 4 and 6](https://github.com/mozilla-firefox/firefox/blob/28eab01ab96ba4885f9f693a946bf027b7d15658/media/ffvpx/COPYING.LGPLv2.1) is met: provide the corresponding sources and notices, do not restrict application users from modifying the LGPL components or reverse engineering to debug those modifications, and make the required replacement or relinking materials available. For the modified Gecko Java code, provide the actual modifications and their notices as well ([MPL 2.0 § 3.2](https://www.mozilla.org/MPL/2.0/#distribution-of-executable-form)). Neither the version number nor this guide alone substitutes for those materials. The incomplete device testing above is a project QA limitation, not a claim that the LGPL requires such tests.
