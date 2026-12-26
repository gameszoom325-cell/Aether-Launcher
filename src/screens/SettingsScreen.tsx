import React from 'react';
import { ArrowLeft, ChevronRight, Lock, Sparkles } from 'lucide-react';
import { useLauncher } from '../state/launcherStore';
import { APP_VERSION, type SettingsPage } from '../models/types';
import { HomeDrawerPane } from './settings/HomeDrawerPane';
import { AppManagementPane } from './settings/AppManagementPane';
import { WallpaperCustomizerPane } from './settings/WallpaperPanes';
import { FontPickerPane } from './settings/FontPickerPane';
import { IconsCustomizerPane } from './settings/IconsCustomizerPane';
import { FocusProfilesPane } from './settings/FocusProfilesPane';
import {
  AboutPane,
  BackupRestorePane,
  DebugDiagnosticsPane,
  GestureSettingsPane,
  ThemePickerPane,
  VisualEffectsPane,
} from './settings/SubPanes';
import { QuickActionsPane } from './settings/QuickActionsPane';

export const SettingsScreen: React.FC = () => {
  const { settingsPage, setSettingsPage, setScreen, apps, activeProfile, prefs } = useLauncher();
  const goHub = () => setSettingsPage('HUB');
  const hiddenCount = apps.filter((a) => a.isHidden).length;

  const primaryCategories: Array<{
    page: SettingsPage;
    label: string;
    title: string;
    summary: string;
  }> = [
    {
      page: 'FONTS',
      label: '01',
      title: 'Typography',
      summary: `${prefs.fontFamily === 'CUSTOM' ? prefs.customFontName || 'Custom' : prefs.fontFamily.replace(/_/g, ' ')} · Clock ${prefs.clockFontFamily} · Scale ${Math.round(prefs.fontScale * 100)}%`,
    },
    {
      page: 'ICONS',
      label: '02',
      title: 'Iconography',
      summary: `${prefs.iconPackPackage || 'lucide'} · 10 packs · ${Object.keys(prefs.iconOverrides).length} overrides`,
    },
    {
      page: 'WALLPAPERS',
      label: '03',
      title: 'Wallpaper & OLED',
      summary: `Dim ${Math.round(prefs.scrimAlpha * 100)}% · Drawer Blur ${Math.round(prefs.drawerWallpaperBlurDp)}px`,
    },
    {
      page: 'FOCUS',
      label: '04',
      title: 'Focus & Profiles',
      summary: `Active: ${activeProfile.name} · ${prefs.focusMonochrome ? 'Monochrome' : 'Color'} · ${prefs.focusDurationMinutes}m`,
    },
  ];

  const secondaryRows: Array<{ page: SettingsPage; label: string }> = [
    { page: 'HOME_DRAWER', label: 'Home & Drawer' },
    { page: 'APP_MANAGEMENT', label: 'Apps & Folders' },
    { page: 'THEME', label: 'Theme & Colors' },
    { page: 'GESTURES', label: 'Gestures' },
    { page: 'QUICK_ACTIONS', label: 'Quick Actions' },
    { page: 'EFFECTS', label: 'Motion & Effects' },
    { page: 'BACKUP', label: 'Backup & Restore' },
    { page: 'ABOUT', label: 'About' },
  ];

  return (
    <div
      className="fixed inset-0 flex flex-col overflow-hidden"
      style={{ backgroundColor: 'var(--aether-bg)', color: 'var(--aether-on-surface)' }}
    >
      <div className="w-full max-w-[430px] mx-auto flex flex-col h-full">
        {settingsPage === 'HOME_DRAWER' && <HomeDrawerPane onBack={goHub} />}
        {settingsPage === 'APP_MANAGEMENT' && <AppManagementPane onBack={goHub} />}
        {settingsPage === 'WALLPAPERS' && <WallpaperCustomizerPane onBack={goHub} />}
        {settingsPage === 'FONTS' && <FontPickerPane onBack={goHub} />}
        {settingsPage === 'ICONS' && <IconsCustomizerPane onBack={goHub} />}
        {settingsPage === 'FOCUS' && <FocusProfilesPane onBack={goHub} />}
        {settingsPage === 'THEME' && <ThemePickerPane onBack={goHub} />}
        {settingsPage === 'EFFECTS' && <VisualEffectsPane onBack={goHub} />}
        {settingsPage === 'GESTURES' && <GestureSettingsPane onBack={goHub} />}
        {settingsPage === 'QUICK_ACTIONS' && <QuickActionsPane onBack={goHub} />}
        {settingsPage === 'BACKUP' && <BackupRestorePane onBack={goHub} />}
        {settingsPage === 'ABOUT' && (
          <AboutPane
            onBack={goHub}
            onUnlockDiagnostics={() => setSettingsPage('DIAGNOSTICS')}
          />
        )}
        {settingsPage === 'DIAGNOSTICS' && (
          <DebugDiagnosticsPane onBack={() => setSettingsPage('ABOUT')} />
        )}

        {settingsPage === 'HUB' && (
          <div className="flex-1 overflow-y-auto aether-no-scrollbar px-6 pt-4 pb-10 aether-step-fade">
            {/* Top Bar (Reference Exact) */}
            <header className="flex items-center justify-between mb-8">
              <button
                type="button"
                onClick={() => setScreen('home')}
                className="flex items-center gap-2 text-[13px] cursor-pointer hover:opacity-80"
                style={{ color: 'var(--aether-on-surface-variant)' }}
              >
                <ArrowLeft size={16} strokeWidth={1.75} />
                <span>Home</span>
              </button>
              <span
                className="text-[11px] font-aether-mono"
                style={{ color: 'var(--aether-on-surface-disabled)' }}
              >
                v{APP_VERSION}
              </span>
            </header>

            <h1 className="text-[32px] font-medium tracking-[-0.03em] mb-7">
              Aether System
            </h1>

            {/* Editorial Hairline Primary Category Blocks */}
            <section className="border-t" style={{ borderColor: 'var(--aether-border)' }}>
              {primaryCategories.map((cat) => (
                <button
                  key={cat.page}
                  type="button"
                  onClick={() => setSettingsPage(cat.page)}
                  className="w-full py-5 border-b flex items-center justify-between gap-4 text-left cursor-pointer group hover:opacity-90 transition-opacity"
                  style={{ borderColor: 'var(--aether-border)' }}
                >
                  <div className="min-w-0">
                    <div className="flex items-baseline gap-2.5">
                      <span
                        className="text-[11px] font-aether-mono"
                        style={{ color: 'var(--aether-accent)' }}
                      >
                        {cat.label}
                      </span>
                      <span className="text-[19px] font-normal tracking-[-0.015em]">
                        {cat.title}
                      </span>
                    </div>
                    <p
                      className="text-[12px] mt-1 pl-6 truncate"
                      style={{ color: 'var(--aether-on-surface-variant)' }}
                    >
                      {cat.summary}
                    </p>
                  </div>
                  <ChevronRight
                    size={16}
                    strokeWidth={1.5}
                    className="shrink-0 opacity-45 group-hover:opacity-100 transition-opacity"
                  />
                </button>
              ))}

              {/* Widget Canvas shortcut */}
              <button
                type="button"
                onClick={() => setScreen('widgets')}
                className="w-full py-5 border-b flex items-center justify-between gap-4 text-left cursor-pointer group hover:opacity-90 transition-opacity"
                style={{ borderColor: 'var(--aether-border)' }}
              >
                <div className="min-w-0">
                  <div className="flex items-baseline gap-2.5">
                    <span
                      className="text-[11px] font-aether-mono"
                      style={{ color: 'var(--aether-accent)' }}
                    >
                      05
                    </span>
                    <span className="text-[19px] font-normal tracking-[-0.015em]">
                      Widgets &amp; Canvas
                    </span>
                  </div>
                  <p
                    className="text-[12px] mt-1 pl-6 truncate"
                    style={{ color: 'var(--aether-on-surface-variant)' }}
                  >
                    {prefs.homeWidgets.length} placed · Snap 4×4 grid
                  </p>
                </div>
                <ChevronRight
                  size={16}
                  strokeWidth={1.5}
                  className="shrink-0 opacity-45 group-hover:opacity-100 transition-opacity"
                />
              </button>
            </section>

            {/* Compact Secondary Controls */}
            <section className="mt-8">
              <div
                className="text-[11px] font-aether-mono uppercase tracking-[0.06em] mb-2"
                style={{ color: 'var(--aether-on-surface-disabled)' }}
              >
                Configuration
              </div>
              <ul
                className="divide-y divide-[var(--aether-border)] border-y"
                style={{ borderColor: 'var(--aether-border)' }}
              >
                {secondaryRows.map((row) => (
                  <li key={row.page} style={{ borderColor: 'var(--aether-border)' }}>
                    <button
                      type="button"
                      onClick={() => setSettingsPage(row.page)}
                      className="w-full flex items-center justify-between min-h-[46px] text-[14px] cursor-pointer hover:opacity-80"
                    >
                      <span>{row.label}</span>
                      <ChevronRight size={14} className="opacity-40" />
                    </button>
                  </li>
                ))}
              </ul>
            </section>

            {/* Footer Links */}
            <footer className="mt-8 flex items-center justify-between text-[12px] font-aether-mono">
              <button
                type="button"
                onClick={() => setScreen('vault')}
                className="flex items-center gap-1.5 cursor-pointer hover:opacity-80"
                style={{ color: 'var(--aether-on-surface-variant)' }}
              >
                <Lock size={12} />
                <span>Hidden Vault ({hiddenCount})</span>
              </button>

              <button
                type="button"
                onClick={() => setScreen('onboarding')}
                className="flex items-center gap-1.5 cursor-pointer hover:opacity-80"
                style={{ color: 'var(--aether-accent)' }}
              >
                <Sparkles size={12} />
                <span>Run Setup Wizard</span>
              </button>
            </footer>
          </div>
        )}
      </div>
    </div>
  );
};
