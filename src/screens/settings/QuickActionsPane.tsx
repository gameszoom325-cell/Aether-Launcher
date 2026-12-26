import React, { useMemo, useState } from 'react';
import {
  ArrowDown,
  ArrowUp,
  Folder,
  Plus,
  Settings,
  Sparkles,
  Trash2,
} from 'lucide-react';
import { useLauncher } from '../../state/launcherStore';
import {
  BUILTIN_SETTING_SHORTCUTS,
  getDisplayLabel,
  type QuickActionKind,
  type SettingsPage,
} from '../../models/types';
import { ICON_MAP } from '../../components/AppIcon';
import { computeFrequentlyUsedApps } from '../../domain/searchHighlight';
import {
  AetherChip,
  HairlineDivider,
  SectionHeader,
  SettingsRow,
  TopBar,
} from '../../components/UiPrimitives';

export const QuickActionsPane: React.FC<{ onBack: () => void }> = ({ onBack }) => {
  const {
    prefs,
    apps,
    folders,
    usageStats,
    addQuickAction,
    removeQuickAction,
    moveQuickAction,
    executeQuickAction,
    launchApp,
    openSettingsAt,
  } = useLauncher();

  const [addingKind, setAddingKind] = useState<'APP' | 'FOLDER' | 'SETTING' | null>(null);

  const frequentApps = useMemo(
    () => computeFrequentlyUsedApps(apps, usageStats, 6),
    [apps, usageStats],
  );

  const frequentSettings = useMemo(() => {
    return Object.entries(prefs.settingsUsageCounts)
      .filter(([, count]) => count > 0)
      .sort((a, b) => b[1] - a[1])
      .slice(0, 5)
      .map(([page, count]) => {
        const meta = BUILTIN_SETTING_SHORTCUTS.find((s) => s.settingsPage === page);
        return {
          page,
          title: meta?.title ?? page.replace(/_/g, ' '),
          count,
        };
      });
  }, [prefs.settingsUsageCounts]);

  const builtinPresets: Array<{
    label: string;
    kind: QuickActionKind;
    target?: string;
    iconName: string;
  }> = [
    { label: 'Search', kind: 'OPEN_SEARCH', iconName: 'Compass' },
    { label: 'Drawer', kind: 'OPEN_DRAWER', iconName: 'FolderOpen' },
    { label: 'Widgets', kind: 'OPEN_WIDGETS', iconName: 'Sparkles' },
    { label: 'Settings', kind: 'OPEN_SETTINGS', iconName: 'SlidersHorizontal' },
  ];

  return (
    <div className="flex flex-col h-full">
      <TopBar title="Quick Actions & Shortcuts" onBack={onBack} />
      <div className="flex-1 overflow-y-auto aether-scroll px-5 pb-10 space-y-5">
        {/* Configured Actions */}
        <div>
          <SectionHeader
            title="Configured Quick Actions"
            trailingMono={`${prefs.quickActions.length} / 8`}
          />
          <div className="space-y-2">
            {prefs.quickActions.map((act, idx) => {
              const Ic = ICON_MAP[act.iconName] ?? Sparkles;
              return (
                <div
                  key={act.id}
                  className="aether-card px-3.5 py-2.5 flex items-center gap-3"
                  style={{ backgroundColor: 'var(--aether-surface-container)' }}
                >
                  <button
                    type="button"
                    onClick={() => executeQuickAction(act)}
                    className="flex items-center gap-3 flex-1 min-w-0 text-left cursor-pointer"
                  >
                    <div
                      className="w-8 h-8 rounded-[10px] border flex items-center justify-center shrink-0"
                      style={{
                        backgroundColor: 'var(--aether-surface-container-high)',
                        borderColor: 'var(--aether-border)',
                        color: 'var(--aether-on-surface)',
                      }}
                    >
                      <Ic size={15} strokeWidth={1.7} />
                    </div>
                    <div className="min-w-0">
                      <div className="text-sm font-medium truncate" style={{ color: 'var(--aether-on-surface)' }}>
                        {act.label}
                      </div>
                      <div className="text-[11px] truncate" style={{ color: 'var(--aether-on-surface-variant)' }}>
                        {act.kind.replace(/_/g, ' ').toLowerCase()}
                      </div>
                    </div>
                  </button>
                  <div className="flex items-center gap-0.5 shrink-0">
                    <button
                      type="button"
                      disabled={idx === 0}
                      onClick={() => moveQuickAction(act.id, -1)}
                      aria-label={`Move ${act.label} up`}
                      className="p-1.5 rounded-lg hover:bg-white/10 disabled:opacity-30 cursor-pointer"
                      style={{ color: 'var(--aether-on-surface-variant)' }}
                    >
                      <ArrowUp size={14} />
                    </button>
                    <button
                      type="button"
                      disabled={idx === prefs.quickActions.length - 1}
                      onClick={() => moveQuickAction(act.id, 1)}
                      aria-label={`Move ${act.label} down`}
                      className="p-1.5 rounded-lg hover:bg-white/10 disabled:opacity-30 cursor-pointer"
                      style={{ color: 'var(--aether-on-surface-variant)' }}
                    >
                      <ArrowDown size={14} />
                    </button>
                    <button
                      type="button"
                      onClick={() => removeQuickAction(act.id)}
                      aria-label={`Remove ${act.label}`}
                      className="p-1.5 rounded-lg hover:bg-rose-500/20 cursor-pointer"
                      style={{ color: 'var(--aether-error)' }}
                    >
                      <Trash2 size={14} />
                    </button>
                  </div>
                </div>
              );
            })}
          </div>
        </div>

        {/* Add Shortcut Picker */}
        <div className="space-y-3">
          <SectionHeader title="Add Quick Action" />
          <div className="flex items-center gap-2 flex-wrap">
            <AetherChip
              label="App shortcut"
              selected={addingKind === 'APP'}
              onClick={() => setAddingKind((k) => (k === 'APP' ? null : 'APP'))}
            />
            <AetherChip
              label="Favorite folder"
              selected={addingKind === 'FOLDER'}
              onClick={() => setAddingKind((k) => (k === 'FOLDER' ? null : 'FOLDER'))}
            />
            <AetherChip
              label="Launcher setting"
              selected={addingKind === 'SETTING'}
              onClick={() => setAddingKind((k) => (k === 'SETTING' ? null : 'SETTING'))}
            />
            {builtinPresets.map((p) => (
              <AetherChip
                key={p.kind}
                label={`+ ${p.label}`}
                onClick={() => addQuickAction(p)}
              />
            ))}
          </div>

          {addingKind === 'APP' && (
            <div className="space-y-1 max-h-52 overflow-y-auto aether-scroll pt-1">
              {apps.filter((a) => !a.isHidden).map((app) => (
                <SettingsRow
                  key={app.key}
                  title={getDisplayLabel(app)}
                  subtitle={app.category}
                  trailingContent={<Plus size={15} style={{ color: 'var(--aether-cyan)' }} />}
                  onClick={() => {
                    addQuickAction({
                      label: getDisplayLabel(app),
                      kind: 'OPEN_APP',
                      target: app.key,
                      iconName: app.iconName,
                      accentHex: app.accentHex,
                    });
                    setAddingKind(null);
                  }}
                />
              ))}
            </div>
          )}

          {addingKind === 'FOLDER' && (
            <div className="space-y-1 pt-1">
              {folders.length === 0 ? (
                <p className="text-xs px-1" style={{ color: 'var(--aether-on-surface-variant)' }}>
                  No folders created yet. Create one from any app menu on Home.
                </p>
              ) : (
                folders.map((folder) => (
                  <SettingsRow
                    key={folder.id}
                    title={folder.title}
                    subtitle={`${folder.itemKeys.length} apps`}
                    leadingIcon={<Folder size={16} />}
                    leadingTint="var(--aether-violet)"
                    trailingContent={<Plus size={15} style={{ color: 'var(--aether-cyan)' }} />}
                    onClick={() => {
                      addQuickAction({
                        label: folder.title,
                        kind: 'OPEN_FOLDER',
                        target: String(folder.id),
                        iconName: 'Folder',
                      });
                      setAddingKind(null);
                    }}
                  />
                ))
              )}
            </div>
          )}

          {addingKind === 'SETTING' && (
            <div className="space-y-1 pt-1">
              {BUILTIN_SETTING_SHORTCUTS.filter((s) => s.settingsPage).map((s) => (
                <SettingsRow
                  key={s.id}
                  title={s.title}
                  subtitle={s.subtitle}
                  leadingIcon={<Settings size={16} />}
                  trailingContent={<Plus size={15} style={{ color: 'var(--aether-on-surface-variant)' }} />}
                  onClick={() => {
                    addQuickAction({
                      label: s.title,
                      kind: 'OPEN_SETTINGS_PAGE',
                      target: s.settingsPage,
                      iconName: 'SlidersHorizontal',
                    });
                    setAddingKind(null);
                  }}
                />
              ))}
            </div>
          )}
        </div>

        <HairlineDivider />

        {/* Frequently Used Apps */}
        <div>
          <SectionHeader title="Frequently Used Apps" trailingMono="LIVE USAGE" />
          {frequentApps.length === 0 ? (
            <p className="text-xs px-1" style={{ color: 'var(--aether-on-surface-variant)' }}>
              Launch apps from Home, Drawer, or Search to populate your most-used shortcuts here.
            </p>
          ) : (
            <div className="space-y-1">
              {frequentApps.map(({ app, launchCount }) => (
                <SettingsRow
                  key={app.key}
                  title={getDisplayLabel(app)}
                  subtitle={`Opened ${launchCount} time${launchCount === 1 ? '' : 's'}`}
                  onClick={() => launchApp(app)}
                />
              ))}
            </div>
          )}
        </div>

        <HairlineDivider />

        {/* Frequently Used Settings */}
        <div>
          <SectionHeader title="Frequently Used Settings" />
          {frequentSettings.length === 0 ? (
            <p className="text-xs px-1" style={{ color: 'var(--aether-on-surface-variant)' }}>
              Open settings panes to surface your go-to preferences here.
            </p>
          ) : (
            <div className="space-y-1">
              {frequentSettings.map((s) => (
                <SettingsRow
                  key={s.page}
                  title={s.title}
                  subtitle={`Visited ${s.count} time${s.count === 1 ? '' : 's'}`}
                  leadingIcon={<Settings size={16} />}
                  onClick={() => openSettingsAt(s.page as SettingsPage)}
                />
              ))}
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
