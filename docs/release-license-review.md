# License and release review

[Deutsch](release-license-review.de.md)

The review found no license violation in the inspected **source revision**. It covered the fork changes against pinned upstream, additional dependencies and build tools, notices in the supplied test APK, and publication paths. It was not legal advice, a review of every upstream file, or clearance from any rights holder.

The historical inventory below concerns Beta 4. The [public Beta 5 pre-release](https://github.com/patelphill6-byte/freekiosk-gecko/releases/tag/v2.1.1-beta.5-fire-test) is a different APK. Beta 5 removes ML Kit and Play Services and ships two modified Mozilla Java files in source form under the MPL. The native Gecko binaries are unchanged and their exact source revision is documented. Runtime testing with rebuilt LGPL replacements remains outstanding. [Beta 5](../FIRE-TEST.md) · [LGPL guide](gecko-lgpl-rebuild.md).

| Component | Findings |
| --- | --- |
| FreeKiosk (MIT) | Unchanged copyright notice and full text in `LICENSE`. The fork is identified as unofficial. The newer build includes `assets/LICENSE` as well as the third-party notices. |
| GeckoView 162 (MPL-2.0) | Beta 4 used the official Mozilla Maven dependency without copying or modifying Mozilla sources in the fork. Beta 5 provides the two modified Java sources separately under the MPL. Independent files retain their own licenses. The two native ARM `libxul.so` libraries in the test APK match Mozilla's AAR byte for byte. The embedded `about:license` is present. Any public APK needs notices and an accessible, **complete matching** source for the native Gecko build ([MPL § 3.2](https://www.mozilla.org/MPL/2.0/#distribution-of-executable-form)). The [Gecko source provenance](gecko-source-provenance.md) identifies the exact tree and the ARM file comparison; the desktop source archive with the same version number was ruled out. |
| React Native Gradle patch / Gradle Wrapper | Added the React Native Gradle plugin's MIT notice. The Gradle Wrapper is Apache-2.0, with its license text inside the JAR. Both are build tools, not app libraries. |
| AndroidX, Media3, Kotlin, SnakeYAML, and inherited dependencies | Their own licenses still apply. The upstream notices for PDF.js, fonts, models, and other libraries remain in place. The older dependency scans in those notices are not an inventory of this fork. |
| Google ML Kit and Play Services FIDO | ML Kit (from upstream) and FIDO (via GeckoView) were in Beta 4's Android dependency graph; disabling cloud features did not remove them. They come with separate Google terms and the audit did not establish blanket redistribution permission for the old test APK. Beta 5 removes these runtime dependencies. |

The private Beta 4 already contained upstream's third-party notices, Mozilla's internal `about:license`, and a source pointer in its documentation, but no GeckoView entry in the bundled notices and no separate, complete MIT file inside the APK. The newer source includes both for newer builds. The original Beta 4 APK is unchanged and is not a public release asset.

## What belongs on GitHub?

- Apply only reviewed source commits to the actual fork on the indicated upstream base. Do not put obsolete ZIPs, private YAML, webhook URLs, or APK binaries in the source branch. The automation under `examples/` uses placeholders.
- Use [the Home Assistant guide](home-assistant-volume.md) for the wiki. Inherited automatic wiki synchronization was removed so it cannot overwrite or delete pages.
- CI can verify builds but does not publish APKs. For a public binary release, verify the actual dependencies and notices, provide the complete corresponding Gecko source and required LGPL replacement materials, and sign with a private release key. The public upstream debug signature is not suitable for a release; Android does not accept a differently signed APK as an update to an app with the same ID.

Primary sources: [FreeKiosk MIT](https://github.com/RushB-fr/freekiosk/blob/8065c68e2330e06f6b312df5b816e4ba89cb33ec/LICENSE) · [Mozilla MPL FAQ](https://www.mozilla.org/MPL/2.0/FAQ/) · [Mozilla Maven POM](https://maven.mozilla.org/maven2/org/mozilla/geckoview/geckoview/162.0.20261204170453/geckoview-162.0.20261204170453.pom) · [Google ML Kit](https://developers.google.com/ml-kit/terms) · [Android SDK](https://developer.android.com/studio/terms).
