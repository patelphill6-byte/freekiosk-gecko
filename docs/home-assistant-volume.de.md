# Home Assistant: Lautstärketasten umbelegen

[English](home-assistant-volume.md)

Die Tasten **Lauter** und **Leiser** können in FreeKiosk Gecko statt des Tablets z. B. einen WLAN-Lautsprecher oder AV-Receiver steuern. Die App sendet pro Tastendruck ein JSON-Objekt mit `{"direction":"up"}` oder `{"direction":"down"}` an einen frei einstellbaren Webhook. Hier wertet Home Assistant den Aufruf aus.

## 1. Ziel in Home Assistant prüfen

Unter **Entwicklerwerkzeuge → Zustände** die gewünschte `media_player`-Entität suchen. Sie muss bei eingeschaltetem Gerät ein numerisches Attribut `volume_level` liefern und die Aktion `media_player.volume_set` unterstützen. Bei mehreren Entitäten für dasselbe Gerät die wählen, die die **physische Lautstärke** ändert. Bei einem Audio Pro A26 kann das z. B. die LinkPlay-Entität sein. Zuerst bei niedriger Lautstärke testen.

## 2. Automation anlegen

**Einstellungen → Automatisierungen & Szenen → Automation erstellen → Neue Automation**, dann im Menü oben rechts **In YAML bearbeiten**. Den vorhandenen Inhalt durch den folgenden Block ersetzen. Zwei Werte ändern:

- **`webhook_id`**: Eine lange, zufällige ID erzeugen, etwa mit `openssl rand -hex 24`. Nicht den Platzhalter verwenden und die ID wie ein Passwort behandeln.
- **`player`**: Die eigene `media_player`-Entität eintragen. `schritt: 0.03` bewegt den Regler um drei Prozentpunkte. Der Bereich bleibt bei 0–100 %.

```yaml
alias: FreeKiosk Gecko - Lautstärketasten
description: Ändert die Lautstärke eines auswählbaren Media Players im lokalen Netzwerk.
triggers:
  - trigger: webhook
    webhook_id: "HIER_EIGENE_ZUFAELLIGE_WEBHOOK_ID_EINTRAGEN"
    allowed_methods:
      - POST
    local_only: true
conditions:
  - condition: template
    value_template: >-
      {{ trigger.json is defined and trigger.json is mapping
         and trigger.json.get('direction') in ['up', 'down'] }}
actions:
  - variables:
      player: media_player.beispiel_lautsprecher
      schritt: 0.03
  - condition: template
    value_template: >-
      {{ states(player) not in ['unknown', 'unavailable', 'off']
         and is_number(state_attr(player, 'volume_level')) }}
  - action: media_player.volume_set
    target:
      entity_id: "{{ player }}"
    data:
      volume_level: >-
        {% set alt = state_attr(player, 'volume_level') | float %}
        {% set delta = schritt if trigger.json.direction == 'up' else -schritt %}
        {{ [[alt + delta, 0] | max, 1] | min | round(2) }}
mode: queued
max: 8
```

Speichern und sicherstellen, dass die Automation aktiviert ist. Die YAML-Datei enthält **eine** Automation für den UI-Editor, keine vollständige `configuration.yaml`.

## 3. FreeKiosk Gecko verbinden

1. **Sicherheit → Lautstärkeregelung → An Webhook senden** öffnen.
2. Die direkt vom Tablet erreichbare Adresse eintragen: `http://homeassistant.local:8123/api/webhook/DEINE_GEHEIME_ID`. Wenn der Hostname nicht auflösbar ist, die lokale Home-Assistant-Adresse verwenden. Bevorzugt HTTPS mit einem vom Tablet akzeptierten Zertifikat nutzen, sofern bereits eingerichtet. Die finale Adresse eintragen: Der Webhook-Client folgt keinen Weiterleitungen.
3. Bei eingeschaltetem Ziel zuerst **Leiser testen** und am Gerät prüfen, ob sich die Lautstärke wirklich ändert. Danach speichern und die physischen Tasten auf einer Gecko-Seite bzw. Dashboard-Kachel ausprobieren.

**Nur im eigenen Netz verwenden.** Die ID ist das Geheimnis; es wird kein Home-Assistant-Token benötigt. `local_only: true` beibehalten, nicht per Portweiterleitung oder öffentlichem Reverse Proxy freigeben, Adresse nicht in GitHub-Issues oder Screenshots posten. HTTP überträgt die URL unverschlüsselt, daher nur im vertrauenswürdigen LAN verwenden. Die URL wird von FreeKiosk nicht in portable Einstellungen exportiert.

## Wenn es nicht klappt

- **HTTP 200, aber die Lautstärke ändert sich nicht:** Die Antwort bestätigt keine Geräteaktion. In der Home-Assistant-Automation den Trace und die Zielentität prüfen. Ein ausgeschaltetes, nicht verfügbares oder nicht meldendes Gerät wird absichtlich nicht gesteuert.
- **Testknöpfe funktionieren, physische Tasten nicht:** Die App muss ihren Kiosk anzeigen und Android muss ihr die Tastenereignisse zustellen. Außerhalb des Kiosks oder in den Einstellungen bleiben die Tasten unverändert.
- **Lauter öffnet die PIN:** Der optionale Fünffach-Lauter-Kurzbefehl bleibt aktiv, wenn er eingeschaltet ist. Die ersten vier Tastendrücke können das Ziel bereits lauter stellen. Nutze zum Öffnen der Einstellungen die Touch-Geste oder deaktiviere den Kurzbefehl.

Quellen: [Home-Assistant-Webhooks](https://www.home-assistant.io/triggers/webhook/) · [Media-Player-Aktionen](https://www.home-assistant.io/integrations/media_player/) · [LinkPlay](https://www.home-assistant.io/integrations/linkplay/).
