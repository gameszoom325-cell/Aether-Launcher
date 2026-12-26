import React, { useState } from 'react';
import {
  EyeOff,
  FolderPlus,
  Info,
  Palette,
  Pencil,
  Pin,
  PinOff,
  X,
} from 'lucide-react';
import { useLauncher } from '../state/launcherStore';
import { AppIconGlyph } from './AppIcon';
import { getDisplayLabel } from '../models/types';

function shortcutsForApp(key: string): string[] {
  if (key === 'camera') return ['Selfie', 'Video', 'Portrait'];
  if (key === 'messages') return ['New message', 'Unread', 'Search'];
  if (key === 'phone') return ['Dial pad', 'Voicemail', 'Contacts'];
  if (key === 'chrome') return ['New tab', 'Incognito'];
  if (key === 'gmail') return ['Compose', 'Inbox'];
  return ['Open app', 'Clear dot'];
}

export const AppContextSheet: React.FC = () => {
  const {
    appContextTarget,
    closeAppContext,
    prefs,
    folders,
    togglePinHome,
    toggleHidden,
    setAppCustomLabel,
    addAppToFolder,
    launchApp,
    openSettingsAt,
    showToast,
  } = useLauncher();

  const [renaming, setRenaming] = useState(false);
  const [nameDraft, setNameDraft] = useState('');
  const [pickingFolder, setPickingFolder] = useState(false);

  if (!appContextTarget) return null;

  const app = appContextTarget;
  const label = getDisplayLabel(app);
  const shortcuts = shortcutsForApp(app.key);

  const closeAll = () => {
    setRenaming(false);
    setPickingFolder(false);
    closeAppContext();
  };

  return (
    <div
      className="fixed inset-0 z-50 flex items-end justify-center"
      style={{ backgroundColor: 'rgba(8, 9, 11, 0.72)' }}
      onClick={closeAll}
    >
      <div
        className="w-full max-w-[430px] rounded-t-2xl border-t px-6 pt-3 pb-7 aether-sheet-slide"
        style={{
          backgroundColor: 'var(--aether-surface)',
          borderColor: 'var(--aether-border)',
        }}
        onClick={(e) => e.stopPropagation()}
      >
        <div
          className="w-10 h-1 rounded-full mx-auto mb-5"
          style={{ backgroundColor: 'var(--aether-border-bright)' }}
        />

        {/* App Identity Header */}
        <div className="flex items-center justify-between gap-3 mb-4">
          <div className="flex items-center gap-3.5 min-w-0">
            <AppIconGlyph
              app={app}
              sizePx={22}
              iconPackPackage={prefs.iconPackPackage}
              overrideDrawable={prefs.iconOverrides[app.key]}
              color="var(--aether-on-surface)"
            />
            <div className="min-w-0">
              <h2
                className="text-[17px] font-medium truncate"
                style={{ color: 'var(--aether-on-surface)' }}
              >
                {label}
              </h2>
              <p
                className="text-[11px] font-aether-mono truncate"
                style={{ color: 'var(--aether-on-surface-disabled)' }}
              >
                {app.packageName}
              </p>
            </div>
          </div>

          <button
            type="button"
            onClick={closeAll}
            aria-label="Close menu"
            className="w-8 h-8 flex items-center justify-center rounded-md cursor-pointer hover:opacity-80"
            style={{ color: 'var(--aether-on-surface-variant)' }}
          >
            <X size={16} />
          </button>
        </div>

        {/* Dynamic App Shortcuts */}
        <div className="flex items-center gap-2 overflow-x-auto aether-no-scrollbar mb-4">
          {shortcuts.map((sc) => (
            <button
              key={sc}
              type="button"
              onClick={() => {
                launchApp(app);
                showToast(`${label} · ${sc}`);
                closeAll();
              }}
              className="px-3 py-1.5 rounded-md border text-[11px] font-aether-mono whitespace-nowrap cursor-pointer hover:opacity-85"
              style={{
                backgroundColor: 'var(--aether-surface-container-high)',
                borderColor: 'var(--aether-border)',
                color: 'var(--aether-on-surface)',
              }}
            >
              {sc}
            </button>
          ))}
        </div>

        {renaming ? (
          <div className="py-2 flex items-center gap-2 border-y" style={{ borderColor: 'var(--aether-border)' }}>
            <input
              type="text"
              autoFocus
              value={nameDraft}
              onChange={(e) => setNameDraft(e.target.value)}
              placeholder={app.label}
              className="flex-1 bg-transparent outline-none text-[15px] py-2"
              style={{ color: 'var(--aether-on-surface)' }}
            />
            <button
              type="button"
              onClick={() => {
                setAppCustomLabel(app.key, nameDraft || null);
                showToast('App label updated');
                closeAll();
              }}
              className="text-[12px] font-aether-mono cursor-pointer px-2"
              style={{ color: 'var(--aether-accent)' }}
            >
              Save
            </button>
          </div>
        ) : pickingFolder ? (
          <ul className="divide-y border-y" style={{ borderColor: 'var(--aether-border)' }}>
            {folders.map((f) => (
              <li key={f.id} style={{ borderColor: 'var(--aether-border)' }}>
                <button
                  type="button"
                  onClick={() => {
                    addAppToFolder(f.id, app.key);
                    showToast(`Added ${label} to ${f.title}`);
                    closeAll();
                  }}
                  className="w-full text-left py-3 text-[14px] cursor-pointer hover:opacity-80"
                  style={{ color: 'var(--aether-on-surface)' }}
                >
                  {f.title} ({f.itemKeys.length})
                </button>
              </li>
            ))}
            {folders.length === 0 && (
              <li className="py-4 text-[13px]" style={{ color: 'var(--aether-on-surface-variant)' }}>
                No folders yet.
              </li>
            )}
          </ul>
        ) : (
          <ul
            className="divide-y divide-[var(--aether-border)] border-y"
            style={{ borderColor: 'var(--aether-border)' }}
          >
            <li>
              <button
                type="button"
                onClick={() => {
                  togglePinHome(app.key);
                  showToast(app.isPinnedHome ? `Unpinned ${label}` : `Pinned ${label} to Home`);
                  closeAll();
                }}
                className="w-full flex items-center gap-3.5 min-h-[48px] text-[14px] cursor-pointer hover:opacity-80"
                style={{ color: 'var(--aether-on-surface)' }}
              >
                {app.isPinnedHome ? <PinOff size={16} /> : <Pin size={16} />}
                <span>{app.isPinnedHome ? 'Unpin from Home' : 'Pin to Home'}</span>
              </button>
            </li>
            <li style={{ borderColor: 'var(--aether-border)' }}>
              <button
                type="button"
                onClick={() => setPickingFolder(true)}
                className="w-full flex items-center gap-3.5 min-h-[48px] text-[14px] cursor-pointer hover:opacity-80"
                style={{ color: 'var(--aether-on-surface)' }}
              >
                <FolderPlus size={16} />
                <span>Add to Folder</span>
              </button>
            </li>
            <li style={{ borderColor: 'var(--aether-border)' }}>
              <button
                type="button"
                onClick={() => {
                  setNameDraft(label);
                  setRenaming(true);
                }}
                className="w-full flex items-center gap-3.5 min-h-[48px] text-[14px] cursor-pointer hover:opacity-80"
                style={{ color: 'var(--aether-on-surface)' }}
              >
                <Pencil size={16} />
                <span>Rename</span>
              </button>
            </li>
            <li style={{ borderColor: 'var(--aether-border)' }}>
              <button
                type="button"
                onClick={() => {
                  closeAll();
                  openSettingsAt('ICONS');
                }}
                className="w-full flex items-center gap-3.5 min-h-[48px] text-[14px] cursor-pointer hover:opacity-80"
                style={{ color: 'var(--aether-on-surface)' }}
              >
                <Palette size={16} />
                <span>Change Icon</span>
              </button>
            </li>
            <li style={{ borderColor: 'var(--aether-border)' }}>
              <button
                type="button"
                onClick={() => {
                  toggleHidden(app.key);
                  showToast(app.isHidden ? `Unhid ${label}` : `${label} moved to Hidden Vault`);
                  closeAll();
                }}
                className="w-full flex items-center gap-3.5 min-h-[48px] text-[14px] cursor-pointer hover:opacity-80"
                style={{ color: 'var(--aether-on-surface)' }}
              >
                <EyeOff size={16} />
                <span>{app.isHidden ? 'Remove from Hidden Vault' : 'Move to Hidden Vault'}</span>
              </button>
            </li>
            <li style={{ borderColor: 'var(--aether-border)' }}>
              <button
                type="button"
                onClick={() => {
                  showToast(`${label} · ${app.category} · ${app.packageName}`);
                  closeAll();
                }}
                className="w-full flex items-center gap-3.5 min-h-[48px] text-[14px] cursor-pointer hover:opacity-80"
                style={{ color: 'var(--aether-on-surface-variant)' }}
              >
                <Info size={16} />
                <span>App Info</span>
              </button>
            </li>
          </ul>
        )}
      </div>
    </div>
  );
};
