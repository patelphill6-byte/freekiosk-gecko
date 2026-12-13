import AsyncStorage from '@react-native-async-storage/async-storage';
import { StorageService } from '../src/utils/storage';

describe('physical volume webhook settings', () => {
  const url = 'http://homeassistant.local:8123/api/webhook/private-test-token';

  beforeEach(async () => { await AsyncStorage.clear(); });

  it('saves the mode and address together, but excludes both from portable remap configuration', async () => {
    await StorageService.saveVolumeKeySettings('webhook', ` ${url} `);
    expect(await StorageService.getVolumeControlMode()).toBe('webhook');
    expect(await StorageService.getVolumeKeyWebhookUrl()).toBe(url);
    const exported = await StorageService.exportConfig();
    expect((exported.security as Record<string, unknown>).volumeControlMode).toBe('normal');
    expect(JSON.stringify(exported)).not.toContain('private-test-token');
  });

  it('removes the webhook and restores normal volume on factory settings reset', async () => {
    await StorageService.saveVolumeKeySettings('webhook', url);
    await StorageService.clearAll();
    expect(await StorageService.getVolumeControlMode()).toBe('normal');
    expect(await StorageService.getVolumeKeyWebhookUrl()).toBe('');
  });
});
