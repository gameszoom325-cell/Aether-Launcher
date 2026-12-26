import React from 'react';
import { useLauncher } from './state/launcherStore';
import { OnboardingScreen } from './screens/OnboardingScreen';
import { HomeScreen } from './screens/HomeScreen';
import { AppDrawerScreen } from './screens/AppDrawerScreen';
import { SearchScreen } from './screens/SearchScreen';
import { WidgetsScreen } from './screens/WidgetsScreen';
import { VaultScreen } from './screens/VaultScreen';
import { SettingsScreen } from './screens/SettingsScreen';
import { AppContextSheet } from './components/AppContextSheet';
import { FullScreenWallpaperPreview } from './screens/settings/WallpaperPanes';

export const App: React.FC = () => {
  const { screen, wallpaperPreview, toastMessage } = useLauncher();

  return (
    <div
      className="relative w-full h-[100dvh] overflow-hidden select-none"
      style={{
        backgroundColor: 'var(--aether-bg)',
        color: 'var(--aether-on-surface)',
      }}
    >
      {screen === 'onboarding' && <OnboardingScreen />}
      {screen === 'home' && <HomeScreen />}
      {screen === 'drawer' && <AppDrawerScreen />}
      {screen === 'search' && <SearchScreen />}
      {screen === 'widgets' && <WidgetsScreen />}
      {screen === 'vault' && <VaultScreen />}
      {screen === 'settings' && <SettingsScreen />}

      <AppContextSheet />

      {wallpaperPreview && <FullScreenWallpaperPreview session={wallpaperPreview} />}

      {toastMessage && (
        <div
          role="status"
          aria-live="polite"
          className="fixed bottom-16 left-1/2 -translate-x-1/2 z-[60] max-w-[90vw] px-4 py-2 rounded-lg text-[12px] font-aether-mono aether-fade-up pointer-events-none truncate"
          style={{
            backgroundColor: 'var(--aether-surface-container-high)',
            color: 'var(--aether-on-surface)',
            border: '1px solid var(--aether-border-bright)',
          }}
        >
          {toastMessage}
        </div>
      )}
    </div>
  );
};

export default App;
