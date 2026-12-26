import React, { useMemo, useState } from 'react';
import { Folder, Plus, X } from 'lucide-react';
import { type FolderInfo, getDisplayLabel } from '../models/types';
import { useLauncher } from '../state/launcherStore';
import { AppIconGlyph } from '../components/AppIcon';

type SortTab = 'AZ' | 'USED' | 'CUSTOM';

export const FolderBottomSheet: React.FC<{
  folder: FolderInfo;
  onClose: () => void;
}> = ({ folder, onClose }) => {
  const {
    apps,
    prefs,
    usageStats,
    launchApp,
    renameFolder,
    addAppToFolder,
    removeAppFromFolder,
  } = useLauncher();

  const [sortTab, setSortTab] = useState<SortTab>('CUSTOM');
  const [titleDraft, setTitleDraft] = useState(folder.title);
  const [addingOpen, setAddingOpen] = useState(false);

  const folderApps = useMemo(() => {
    const raw = folder.itemKeys
      .map((k) => apps.find((a) => a.key === k && !a.isHidden))
      .filter((a): a is NonNullable<typeof a> => Boolean(a));
    if (sortTab === 'AZ') {
      return [...raw].sort((a, b) => getDisplayLabel(a).localeCompare(getDisplayLabel(b)));
    }
    if (sortTab === 'USED') {
      return [...raw].sort(
        (a, b) => (usageStats[b.key]?.launchCount ?? 0) - (usageStats[a.key]?.launchCount ?? 0),
      );
    }
    return raw;
  }, [folder.itemKeys, apps, sortTab, usageStats]);

  const availableToAdd = useMemo(
    () =>
      apps
        .filter((a) => !a.isHidden && !folder.itemKeys.includes(a.key))
        .sort((a, b) => getDisplayLabel(a).localeCompare(getDisplayLabel(b))),
    [apps, folder.itemKeys],
  );

  const commitTitle = () => {
    const trimmed = titleDraft.trim();
    if (trimmed && trimmed !== folder.title) {
      renameFolder(folder.id, trimmed);
    }
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-end justify-center"
      style={{ backgroundColor: 'rgba(8, 9, 11, 0.72)' }}
      onClick={onClose}
    >
      <div
        className="w-full max-w-[430px] rounded-t-2xl border-t px-6 pt-3 pb-7 aether-sheet-slide max-h-[82vh] flex flex-col"
        style={{
          backgroundColor: 'var(--aether-surface)',
          borderColor: 'var(--aether-border)',
        }}
        onClick={(e) => e.stopPropagation()}
      >
        {/* Drag Handle */}
        <div
          className="w-10 h-1 rounded-full mx-auto mb-5 shrink-0"
          style={{ backgroundColor: 'var(--aether-border-bright)' }}
        />

        {/* Header: Editable Title + Done */}
        <div className="flex items-center justify-between gap-3 mb-4 shrink-0">
          <div className="flex items-center gap-3 flex-1 min-w-0">
            <Folder
              size={20}
              strokeWidth={1.65}
              style={{ color: 'var(--aether-accent)' }}
              className="shrink-0"
            />
            <input
              type="text"
              value={titleDraft}
              onChange={(e) => setTitleDraft(e.target.value)}
              onBlur={commitTitle}
              onKeyDown={(e) => {
                if (e.key === 'Enter') {
                  commitTitle();
                  (e.target as HTMLInputElement).blur();
                }
              }}
              aria-label="Folder name"
              className="flex-1 bg-transparent outline-none text-[20px] font-medium tracking-[-0.015em] min-w-0"
              style={{ color: 'var(--aether-on-surface)' }}
            />
          </div>

          <button
            type="button"
            onClick={() => {
              commitTitle();
              onClose();
            }}
            className="text-[12px] font-aether-mono cursor-pointer hover:opacity-80 shrink-0"
            style={{ color: 'var(--aether-accent)' }}
          >
            Done
          </button>
        </div>

        {/* Underline Sort Tabs */}
        <div
          className="flex items-center gap-6 border-b mb-4 shrink-0"
          style={{ borderColor: 'var(--aether-border)' }}
        >
          {(
            [
              ['AZ', 'A–Z'],
              ['USED', 'Most Used'],
              ['CUSTOM', 'Custom'],
            ] as Array<[SortTab, string]>
          ).map(([id, label]) => {
            const active = sortTab === id;
            return (
              <button
                key={id}
                type="button"
                onClick={() => setSortTab(id)}
                className="pb-2.5 text-[12px] font-medium transition-colors cursor-pointer -mb-px"
                style={{
                  color: active ? 'var(--aether-on-surface)' : 'var(--aether-on-surface-variant)',
                  borderBottom: active ? '1.5px solid var(--aether-accent)' : '1.5px solid transparent',
                }}
              >
                {label}
              </button>
            );
          })}
        </div>

        {/* App Rows */}
        <div className="overflow-y-auto aether-no-scrollbar flex-1">
          {!addingOpen ? (
            <ul
              className="divide-y divide-[var(--aether-border)] border-y"
              style={{ borderColor: 'var(--aether-border)' }}
            >
              {folderApps.map((app) => (
                <li
                  key={app.key}
                  className="flex items-center justify-between min-h-[52px]"
                  style={{ borderColor: 'var(--aether-border)' }}
                >
                  <button
                    type="button"
                    onClick={() => {
                      onClose();
                      launchApp(app);
                    }}
                    className="flex-1 flex items-center gap-3.5 text-left py-2 aether-app-row cursor-pointer"
                  >
                    <AppIconGlyph
                      app={app}
                      sizePx={19}
                      iconPackPackage={prefs.iconPackPackage}
                      overrideDrawable={prefs.iconOverrides[app.key]}
                      color="var(--aether-on-surface-variant)"
                    />
                    <span className="text-[15px]" style={{ color: 'var(--aether-on-surface)' }}>
                      {getDisplayLabel(app)}
                    </span>
                  </button>
                  <button
                    type="button"
                    aria-label={`Remove ${getDisplayLabel(app)}`}
                    onClick={() => removeAppFromFolder(folder.id, app.key)}
                    className="w-8 h-8 flex items-center justify-center opacity-45 hover:opacity-100 cursor-pointer"
                    style={{ color: 'var(--aether-on-surface-variant)' }}
                  >
                    <X size={14} />
                  </button>
                </li>
              ))}

              <li>
                <button
                  type="button"
                  onClick={() => setAddingOpen(true)}
                  className="w-full flex items-center gap-3.5 min-h-[50px] text-[14px] cursor-pointer hover:opacity-85"
                  style={{ color: 'var(--aether-accent)' }}
                >
                  <Plus size={16} strokeWidth={1.75} />
                  <span>Add App to Folder</span>
                </button>
              </li>
            </ul>
          ) : (
            <div>
              <div className="flex items-center justify-between mb-2">
                <span
                  className="text-[11px] font-aether-mono uppercase tracking-[0.06em]"
                  style={{ color: 'var(--aether-on-surface-variant)' }}
                >
                  Tap to add
                </span>
                <button
                  type="button"
                  onClick={() => setAddingOpen(false)}
                  className="text-[12px] font-aether-mono cursor-pointer"
                  style={{ color: 'var(--aether-accent)' }}
                >
                  Back
                </button>
              </div>
              <ul
                className="divide-y border-y"
                style={{ borderColor: 'var(--aether-border)' }}
              >
                {availableToAdd.map((app) => (
                  <li key={app.key} style={{ borderColor: 'var(--aether-border)' }}>
                    <button
                      type="button"
                      onClick={() => {
                        addAppToFolder(folder.id, app.key);
                        setAddingOpen(false);
                      }}
                      className="w-full flex items-center justify-between min-h-[48px] cursor-pointer hover:opacity-80"
                    >
                      <span className="flex items-center gap-3">
                        <AppIconGlyph
                          app={app}
                          sizePx={18}
                          iconPackPackage={prefs.iconPackPackage}
                          overrideDrawable={prefs.iconOverrides[app.key]}
                          color="var(--aether-on-surface-variant)"
                        />
                        <span className="text-[14px]" style={{ color: 'var(--aether-on-surface)' }}>
                          {getDisplayLabel(app)}
                        </span>
                      </span>
                      <Plus size={14} style={{ color: 'var(--aether-on-surface-variant)' }} />
                    </button>
                  </li>
                ))}
              </ul>
            </div>
          )}
        </div>
      </div>
    </div>
  );
};
