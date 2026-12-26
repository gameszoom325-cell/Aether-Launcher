import React, { useMemo } from 'react';
import { ArrowLeft, Fingerprint, Lock, Unlock } from 'lucide-react';
import { useLauncher } from '../state/launcherStore';
import { AppIconGlyph } from '../components/AppIcon';
import { getDisplayLabel } from '../models/types';

export const VaultScreen: React.FC = () => {
  const { apps, prefs, updatePrefs, toggleHidden, launchApp, setScreen, showToast } = useLauncher();

  const hiddenApps = useMemo(
    () =>
      apps
        .filter((a) => a.isHidden)
        .sort((a, b) => getDisplayLabel(a).localeCompare(getDisplayLabel(b))),
    [apps],
  );

  const locked = prefs.vaultLocked;

  return (
    <div
      className="w-full h-full flex flex-col overflow-hidden aether-step-fade"
      style={{ backgroundColor: 'var(--aether-bg)', color: 'var(--aether-on-surface)' }}
    >
      <div className="w-full max-w-[430px] mx-auto h-full flex flex-col px-6 pt-4 pb-8">
        {/* Top Bar */}
        <header className="flex items-center justify-between mb-8 shrink-0">
          <button
            type="button"
            onClick={() => setScreen('drawer')}
            className="flex items-center gap-2 text-[14px] cursor-pointer hover:opacity-80"
            style={{ color: 'var(--aether-on-surface)' }}
          >
            <ArrowLeft size={17} strokeWidth={1.75} />
            <span className="font-medium">Hidden Vault</span>
          </button>

          <button
            type="button"
            onClick={() => {
              updatePrefs({ vaultLocked: !locked });
              showToast(!locked ? 'Vault locked' : 'Vault unlocked');
            }}
            className="flex items-center gap-1.5 text-[11px] font-aether-mono cursor-pointer hover:opacity-80"
            style={{ color: locked ? 'var(--aether-accent)' : 'var(--aether-on-surface-variant)' }}
          >
            {locked ? <Lock size={12} /> : <Unlock size={12} />}
            <span>{locked ? 'Unlock' : 'Lock'}</span>
          </button>
        </header>

        {locked ? (
          <div className="flex-1 flex flex-col items-center justify-center text-center pb-14">
            <button
              type="button"
              onClick={() => {
                updatePrefs({ vaultLocked: false });
                showToast('Biometric verified · Vault unlocked');
              }}
              aria-label="Unlock Hidden Vault"
              className="w-16 h-16 rounded-full border flex items-center justify-center mb-5 cursor-pointer transition-colors hover:border-[var(--aether-accent)]"
              style={{
                backgroundColor: 'var(--aether-surface)',
                borderColor: 'var(--aether-border-bright)',
                color: 'var(--aether-accent)',
              }}
            >
              <Fingerprint size={28} strokeWidth={1.5} />
            </button>
            <h2 className="text-[18px] font-medium tracking-[-0.015em]">
              Vault is locked
            </h2>
            <p
              className="text-[13px] mt-1.5 max-w-[240px]"
              style={{ color: 'var(--aether-on-surface-variant)' }}
            >
              Tap the sensor above to reveal hidden applications.
            </p>
          </div>
        ) : (
          <div className="flex-1 overflow-y-auto aether-no-scrollbar">
            <p
              className="text-[12px] mb-4"
              style={{ color: 'var(--aether-on-surface-variant)' }}
            >
              {hiddenApps.length}{' '}
              {hiddenApps.length === 1 ? 'application' : 'applications'} hidden from Home, Drawer, and Search.
            </p>

            {hiddenApps.length === 0 ? (
              <div
                className="border-y py-14 text-center text-[13px]"
                style={{
                  borderColor: 'var(--aether-border)',
                  color: 'var(--aether-on-surface-variant)',
                }}
              >
                No hidden apps yet. Long-press any app or tap its menu button to move it here.
              </div>
            ) : (
              <ul
                className="divide-y divide-[var(--aether-border)] border-y"
                style={{ borderColor: 'var(--aether-border)' }}
              >
                {hiddenApps.map((app) => (
                  <li
                    key={app.key}
                    className="flex items-center justify-between min-h-[56px]"
                    style={{ borderColor: 'var(--aether-border)' }}
                  >
                    <button
                      type="button"
                      onClick={() => launchApp(app)}
                      className="flex-1 flex items-center gap-3.5 text-left py-2 aether-app-row cursor-pointer min-w-0"
                    >
                      <AppIconGlyph
                        app={app}
                        sizePx={19}
                        iconPackPackage={prefs.iconPackPackage}
                        overrideDrawable={prefs.iconOverrides[app.key]}
                        color="var(--aether-on-surface-variant)"
                      />
                      <div className="min-w-0">
                        <div
                          className="text-[15px] truncate"
                          style={{ color: 'var(--aether-on-surface)' }}
                        >
                          {getDisplayLabel(app)}
                        </div>
                        <div
                          className="text-[11px] font-aether-mono truncate"
                          style={{ color: 'var(--aether-on-surface-disabled)' }}
                        >
                          {app.packageName}
                        </div>
                      </div>
                    </button>

                    <button
                      type="button"
                      onClick={() => {
                        toggleHidden(app.key);
                        showToast(`${getDisplayLabel(app)} restored`);
                      }}
                      className="text-[11px] font-aether-mono cursor-pointer pl-3 shrink-0 hover:opacity-80"
                      style={{ color: 'var(--aether-accent)' }}
                    >
                      Unhide
                    </button>
                  </li>
                ))}
              </ul>
            )}
          </div>
        )}
      </div>
    </div>
  );
};
