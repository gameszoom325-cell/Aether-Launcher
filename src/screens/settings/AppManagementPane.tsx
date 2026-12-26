import React, { useMemo, useState } from 'react';
import { Eye, EyeOff, Pencil, Pin, PinOff } from 'lucide-react';
import { useLauncher } from '../../state/launcherStore';
import { AppIconTile } from '../../components/AppIcon';
import {
  DialogModal,
  HairlineDivider,
  PrimaryButton,
  SearchPill,
  SecondaryButton,
  SegmentedControl,
  TopBar,
} from '../../components/UiPrimitives';
import { type AppEntry, getDisplayLabel } from '../../models/types';

export const AppManagementPane: React.FC<{ onBack: () => void }> = ({ onBack }) => {
  const {
    apps,
    prefs,
    isDarkTheme,
    togglePinHome,
    toggleHidden,
    setAppCustomLabel,
  } = useLauncher();

  const [tab, setTab] = useState(0); // 0 = All, 1 = Hidden, 2 = Favorites
  const [query, setQuery] = useState('');
  const [renameTarget, setRenameTarget] = useState<AppEntry | null>(null);
  const [renameText, setRenameText] = useState('');

  const filtered = useMemo(() => {
    const q = query.trim().toLowerCase();
    return apps
      .filter((a) => {
        if (tab === 1 && !a.isHidden) return false;
        if (tab === 2 && !a.isPinnedHome) return false;
        if (q) {
          return (
            getDisplayLabel(a).toLowerCase().includes(q) ||
            a.packageName.toLowerCase().includes(q)
          );
        }
        return true;
      })
      .sort((a, b) => getDisplayLabel(a).localeCompare(getDisplayLabel(b)));
  }, [apps, tab, query]);

  const hiddenCount = apps.filter((a) => a.isHidden).length;
  const favCount = apps.filter((a) => a.isPinnedHome).length;

  return (
    <div className="flex flex-col h-full">
      <TopBar
        title="App Management"
        onBack={onBack}
        trailingMono={`${apps.length} apps`}
      />
      <div className="px-5 space-y-3 pb-3 shrink-0">
        <SearchPill
          placeholder="Filter apps…"
          query={query}
          onQueryChange={setQuery}
          onClear={() => setQuery('')}
        />
        <SegmentedControl
          options={[`All (${apps.length})`, `Hidden (${hiddenCount})`, `Home (${favCount})`]}
          selectedIndex={tab}
          onSelect={setTab}
        />
      </div>

      <div className="flex-1 overflow-y-auto aether-scroll px-5 pb-8">
        {filtered.map((app) => (
          <React.Fragment key={app.key}>
            <div className="flex items-center gap-3.5 py-2.5 px-1">
              <AppIconTile
                app={app}
                sizePx={38}
                maskShape={prefs.iconMaskShape}
                packMode={prefs.iconPackMode}
                iconPackPackage={prefs.iconPackPackage}
                overrideDrawable={prefs.iconOverrides[app.key]}
                isDarkBackdrop={isDarkTheme}
              />
              <div className="flex-1 min-w-0">
                <div
                  className="text-[15px] font-medium truncate"
                  style={{ color: 'var(--aether-on-surface)' }}
                >
                  {getDisplayLabel(app)}
                </div>
                <div
                  className="font-aether-mono text-[11px] truncate"
                  style={{ color: 'var(--aether-on-surface-variant)' }}
                >
                  {app.customLabel ? `Renamed · ${app.label}` : app.packageName}
                </div>
              </div>
              <div className="flex items-center gap-1 shrink-0">
                <button
                  type="button"
                  onClick={() => {
                    setRenameTarget(app);
                    setRenameText(getDisplayLabel(app));
                  }}
                  aria-label={`Rename ${getDisplayLabel(app)}`}
                  className="p-2 rounded-full hover:bg-black/10 dark:hover:bg-white/10 cursor-pointer"
                  style={{ color: 'var(--aether-lavender)' }}
                >
                  <Pencil size={15} />
                </button>
                <button
                  type="button"
                  onClick={() => togglePinHome(app.key)}
                  aria-label={app.isPinnedHome ? 'Unpin from home' : 'Pin to home'}
                  className="p-2 rounded-full hover:bg-black/10 dark:hover:bg-white/10 cursor-pointer"
                  style={{
                    color: app.isPinnedHome
                      ? 'var(--aether-cyan)'
                      : 'var(--aether-on-surface-variant)',
                  }}
                >
                  {app.isPinnedHome ? <Pin size={15} /> : <PinOff size={15} />}
                </button>
                <button
                  type="button"
                  onClick={() => toggleHidden(app.key)}
                  aria-label={app.isHidden ? 'Unhide app' : 'Hide app'}
                  className="p-2 rounded-full hover:bg-black/10 dark:hover:bg-white/10 cursor-pointer"
                  style={{
                    color: app.isHidden
                      ? 'var(--aether-error)'
                      : 'var(--aether-on-surface-variant)',
                  }}
                >
                  {app.isHidden ? <Eye size={15} /> : <EyeOff size={15} />}
                </button>
              </div>
            </div>
            <HairlineDivider />
          </React.Fragment>
        ))}
      </div>

      {renameTarget && (
        <DialogModal title="Custom app label" onDismiss={() => setRenameTarget(null)}>
          <div
            className="rounded-xl border overflow-hidden"
            style={{
              backgroundColor: 'var(--aether-surface-container-high)',
              borderColor: 'var(--aether-border)',
            }}
          >
            <input
              type="text"
              value={renameText}
              onChange={(e) => setRenameText(e.target.value.slice(0, 28))}
              autoFocus
              className="w-full bg-transparent px-4 py-3 outline-none text-[14px]"
              style={{ color: 'var(--aether-on-surface)' }}
            />
          </div>
          <div className="flex items-center gap-2.5 mt-5">
            <SecondaryButton
              text="Restore"
              onClick={() => {
                setAppCustomLabel(renameTarget.key, null);
                setRenameTarget(null);
              }}
              className="flex-1"
            />
            <PrimaryButton
              text="Save"
              onClick={() => {
                setAppCustomLabel(renameTarget.key, renameText);
                setRenameTarget(null);
              }}
              className="flex-1"
            />
          </div>
        </DialogModal>
      )}
    </div>
  );
};
