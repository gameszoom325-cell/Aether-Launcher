import React, { useMemo, useRef, useState } from 'react';
import {
  Check,
  Download,
  FileJson,
  RefreshCw,
  RotateCcw,
  ShieldCheck,
  Sparkles,
  Trash2,
  Upload,
} from 'lucide-react';
import { useLauncher } from '../../state/launcherStore';
import {
  ACCENT_PALETTES,
  ALL_GESTURE_ACTIONS,
  ALL_GESTURE_TRIGGERS,
  APP_VERSION,
  APP_VERSION_CODE,
  type AetherBackup,
  getDisplayLabel,
  gestureActionLabel,
  gestureTriggerLabel,
  type GestureActionType,
  type GestureTrigger,
  type SurfaceTheme,
  type ThemePolarity,
} from '../../models/types';
import { decodeBackup } from '../../domain/backupCodec';
import {
  AetherSwitch,
  BottomSheetCard,
  DestructiveButton,
  DialogModal,
  HairlineDivider,
  PrimaryButton,
  SecondaryButton,
  SectionHeader,
  SegmentedControl,
  SettingsRow,
  TopBar,
} from '../../components/UiPrimitives';

export const ThemePickerPane: React.FC<{ onBack: () => void }> = ({ onBack }) => {
  const { prefs, updatePrefs, isDarkTheme, showToast } = useLauncher();

  const polarities: ThemePolarity[] = ['DARK', 'LIGHT', 'SYSTEM'];
  const surfaces: Array<{ id: SurfaceTheme; title: string; subtitle: string }> = [
    { id: 'OBSIDIAN_NEUTRAL', title: 'Obsidian Neutral', subtitle: 'Midnight Navy & frosted slate layers' },
    { id: 'SWISS_PAPER', title: 'Swiss Paper', subtitle: 'High-contrast tonal surfaces' },
  ];

  return (
    <div className="flex flex-col h-full">
      <TopBar title="Theme & Colors" onBack={onBack} />
      <div className="flex-1 overflow-y-auto aether-scroll px-5 pb-10 space-y-5">
        <div>
          <SectionHeader title="Polarity" />
          <SegmentedControl
            options={['Dark', 'Light', 'System']}
            selectedIndex={polarities.indexOf(prefs.themePolarity)}
            onSelect={(idx) => updatePrefs({ themePolarity: polarities[idx] ?? 'DARK' })}
          />
        </div>

        <HairlineDivider />

        <div className="space-y-2.5">
          <SectionHeader title="Accent Palette" />
          <div className="grid grid-cols-2 gap-2.5">
            {ACCENT_PALETTES.map((pal) => {
              const selected = !prefs.useWallpaperAccent && prefs.accentPalette === pal.id;
              const primary = isDarkTheme ? pal.darkPrimary : pal.lightPrimary;
              return (
                <button
                  key={pal.id}
                  type="button"
                  onClick={() => {
                    updatePrefs({ accentPalette: pal.id, useWallpaperAccent: false });
                    showToast(`Accent set to ${pal.displayName}`);
                  }}
                  className="aether-card p-3.5 text-left flex flex-col gap-3 cursor-pointer transition-colors"
                  style={{
                    backgroundColor: 'var(--aether-surface-container)',
                    borderColor: selected ? primary : 'var(--aether-border)',
                  }}
                >
                  <div className="flex items-center justify-between">
                    <div
                      className="w-7 h-7 rounded-lg border"
                      style={{
                        backgroundColor: primary,
                        borderColor: 'var(--aether-border)',
                      }}
                    />
                    {selected && (
                      <Check size={16} style={{ color: primary }} />
                    )}
                  </div>
                  <div>
                    <div className="text-sm font-medium" style={{ color: 'var(--aether-on-surface)' }}>
                      {pal.displayName}
                    </div>
                    <div className="font-aether-mono text-[11px]" style={{ color: 'var(--aether-on-surface-variant)' }}>
                      {primary}
                    </div>
                  </div>
                </button>
              );
            })}
          </div>
        </div>

        <HairlineDivider />

        <SettingsRow
          title="Match wallpaper colors"
          subtitle="Use contrast-safe accent hues extracted from your active wallpaper."
          leadingIcon={<Sparkles size={18} />}
          leadingTint="var(--aether-cyan)"
          trailingContent={
            <div className="flex items-center gap-2.5">
              {prefs.extractedAccentHex && (
                <span
                  className="w-5 h-5 rounded-full"
                  style={{ backgroundColor: prefs.extractedAccentHex }}
                />
              )}
              <AetherSwitch
                checked={prefs.useWallpaperAccent}
                onCheckedChange={(v) => updatePrefs({ useWallpaperAccent: v })}
              />
            </div>
          }
        />

        <HairlineDivider />

        <div className="space-y-2">
          <SectionHeader title="Surface Style" />
          {surfaces.map((s) => {
            const active = prefs.surfaceTheme === s.id;
            return (
              <button
                key={s.id}
                type="button"
                onClick={() => updatePrefs({ surfaceTheme: s.id })}
                className="w-full rounded-2xl p-3.5 flex items-center justify-between gap-3 cursor-pointer text-left"
                style={{
                  backgroundColor: 'var(--aether-surface-container)',
                  boxShadow: active ? '0 0 0 1.5px var(--aether-accent)' : undefined,
                }}
              >
                <div>
                  <div className="text-[15px] font-medium" style={{ color: 'var(--aether-on-surface)' }}>
                    {s.title}
                  </div>
                  <div className="text-xs mt-0.5" style={{ color: 'var(--aether-on-surface-variant)' }}>
                    {s.subtitle}
                  </div>
                </div>
                {active && <Check size={16} style={{ color: 'var(--aether-accent)' }} />}
              </button>
            );
          })}
        </div>
      </div>
    </div>
  );
};

export const VisualEffectsPane: React.FC<{ onBack: () => void }> = ({ onBack }) => {
  const { prefs, updatePrefs } = useLauncher();

  const toggles: Array<{
    key: keyof typeof prefs;
    title: string;
    subtitle: string;
  }> = [
    {
      key: 'ambientBackgroundEffectsEnabled',
      title: 'Ambient aurora drift',
      subtitle: 'Subtle layered radial glow behind Home and Drawer surfaces.',
    },
    {
      key: 'starParticlesEnabled',
      title: 'Floating star particles',
      subtitle: 'Sparse drifting micro-stars over dark aurora wallpapers.',
    },
    {
      key: 'twinkleEnabled',
      title: 'Star twinkle animation',
      subtitle: 'Gentle opacity pulse for ambient background stars.',
    },
    {
      key: 'glowEffectsEnabled',
      title: 'Aurora glow accents',
      subtitle: 'Soft luminous halos on clock colons, active rails, and pills.',
    },
    {
      key: 'clockAnimationsEnabled',
      title: 'Clock colon pulse',
      subtitle: 'Breathing rhythm between hours and minutes on Home.',
    },
    {
      key: 'listAnimationsEnabled',
      title: 'List & transition motion',
      subtitle: 'Subtle entrance fades when switching launcher screens.',
    },
  ];

  return (
    <div className="flex flex-col h-full">
      <TopBar title="Visual Effects" onBack={onBack} />
      <div className="flex-1 overflow-y-auto aether-scroll px-5 pb-10 space-y-1">
        <SectionHeader title="Independent Effects" trailingMono="6 CONTROLS" />
        {toggles.map((item, idx) => (
          <React.Fragment key={item.key}>
            <SettingsRow
              title={item.title}
              subtitle={item.subtitle}
              trailingContent={
                <AetherSwitch
                  checked={Boolean(prefs[item.key])}
                  onCheckedChange={(v) => updatePrefs({ [item.key]: v })}
                />
              }
            />
            {idx < toggles.length - 1 && <HairlineDivider />}
          </React.Fragment>
        ))}

        <div className="pt-4">
          <HairlineDivider />
          <SectionHeader title="Accessibility" />
          <SettingsRow
            title="Reduce animations"
            subtitle="Minimizes motion and transitions across the launcher."
            trailingContent={
              <AetherSwitch
                checked={prefs.reduceAnimations}
                onCheckedChange={(v) => updatePrefs({ reduceAnimations: v })}
              />
            }
          />
        </div>
      </div>
    </div>
  );
};

export const GestureSettingsPane: React.FC<{ onBack: () => void }> = ({ onBack }) => {
  const { prefs, updatePrefs, gestures, setGestureBinding, resetGestures, apps, showToast } =
    useLauncher();

  const [editingTrigger, setEditingTrigger] = useState<GestureTrigger | null>(null);
  const [pickingAppForTrigger, setPickingAppForTrigger] = useState<GestureTrigger | null>(null);

  const bindingMap = useMemo(() => {
    const m = new Map<GestureTrigger, { actionType: GestureActionType; actionTarget: string | null }>();
    gestures.forEach((g) => m.set(g.trigger, { actionType: g.actionType, actionTarget: g.actionTarget }));
    return m;
  }, [gestures]);

  const describeBinding = (trigger: GestureTrigger) => {
    const b = bindingMap.get(trigger);
    if (!b) return 'Disabled';
    if (b.actionType === 'LAUNCH_APP') {
      const target = apps.find((a) => a.key === b.actionTarget);
      return target ? `Launch ${getDisplayLabel(target)}` : 'Launch app (unassigned)';
    }
    return gestureActionLabel(b.actionType);
  };

  return (
    <div className="flex flex-col h-full">
      <TopBar
        title="Gestures"
        onBack={onBack}
        trailingAction={
          <button
            type="button"
            onClick={resetGestures}
            className="flex items-center gap-1 px-3 py-1.5 rounded-full text-xs font-medium cursor-pointer"
            style={{
              backgroundColor: 'var(--aether-surface-container)',
              color: 'var(--aether-on-surface)',
            }}
          >
            <RotateCcw size={13} /> Reset
          </button>
        }
      />
      <div className="flex-1 overflow-y-auto aether-scroll px-5 pb-10 space-y-2">
        <SectionHeader title="Home Gestures" trailingMono={`${ALL_GESTURE_TRIGGERS.length} TRIGGERS`} />
        {ALL_GESTURE_TRIGGERS.map((trigger, idx) => (
          <React.Fragment key={trigger}>
            <SettingsRow
              title={gestureTriggerLabel(trigger)}
              subtitle={describeBinding(trigger)}
              onClick={() => setEditingTrigger(trigger)}
            />
            {idx < ALL_GESTURE_TRIGGERS.length - 1 && <HairlineDivider />}
          </React.Fragment>
        ))}

        <div className="pt-4">
          <HairlineDivider />
          <SectionHeader title="Feedback" />
          <SettingsRow
            title="Haptic gesture feedback"
            subtitle="Requests subtle vibration on supported mobile browsers."
            trailingContent={
              <AetherSwitch
                checked={prefs.hapticGesturesEnabled}
                onCheckedChange={(v) => updatePrefs({ hapticGesturesEnabled: v })}
              />
            }
          />
        </div>
      </div>

      {/* Action Picker Sheet */}
      {editingTrigger && (
        <BottomSheetCard
          title={gestureTriggerLabel(editingTrigger)}
          subtitleMono="Select action"
          onClose={() => setEditingTrigger(null)}
        >
          <div className="space-y-1.5 pt-1">
            {ALL_GESTURE_ACTIONS.map((action) => {
              const current = bindingMap.get(editingTrigger)?.actionType === action;
              return (
                <button
                  key={action}
                  type="button"
                  onClick={() => {
                    if (action === 'LAUNCH_APP') {
                      const trig = editingTrigger;
                      setEditingTrigger(null);
                      setPickingAppForTrigger(trig);
                    } else {
                      setGestureBinding(editingTrigger, action, null);
                      setEditingTrigger(null);
                      showToast(`${gestureTriggerLabel(editingTrigger)} updated`);
                    }
                  }}
                  className="w-full rounded-2xl px-4 py-3 flex items-center justify-between text-left cursor-pointer"
                  style={{
                    backgroundColor: current
                      ? 'color-mix(in srgb, var(--aether-accent) 18%, transparent)'
                      : 'var(--aether-surface-container)',
                    color: 'var(--aether-on-surface)',
                  }}
                >
                  <span className="text-sm font-medium">{gestureActionLabel(action)}</span>
                  {current && <Check size={16} style={{ color: 'var(--aether-accent)' }} />}
                </button>
              );
            })}
          </div>
        </BottomSheetCard>
      )}

      {/* App Picker for LAUNCH_APP gesture */}
      {pickingAppForTrigger && (
        <BottomSheetCard
          title="Select App to Launch"
          subtitleMono={gestureTriggerLabel(pickingAppForTrigger)}
          onClose={() => setPickingAppForTrigger(null)}
        >
          <div className="space-y-1.5 pt-1">
            {apps.map((app) => (
              <button
                key={app.key}
                type="button"
                onClick={() => {
                  setGestureBinding(pickingAppForTrigger, 'LAUNCH_APP', app.key);
                  setPickingAppForTrigger(null);
                  showToast(`Bound gesture to ${getDisplayLabel(app)}`);
                }}
                className="w-full rounded-2xl px-4 py-2.5 flex items-center justify-between text-left cursor-pointer hover:bg-black/5 dark:hover:bg-white/5"
              >
                <div>
                  <div className="text-sm font-medium" style={{ color: 'var(--aether-on-surface)' }}>
                    {getDisplayLabel(app)}
                  </div>
                  <div className="text-[11px]" style={{ color: 'var(--aether-on-surface-variant)' }}>
                    {app.packageName}
                  </div>
                </div>
              </button>
            ))}
          </div>
        </BottomSheetCard>
      )}
    </div>
  );
};

export const BackupRestorePane: React.FC<{ onBack: () => void }> = ({ onBack }) => {
  const {
    exportBackupJson,
    restoreBackup,
    resetAllToDefaults,
    showToast,
    setScreen,
    updatePrefs,
  } = useLauncher();

  const fileInputRef = useRef<HTMLInputElement>(null);
  const [pendingBackup, setPendingBackup] = useState<AetherBackup | null>(null);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);
  const [confirmReset, setConfirmReset] = useState(false);

  const handleExport = () => {
    const json = exportBackupJson();
    const blob = new Blob([json], { type: 'application/json' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = `aether-launcher-backup-${new Date().toISOString().slice(0, 10)}.json`;
    a.click();
    URL.revokeObjectURL(url);
    showToast('Backup JSON exported');
  };

  const handleImportFile = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file) return;
    setErrorMsg(null);
    const text = await file.text();
    const res = decodeBackup(text);
    if (!res.ok) {
      setErrorMsg(res.reason);
      return;
    }
    setPendingBackup(res.backup);
  };

  return (
    <div className="flex flex-col h-full">
      <TopBar title="Backup & Restore" onBack={onBack} />
      <input
        ref={fileInputRef}
        type="file"
        accept=".json,application/json"
        onChange={handleImportFile}
        className="hidden"
      />

      <div className="flex-1 overflow-y-auto aether-scroll px-5 pb-10 space-y-4">
        <div
          className="rounded-3xl p-5 space-y-3"
          style={{ backgroundColor: 'var(--aether-surface-container)' }}
        >
          <div className="flex items-center gap-3">
            <div
              className="w-10 h-10 rounded-xl flex items-center justify-center"
              style={{
                backgroundColor: 'color-mix(in srgb, var(--aether-accent) 18%, transparent)',
                color: 'var(--aether-accent)',
              }}
            >
              <FileJson size={20} />
            </div>
            <div>
              <div className="text-[15px] font-semibold" style={{ color: 'var(--aether-on-surface)' }}>
                Local JSON Snapshot
              </div>
              <div className="text-xs" style={{ color: 'var(--aether-on-surface-variant)' }}>
                Schema v1 · Preferences, folders, app pins, labels & gestures
              </div>
            </div>
          </div>

          <div className="space-y-2.5 pt-1">
            <PrimaryButton text="Export backup (.json)" onClick={handleExport} />
            <SecondaryButton
              text="Import backup (.json)"
              onClick={() => fileInputRef.current?.click()}
            />
          </div>

          <div className="flex items-center gap-4 text-[11px] pt-1" style={{ color: 'var(--aether-on-surface-variant)' }}>
            <span className="flex items-center gap-1">
              <Download size={12} /> Offline export
            </span>
            <span className="flex items-center gap-1">
              <Upload size={12} /> Bounds-checked import (max 2 MB)
            </span>
          </div>
        </div>

        {errorMsg && (
          <div
            className="rounded-2xl p-4 text-xs leading-relaxed"
            style={{
              backgroundColor: 'rgba(225, 29, 72, 0.14)',
              color: 'var(--aether-error)',
            }}
          >
            {errorMsg}
          </div>
        )}

        <HairlineDivider />

        <div className="space-y-2">
          <SectionHeader title="Onboarding & Reset" />
          <SecondaryButton
            text="Replay Onboarding Flow"
            onClick={() => {
              updatePrefs({ onboardingCompleted: false });
              setScreen('onboarding');
            }}
          />
          <DestructiveButton
            text="Reset Launcher to Defaults"
            onClick={() => setConfirmReset(true)}
          />
        </div>
      </div>

      {pendingBackup && (
        <DialogModal
          title="Restore Backup?"
          body={`Snapshot from ${pendingBackup.exportedAtIso.slice(0, 10)} (v${pendingBackup.appVersion}).\n\nThis will apply ${pendingBackup.folders.length} folders, ${pendingBackup.appCustomizations.length} app customizations, ${pendingBackup.gestures.length} gestures, and all saved preferences.`}
          confirmText="Restore"
          onConfirm={() => {
            restoreBackup(pendingBackup);
            setPendingBackup(null);
          }}
          onDismiss={() => setPendingBackup(null)}
        />
      )}

      {confirmReset && (
        <DialogModal
          title="Reset All Settings?"
          body="This clears custom folders, labels, wallpapers, imported fonts, and preferences back to Aether defaults."
          confirmText="Reset"
          destructive
          onConfirm={() => {
            resetAllToDefaults();
            setConfirmReset(false);
          }}
          onDismiss={() => setConfirmReset(false)}
        />
      )}
    </div>
  );
};

export const AboutPane: React.FC<{
  onBack: () => void;
  onUnlockDiagnostics: () => void;
}> = ({ onBack, onUnlockDiagnostics }) => {
  const { apps, folders, managedFonts, wallpaperLibrary, showToast } = useLauncher();
  const [tapCount, setTapCount] = useState(0);
  const [licensesOpen, setLicensesOpen] = useState(false);

  const handleBrandTap = () => {
    const next = tapCount + 1;
    setTapCount(next);
    if (next >= 7) {
      setTapCount(0);
      showToast('Diagnostics unlocked');
      onUnlockDiagnostics();
    } else if (next >= 4) {
      showToast(`${7 - next} more taps for Diagnostics`);
    }
  };

  return (
    <div className="flex flex-col h-full">
      <TopBar title="About" onBack={onBack} />
      <div className="flex-1 overflow-y-auto aether-scroll px-5 pb-10 space-y-5">
        <button
          type="button"
          onClick={handleBrandTap}
          className="w-full rounded-3xl p-6 text-center space-y-2 cursor-pointer transition-transform active:scale-[0.99]"
          style={{ backgroundColor: 'var(--aether-surface-container)' }}
        >
          <div
            className="w-14 h-14 mx-auto rounded-2xl border flex items-center justify-center"
            style={{
              backgroundColor: 'var(--aether-surface-container-high)',
              borderColor: 'var(--aether-border)',
              color: 'var(--aether-on-surface)',
            }}
          >
            <Sparkles size={24} strokeWidth={1.6} />
          </div>
          <div className="font-aether-display text-2xl font-semibold" style={{ color: 'var(--aether-on-surface)' }}>
            Aether Launcher
          </div>
          <div className="font-aether-mono text-xs" style={{ color: 'var(--aether-cyan)' }}>
            v{APP_VERSION} · Build {APP_VERSION_CODE}
          </div>
          <p className="text-xs leading-relaxed max-w-xs mx-auto pt-1" style={{ color: 'var(--aether-on-surface-variant)' }}>
            Minimal, fast, calm-tech launcher designed for effortless one-handed clarity.
            Tap header 7 times to open runtime diagnostics.
          </p>
        </button>

        <div className="grid grid-cols-2 gap-2.5">
          {[
            { label: 'Indexed Apps', value: apps.length },
            { label: 'Folders', value: folders.length },
            { label: 'Managed Fonts', value: managedFonts.length },
            { label: 'Saved Wallpapers', value: wallpaperLibrary.length },
          ].map((stat) => (
            <div
              key={stat.label}
              className="rounded-2xl p-4"
              style={{ backgroundColor: 'var(--aether-surface-container)' }}
            >
              <div className="font-aether-display text-2xl font-semibold tabular-nums" style={{ color: 'var(--aether-on-surface)' }}>
                {stat.value}
              </div>
              <div className="text-xs mt-0.5" style={{ color: 'var(--aether-on-surface-variant)' }}>
                {stat.label}
              </div>
            </div>
          ))}
        </div>

        <HairlineDivider />

        <SettingsRow
          title="Open-source licenses"
          subtitle="MIT License · SIL OFL 1.1 bundled typography · Lucide Icons"
          leadingIcon={<ShieldCheck size={18} />}
          onClick={() => setLicensesOpen(true)}
        />
        <SettingsRow
          title="Local-first storage"
          subtitle="Preferences and customizations stay in browser localStorage."
          leadingIcon={<Check size={18} />}
          leadingTint="var(--aether-cyan)"
        />
      </div>

      {licensesOpen && (
        <DialogModal
          title="Open-Source Licenses"
          body={`Aether Launcher (Web Port)\nLicensed under the MIT License.\n\nBundled Fonts:\n• Red Hat Display / Mono — SIL OFL 1.1\n• Commissioner — SIL OFL 1.1\n• Plus Jakarta Sans, Space Grotesk, Outfit, Sora, Syne, JetBrains Mono — SIL OFL 1.1\n• Grenze Gotisch, Jersey 15, Metal Mania, Playwrite FR Trad — SIL OFL 1.1\n• Satoshi, Clash Display — ITF Free Font License\n\nIcons:\n• Lucide Icons — ISC License`}
          confirmText="Close"
          onConfirm={() => setLicensesOpen(false)}
          onDismiss={() => setLicensesOpen(false)}
        />
      )}
    </div>
  );
};

export const DebugDiagnosticsPane: React.FC<{ onBack: () => void }> = ({ onBack }) => {
  const {
    apps,
    folders,
    managedFonts,
    wallpaperLibrary,
    prefs,
    clearSearchHistory,
    showToast,
  } = useLauncher();

  const [tick, setTick] = useState(0);

  const storageBytes = useMemo(() => {
    void tick;
    try {
      const raw = localStorage.getItem('aether_launcher_state_v1') ?? '';
      return new TextEncoder().encode(raw).length;
    } catch {
      return 0;
    }
  }, [tick]);

  const rows = [
    { label: 'Version', value: `${APP_VERSION} (${APP_VERSION_CODE})` },
    { label: 'Indexed apps', value: String(apps.length) },
    { label: 'Pinned home apps', value: String(apps.filter((a) => a.isPinnedHome).length) },
    { label: 'Hidden apps', value: String(apps.filter((a) => a.isHidden).length) },
    { label: 'Folders', value: String(folders.length) },
    { label: 'Managed fonts', value: String(managedFonts.length) },
    { label: 'Saved wallpapers', value: String(wallpaperLibrary.length) },
    { label: 'Icon overrides', value: String(Object.keys(prefs.iconOverrides).length) },
    { label: 'Viewport', value: `${window.innerWidth} × ${window.innerHeight} @ ${window.devicePixelRatio.toFixed(1)}x` },
    { label: 'localStorage size', value: `${(storageBytes / 1024).toFixed(1)} KB` },
    { label: 'Online status', value: navigator.onLine ? 'Online' : 'Offline' },
  ];

  return (
    <div className="flex flex-col h-full">
      <TopBar
        title="Diagnostics"
        onBack={onBack}
        trailingMono="RUNTIME"
      />
      <div className="flex-1 overflow-y-auto aether-scroll px-5 pb-10 space-y-4">
        <div
          className="rounded-3xl p-4 divide-y"
          style={{
            backgroundColor: 'var(--aether-surface-container)',
            borderColor: 'var(--aether-divider)',
          }}
        >
          {rows.map((r) => (
            <div key={r.label} className="flex items-center justify-between py-2.5 px-1">
              <span className="text-xs" style={{ color: 'var(--aether-on-surface-variant)' }}>
                {r.label}
              </span>
              <span className="font-aether-mono text-xs" style={{ color: 'var(--aether-cyan)' }}>
                {r.value}
              </span>
            </div>
          ))}
        </div>

        <div className="space-y-2.5">
          <PrimaryButton
            text="Refresh metrics"
            onClick={() => {
              setTick((t) => t + 1);
              showToast('Diagnostics refreshed');
            }}
          />
          <SecondaryButton
            text="Clear search history cache"
            onClick={clearSearchHistory}
          />
          <button
            type="button"
            onClick={() => {
              setTick((t) => t + 1);
              showToast('Cache notice acknowledged');
            }}
            className="w-full h-11 rounded-full text-xs font-medium flex items-center justify-center gap-2 cursor-pointer"
            style={{
              backgroundColor: 'var(--aether-surface-container)',
              color: 'var(--aether-on-surface-variant)',
            }}
          >
            <RefreshCw size={13} /> Clear transient cache notice
            <Trash2 size={13} className="opacity-60" />
          </button>
        </div>
      </div>
    </div>
  );
};
