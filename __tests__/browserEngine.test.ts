import { canUseGecko, parseBrowserEngine } from '../src/utils/browserEngine';

describe('browser engine selection', () => {
  it('defaults the fork to Gecko and honors the saved fallback', () => {
    expect(parseBrowserEngine(undefined)).toBe('gecko');
    expect(parseBrowserEngine('gecko')).toBe('gecko');
    expect(parseBrowserEngine('webview')).toBe('webview');
  });

  it('supports Home Assistant and Music Assistant URLs via HTTP or HTTPS', () => {
    expect(canUseGecko('http://192.168.1.5:8123/dashboard/home', false)).toBe(true);
    expect(canUseGecko('https://music.home.local', false)).toBe(true);
  });

  it('never sends local or privileged schemes or WebView-only configurations to Gecko', () => {
    for (const url of ['', 'file:///local.html', 'content://files/123', 'javascript:alert(1)', 'http:///']) {
      expect(canUseGecko(url, false)).toBe(false);
    }
    expect(canUseGecko('https://example.test', true)).toBe(false);
  });
});
