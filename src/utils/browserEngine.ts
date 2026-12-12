import AsyncStorage from '@react-native-async-storage/async-storage';

export type BrowserEngine = 'gecko' | 'webview';
export const BROWSER_ENGINE_KEY = '@kiosk_browser_engine';

export function parseBrowserEngine(value: string | null | undefined): BrowserEngine {
  return value === 'webview' ? 'webview' : 'gecko';
}

export async function getBrowserEngine(): Promise<BrowserEngine> {
  return parseBrowserEngine(await AsyncStorage.getItem(BROWSER_ENGINE_KEY));
}

export async function saveBrowserEngine(engine: BrowserEngine): Promise<void> {
  await AsyncStorage.setItem(BROWSER_ENGINE_KEY, engine);
}

export function canUseGecko(url: string, requiresSystemWebView: boolean): boolean {
  return !requiresSystemWebView && /^https?:\/\/[^/?#\s]+/i.test(url.trim());
}
