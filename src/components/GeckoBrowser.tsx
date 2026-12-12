import React, { forwardRef, useEffect, useImperativeHandle, useRef, useState } from 'react';
import {
  ActivityIndicator,
  HostComponent,
  NativeSyntheticEvent,
  StyleSheet,
  Text,
  TouchableOpacity,
  UIManager,
  View,
  ViewProps,
  findNodeHandle,
  requireNativeComponent,
} from 'react-native';
import { useTranslation } from 'react-i18next';
import type { WebViewComponentProps, WebViewComponentRef } from './WebViewComponent';

type GeckoEvent = {
  kind: 'loading' | 'loaded' | 'error' | 'crash' | 'navigation' | 'interaction';
  url?: string;
  description?: string;
  title?: string;
  canGoBack?: boolean;
  canGoForward?: boolean;
  isTap?: boolean;
  x?: number;
  y?: number;
};

interface NativeProps extends ViewProps {
  sourceUrl: string;
  onGeckoEvent: (event: NativeSyntheticEvent<GeckoEvent>) => void;
}

const GeckoView: HostComponent<NativeProps> = requireNativeComponent('FKGeckoBrowser');

export default forwardRef<WebViewComponentRef, WebViewComponentProps>(function GeckoBrowser(props, ref) {
  const view = useRef<React.ComponentRef<typeof GeckoView>>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string>();
  const { t } = useTranslation();

  function command(name: string) {
    const tag = findNodeHandle(view.current);
    if (tag != null) UIManager.dispatchViewManagerCommand(tag, name, []);
  }

  useImperativeHandle(ref, () => ({
    goBack: () => command('back'),
    goForward: () => command('forward'),
    reload: () => command('reload'),
    scrollToTop: () => command('scrollTop'),
    clearCache: () => command('clearCache'),
    pauseMedia: () => command('pauseMedia'),
    resumeMedia: () => command('resumeMedia'),
  }));

  useEffect(() => {
    if (!props.autoReload || !error) return;
    const timeout = setTimeout(() => command('reload'), 10000);
    return () => clearTimeout(timeout);
  }, [error, props.autoReload]);

  useEffect(() => {
    if (props.mediaGuard) command(props.inactive || props.initialMediaPaused ? 'pauseMedia' : 'resumeMedia');
  }, [props.inactive, props.initialMediaPaused, props.mediaGuard]);

  useEffect(() => {
    // Unlike the stock WebView, this native surface does not expose a JavaScript bridge.
    // Acknowledge the queued item so a later engine switch cannot unexpectedly execute it.
    if (props.jsToExecute) props.onJsExecuted?.();
  }, [props.jsToExecute, props.onJsExecuted]);

  function handleEvent({ nativeEvent: e }: NativeSyntheticEvent<GeckoEvent>) {
    switch (e.kind) {
      case 'loading':
        setError(undefined);
        setLoading(true);
        break;
      case 'loaded':
        setError(undefined);
        setLoading(false);
        break;
      case 'error':
        setLoading(false);
        setError(e.description ?? t('components.webView.loading'));
        break;
      case 'crash':
        setLoading(false);
        setError('GeckoView');
        props.onRenderProcessGone?.(true);
        break;
      case 'navigation':
        props.onNavigationStateChange?.({
          title: e.title ?? '',
          canGoBack: e.canGoBack ?? false,
          canGoForward: e.canGoForward ?? false,
        });
        if (e.url) props.onPageNavigated?.(e.url);
        break;
      case 'interaction':
        if (props.reportPageTouches) props.onPageTouch?.();
        props.onUserInteraction?.({ isTap: e.isTap, x: e.x, y: e.y });
        break;
    }
  }

  return (
    <View style={styles.container}>
      <GeckoView style={styles.container} sourceUrl={props.url} onGeckoEvent={handleEvent} />
      {loading && (
        <View pointerEvents="none" style={styles.loading}>
          <ActivityIndicator size="large" color="#8ab4ff" />
        </View>
      )}
      {error && (
        <View style={styles.error}>
          <Text style={styles.text}>{error}</Text>
          {!props.hideErrorUrl && <Text style={styles.text}>{props.url}</Text>}
          <TouchableOpacity onPress={() => command('reload')}>
            <Text style={styles.link}>↻ {t('common.retry', { defaultValue: 'Retry' })}</Text>
          </TouchableOpacity>
          <TouchableOpacity
            onPress={() => props.onUserInteraction?.({ isTap: true, x: 0, y: 0, fromFallbackButton: true })}
          >
            <Text style={styles.link}>⚙ {t('common.settings', { defaultValue: 'Settings' })}</Text>
          </TouchableOpacity>
        </View>
      )}
    </View>
  );
});

const styles = StyleSheet.create({
  container: { flex: 1, backgroundColor: '#17191d' },
  loading: { ...StyleSheet.absoluteFillObject, alignItems: 'center', justifyContent: 'center' },
  error: {
    ...StyleSheet.absoluteFillObject, alignItems: 'center', justifyContent: 'center',
    backgroundColor: '#17191d', padding: 24,
  },
  text: { color: '#fff', textAlign: 'center', marginBottom: 8 },
  link: { color: '#8ab4ff', textAlign: 'center', padding: 12 },
});
