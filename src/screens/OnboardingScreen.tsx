import React, { useMemo, useState } from 'react';
import { Check } from 'lucide-react';
import { useLauncher } from '../state/launcherStore';
import { getDisplayLabel } from '../models/types';
import { type HomeDisplayMode } from '../domain/aetherFeatures';

const TOTAL_STEPS = 5;

export const OnboardingScreen: React.FC = () => {
  const { apps, prefs, updatePrefs, togglePinHome, setScreen } = useLauncher();
  const [step, setStep] = useState(0);

  const selectableApps = useMemo(
    () =>
      apps
        .filter((a) => !a.isHidden)
        .sort((a, b) => getDisplayLabel(a).localeCompare(getDisplayLabel(b)))
        .slice(0, 10),
    [apps],
  );

  const finish = () => {
    updatePrefs({ onboardingCompleted: true });
    setScreen('home');
  };

  const next = () => {
    if (step < TOTAL_STEPS - 1) setStep((s) => s + 1);
    else finish();
  };

  return (
    <div
      className="w-full h-full flex flex-col overflow-hidden"
      style={{ backgroundColor: 'var(--aether-bg)', color: 'var(--aether-on-surface)' }}
    >
      <div className="w-full max-w-[430px] mx-auto h-full flex flex-col justify-between px-6 pt-5 pb-8">
        {/* Progress Pill Strip + Skip */}
        <header className="flex items-center justify-between shrink-0">
          <div className="flex items-center gap-1.5" aria-label={`Step ${step + 1} of ${TOTAL_STEPS}`}>
            {Array.from({ length: TOTAL_STEPS }).map((_, i) => (
              <span
                key={i}
                className="h-1 rounded-full transition-all duration-200"
                style={{
                  width: i === step ? 20 : 6,
                  backgroundColor:
                    i === step
                      ? 'var(--aether-accent)'
                      : 'var(--aether-border-bright)',
                }}
              />
            ))}
          </div>

          <button
            type="button"
            onClick={finish}
            className="text-[12px] font-aether-mono cursor-pointer hover:opacity-80"
            style={{ color: 'var(--aether-on-surface-variant)' }}
          >
            Skip
          </button>
        </header>

        {/* Step Content */}
        <main key={step} className="my-auto py-8 aether-step-fade">
          {step === 0 && (
            <div>
              <div
                className="text-[11px] font-aether-mono mb-3"
                style={{ color: 'var(--aether-accent)' }}
              >
                01 / Welcome
              </div>
              <h1 className="text-[36px] font-medium leading-[1.08] tracking-[-0.03em]">
                Your phone, quieter.
              </h1>
              <p
                className="text-[14px] leading-relaxed mt-4"
                style={{ color: 'var(--aether-on-surface-variant)' }}
              >
                Aether replaces noisy icon grids with one-handed focus, instant search, and honest OLED contrast.
              </p>
            </div>
          )}

          {step === 1 && (
            <div>
              <div
                className="text-[11px] font-aether-mono mb-3"
                style={{ color: 'var(--aether-accent)' }}
              >
                02 / System Home
              </div>
              <h1 className="text-[30px] font-medium leading-[1.12] tracking-[-0.025em]">
                Set as default home
              </h1>
              <p
                className="text-[13.5px] leading-relaxed mt-3 mb-6"
                style={{ color: 'var(--aether-on-surface-variant)' }}
              >
                When running on Android, Aether can handle Home gestures natively with zero background telemetry.
              </p>
              <div
                className="border-y py-4 flex items-center justify-between"
                style={{ borderColor: 'var(--aether-border)' }}
              >
                <span className="text-[14px]">Default Launcher Status</span>
                <span
                  className="text-[11px] font-aether-mono"
                  style={{ color: 'var(--aether-success)' }}
                >
                  Ready
                </span>
              </div>
            </div>
          )}

          {step === 2 && (
            <div>
              <div
                className="text-[11px] font-aether-mono mb-3"
                style={{ color: 'var(--aether-accent)' }}
              >
                03 / Home Style
              </div>
              <h1 className="text-[30px] font-medium leading-[1.12] tracking-[-0.025em] mb-5">
                Pick your rhythm
              </h1>
              <div
                className="divide-y divide-[var(--aether-border)] border-y"
                style={{ borderColor: 'var(--aether-border)' }}
              >
                {(
                  [
                    ['HYBRID', 'Hybrid', 'Minimal icon glyph paired with calm type'],
                    ['ICON', 'Icon Grid', 'Clean borderless monochrome icon layout'],
                    ['TYPOGRAPHY', 'Typography', 'Pure text list with zero icon noise'],
                  ] as Array<[HomeDisplayMode, string, string]>
                ).map(([mode, title, desc]) => {
                  const active = prefs.homeDisplayMode === mode;
                  return (
                    <button
                      key={mode}
                      type="button"
                      onClick={() => updatePrefs({ homeDisplayMode: mode })}
                      className="w-full py-4 flex items-center justify-between text-left cursor-pointer"
                      style={{ borderColor: 'var(--aether-border)' }}
                    >
                      <div>
                        <div className="text-[15px] font-medium">{title}</div>
                        <div
                          className="text-[12px] mt-0.5"
                          style={{ color: 'var(--aether-on-surface-variant)' }}
                        >
                          {desc}
                        </div>
                      </div>
                      {active && <Check size={16} style={{ color: 'var(--aether-accent)' }} />}
                    </button>
                  );
                })}
              </div>
            </div>
          )}

          {step === 3 && (
            <div>
              <div
                className="text-[11px] font-aether-mono mb-3"
                style={{ color: 'var(--aether-accent)' }}
              >
                04 / Craft
              </div>
              <h1 className="text-[30px] font-medium leading-[1.12] tracking-[-0.025em] mb-5">
                Surface &amp; reach
              </h1>
              <div
                className="divide-y divide-[var(--aether-border)] border-y"
                style={{ borderColor: 'var(--aether-border)' }}
              >
                <button
                  type="button"
                  onClick={() => updatePrefs({ themePolarity: 'DARK' })}
                  className="w-full py-4 flex items-center justify-between cursor-pointer"
                >
                  <span className="text-[15px]">OLED True Black (#08090B)</span>
                  {prefs.themePolarity === 'DARK' && (
                    <Check size={16} style={{ color: 'var(--aether-accent)' }} />
                  )}
                </button>
                <button
                  type="button"
                  onClick={() => updatePrefs({ themePolarity: 'LIGHT' })}
                  className="w-full py-4 flex items-center justify-between cursor-pointer"
                  style={{ borderColor: 'var(--aether-border)' }}
                >
                  <span className="text-[15px]">Daylight Light (#F5F7FA)</span>
                  {prefs.themePolarity === 'LIGHT' && (
                    <Check size={16} style={{ color: 'var(--aether-accent)' }} />
                  )}
                </button>
                <button
                  type="button"
                  onClick={() => updatePrefs({ drawerRightHanded: !prefs.drawerRightHanded })}
                  className="w-full py-4 flex items-center justify-between cursor-pointer"
                  style={{ borderColor: 'var(--aether-border)' }}
                >
                  <span className="text-[15px]">Drawer Alphabet Rail</span>
                  <span
                    className="text-[12px] font-aether-mono"
                    style={{ color: 'var(--aether-accent)' }}
                  >
                    {prefs.drawerRightHanded ? 'Right-hand' : 'Left-hand'}
                  </span>
                </button>
              </div>
            </div>
          )}

          {step === 4 && (
            <div>
              <div
                className="text-[11px] font-aether-mono mb-3"
                style={{ color: 'var(--aether-accent)' }}
              >
                05 / Favorites
              </div>
              <h1 className="text-[30px] font-medium leading-[1.12] tracking-[-0.025em] mb-4">
                Choose essentials
              </h1>
              <div className="flex flex-wrap gap-2">
                {selectableApps.map((app) => (
                  <button
                    key={app.key}
                    type="button"
                    onClick={() => togglePinHome(app.key)}
                    className="px-3.5 py-2 rounded-lg border text-[13px] cursor-pointer transition-colors"
                    style={{
                      borderColor: app.isPinnedHome
                        ? 'var(--aether-accent)'
                        : 'var(--aether-border)',
                      backgroundColor: app.isPinnedHome
                        ? 'var(--aether-accent-subtle)'
                        : 'var(--aether-surface)',
                      color: 'var(--aether-on-surface)',
                    }}
                  >
                    {getDisplayLabel(app)}
                  </button>
                ))}
              </div>
            </div>
          )}
        </main>

        {/* Bottom Primary Pill CTA */}
        <footer className="flex items-center gap-3 shrink-0">
          {step > 0 && (
            <button
              type="button"
              onClick={() => setStep((s) => s - 1)}
              className="h-12 px-5 rounded-full border text-[14px] cursor-pointer"
              style={{
                borderColor: 'var(--aether-border)',
                color: 'var(--aether-on-surface-variant)',
              }}
            >
              Back
            </button>
          )}
          <button
            type="button"
            onClick={next}
            className="flex-1 h-12 rounded-full text-[14px] font-medium cursor-pointer transition-opacity hover:opacity-90"
            style={{
              backgroundColor: 'var(--aether-accent)',
              color: 'var(--aether-on-primary)',
            }}
          >
            {step === TOTAL_STEPS - 1 ? 'Enter Aether' : 'Continue'}
          </button>
        </footer>
      </div>
    </div>
  );
};
