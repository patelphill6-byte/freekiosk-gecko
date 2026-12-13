# Home Assistant: Remap the volume buttons

[Deutsch](home-assistant-volume.de.md)

FreeKiosk Gecko can send the physical **Volume Up** and **Volume Down** buttons to a Wi-Fi speaker or AV receiver instead of changing the tablet volume. Each press sends a POST request with `{"direction":"up"}` or `{"direction":"down"}` to a webhook you choose. This guide uses Home Assistant to handle it.

## 1. Check the target in Home Assistant

Go to **Developer Tools → States** and find the desired `media_player` entity. While the device is on, it must report a numeric `volume_level` attribute and support the `media_player.volume_set` action. If your device has several entities, choose the one that changes its **physical volume**. For an Audio Pro A26, that may be its LinkPlay entity. Start testing at low volume.

## 2. Create the automation

Go to **Settings → Automations & Scenes → Create automation → Create new automation**, then select **Edit in YAML** from the top-right menu. Replace the existing editor contents with the example below and change two values:

- **`webhook_id`**: Generate a long, random ID, for example with `openssl rand -hex 24`. Never use the placeholder as your real ID. Treat it like a password.
- **`player`**: Enter your own `media_player` entity. `schritt: 0.03` changes the level by three percentage points, within the range of 0–100%.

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

Save and make sure the automation is enabled. This YAML describes **one automation** for the UI editor, not a complete `configuration.yaml`.

## 3. Connect FreeKiosk Gecko

1. Open **Security → Volume Control → Send to webhook**.
2. Enter an address the tablet can reach directly, for example `http://homeassistant.local:8123/api/webhook/DEINE_GEHEIME_ID`. If the hostname does not resolve, use the local Home Assistant address. Prefer HTTPS with a certificate the tablet trusts if already configured. Use the final URL: the client does not follow redirects.
3. With the target device on, select **Test quieter** and verify that the speaker really gets quieter. Save, then try the physical volume buttons on a Gecko page or dashboard tile.

**Use only on your own network.** The webhook ID is the secret; no Home Assistant token is needed. Leave `local_only: true` enabled, do not expose the webhook via port forwarding or a public reverse proxy, and never post its URL in GitHub issues or screenshots. HTTP sends the URL unencrypted, so use HTTP only on a trusted LAN. FreeKiosk does not include that URL in portable settings exports.

## Troubleshooting

- **HTTP 200, but the volume does not change:** The response does not confirm the speaker action. Check the automation trace and target entity in Home Assistant. The automation deliberately skips devices that are off, unavailable, or not reporting a volume level.
- **Test buttons work, but physical buttons do not:** The kiosk must be visible and Android has to deliver the button events to it. The buttons are not remapped in settings or outside the kiosk.
- **Volume Up opens the PIN screen:** The optional five-press Volume Up shortcut remains active when enabled. The first four presses can already raise the target volume. Use the touch gesture to open settings or disable the shortcut.

Sources: [Home Assistant webhooks](https://www.home-assistant.io/triggers/webhook/) · [Media player actions](https://www.home-assistant.io/integrations/media_player/) · [LinkPlay](https://www.home-assistant.io/integrations/linkplay/).
