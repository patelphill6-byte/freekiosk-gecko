# Lizenz- und Veröffentlichungsprüfung

[English](release-license-review.md)

**Ergebnis:** Für den geprüften **Quellstand** wurde kein Lizenzverstoß festgestellt. Für eine öffentliche **APK** wurde keine Freigabe erteilt. Geprüft wurden der Fork-Diff zum gepinnten Upstream, die hinzugekommenen Abhängigkeiten und Build-Werkzeuge, die Lizenzhinweise der ausgelieferten Test-APK und die Publikationspfade. Das ist keine Rechtsberatung, vollständige Neuprüfung sämtlicher Upstream-Dateien oder Freigabe durch die Rechteinhaber.

Die Bestandsaufnahme unten betrifft die ursprüngliche Beta 4. Beta 5 entfernt ML Kit und Play Services und enthält zwei geänderte Mozilla-Java-Dateien in Quellform unter MPL. Die unveränderten nativen Gecko-Dateien und der exakte Quellstand sind belegt. Der Laufzeittest mit neu gebauten LGPL-Dateien steht aus. [Beta 5](../FIRE-TEST.md) · [LGPL-Anleitung](gecko-lgpl-rebuild.md).

| Bestandteil | Befund |
| --- | --- |
| FreeKiosk (MIT) | Unverändertes Copyright und vollständiger Text in `LICENSE`. Der Fork wird als inoffiziell gekennzeichnet. Der neue Build-Stand packt auch `assets/LICENSE` zusätzlich zu den Third-Party Notices. |
| GeckoView 162 (MPL-2.0) | Offizielle Abhängigkeit von Mozilla Maven; kein Mozilla-Quellcode in den Fork kopiert oder dort geändert. Die eigenen Dateien werden nicht durch die getrennte Einbindung unter die MPL gestellt. Beide nativen ARM-`libxul.so` der Test-APK stimmen bytegenau mit Mozillas AAR überein. Das eingebettete `about:license` ist vorhanden. Vor öffentlicher APK-Verteilung müssen der Lizenzhinweis und ein erreichbarer, **vollständiger passender** Quellstand für den nativen Gecko-Build sichergestellt sein ([MPL § 3.2](https://www.mozilla.org/MPL/2.0/#distribution-of-executable-form)). Der exakte Quellbaum und die Übereinstimmung der ARM-Dateien sind im [Gecko-Quellnachweis](gecko-source-provenance.md) dokumentiert. Das gleichnamige Desktop-Quellarchiv wurde als nicht passend ausgeschlossen. |
| RN-Gradle-Patch / Gradle-Wrapper | React Native Gradle Plugin MIT-Hinweis ergänzt; Gradle Wrapper Apache-2.0 samt Lizenztext im JAR. Beides sind Build-Werkzeuge, keine App-Bibliotheken. |
| AndroidX/Media3/Kotlin/SnakeYAML und geerbte Abhängigkeiten | Eigene Lizenzen bleiben bestehen. Die Upstream-Hinweise für PDF.js, Schriften, Modelle und die anderen Bibliotheken bleiben erhalten. Die älteren Dependency-Scans darin sind ausdrücklich keine Bestandsaufnahme dieses Forks. |
| Google ML Kit und Play Services FIDO | ML Kit (Upstream) und FIDO (über GeckoView) sind tatsächlich Teil des Android-Abhängigkeitsbaums. Das Abschalten der Cloud-Funktion entfernt sie nicht. Es gelten separate Google-Bedingungen. Eine pauschale Lizenzfreigabe für Weiterverteilung der Test-APK lässt sich daraus nicht ableiten. |

Die private Beta 4 hatte bereits die ursprünglichen Third-Party Notices, Mozillas internes `about:license` und einen Quellenhinweis in der Begleitdokumentation, aber keinen GeckoView-Eintrag in der mitgelieferten Notice-Datei und keine separate vollständige MIT-Datei im APK. Der neue Quellstand ergänzt beides für künftige Builds. Die bisherige APK bleibt unverändert und ist kein öffentliches Release-Asset.

## Was gehört auf GitHub?

- In einen echten Fork nur die geprüften Quellcode-Commits auf Basis des angegebenen Upstream-Commits übernehmen; **keine alten ZIPs, privaten YAML-Dateien, Webhook-Adressen oder APKs** veröffentlichen. Die Beispielautomation unter `examples/` verwendet Platzhalter.
- Für das Wiki eine neue Seite aus `home-assistant-volume.md` erstellen. Die geerbte automatische Wiki-Synchronisierung wurde im vorbereiteten Stand entfernt, damit keine Wiki-Seiten überschrieben oder gelöscht werden.
- CI darf Builds prüfen, lädt aber keine APK hoch. **Vor einem späteren Binärrelease:** Google-Bedingungen für den konkreten Build und die verbleibenden Bibliotheken klären, vollständigen Gecko-Quelllink an Empfänger geben, die Bedingungen der konkret enthaltenen Gecko-Drittkomponenten prüfen (Mozillas Sammelhinweise nennen auch LGPL-Bibliotheken), Notices verifizieren und mit einem privaten Release-Schlüssel signieren. Die öffentliche Upstream-Debugsignatur ist kein sicherer Release-Schlüssel; eine andere Signatur kann ein bestehendes Test-APK nicht direkt aktualisieren.

Primärquellen: [FreeKiosk MIT](https://github.com/RushB-fr/freekiosk/blob/8065c68e2330e06f6b312df5b816e4ba89cb33ec/LICENSE) · [Mozilla MPL FAQ](https://www.mozilla.org/MPL/2.0/FAQ/) · [Mozilla Maven](https://maven.mozilla.org/maven2/org/mozilla/geckoview/geckoview/162.0.20261204170453/) · [Google ML Kit](https://developers.google.com/ml-kit/terms) · [Android SDK](https://developer.android.com/studio/terms).
