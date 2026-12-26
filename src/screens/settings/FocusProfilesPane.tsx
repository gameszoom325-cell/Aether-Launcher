import React from 'react';
import { ArrowLeft, Pause, Play, RotateCcw } from 'lucide-react';
import { useLauncher } from '../../state/launcherStore';
import { AetherSwitch } from '../../components/UiPrimitives';

const DURATIONS = [25, 45, 60, 90];

export const FocusProfilesPane: React.FC<{ onBack: () => void }> = ({ onBack }) => {
  const {
    prefs,
    updatePrefs,
    profiles,
    activeProfile,
    switchProfile,
    focusTimerActive,
    focusRemainingSeconds,
    startFocusTimer,
    toggleFocusTimer,
    resetFocusTimer,
  } = useLauncher();

  const mm = String(Math.floor(focusRemainingSeconds / 60)).padStart(2, '0');
  const ss = String(focusRemainingSeconds % 60).padStart(2, '0');

  return (
    <div
      className={`flex-1 flex flex-col overflow-hidden aether-step-fade ${
        prefs.focusMonochrome ? 'aether-monochrome' : ''
      }`}
      style={{ backgroundColor: 'var(--aether-bg)', color: 'var(--aether-on-surface)' }}
    >
      <div className="flex-1 overflow-y-auto aether-no-scrollbar px-6 pt-4 pb-10">
        {/* Header */}
        <header className="flex items-center justify-between mb-6">
          <button
            type="button"
            onClick={onBack}
            className="flex items-center gap-2 text-[14px] cursor-pointer hover:opacity-80"
          >
            <ArrowLeft size={17} strokeWidth={1.75} />
            <span className="font-medium">Focus &amp; Profiles</span>
          </button>
          <span
            className="text-[11px] font-aether-mono"
            style={{ color: 'var(--aether-accent)' }}
          >
            {activeProfile.name}
          </span>
        </header>

        {/* Live Profile Preview */}
        <section
          className="rounded-xl border p-5 mb-6 aether-profile-morph"
          style={{
            backgroundColor: 'var(--aether-surface)',
            borderColor: 'var(--aether-border)',
          }}
        >
          <div className="flex items-center justify-between mb-2">
            <span
              className="text-[11px] font-aether-mono uppercase tracking-[0.06em]"
              style={{ color: 'var(--aether-on-surface-disabled)' }}
            >
              Active Environment
            </span>
            <span
              className="w-2 h-2 rounded-full"
              style={{ backgroundColor: 'var(--aether-accent)' }}
            />
          </div>
          <div className="text-[22px] font-medium tracking-[-0.02em]">
            {activeProfile.name}
          </div>
          <p
            className="text-[12.5px] mt-1"
            style={{ color: 'var(--aether-on-surface-variant)' }}
          >
            {activeProfile.summary}
          </p>
        </section>

        {/* Toggles */}
        <section
          className="divide-y divide-[var(--aether-border)] border-y mb-6"
          style={{ borderColor: 'var(--aether-border)' }}
        >
          <div className="flex items-center justify-between py-4">
            <div>
              <div className="text-[14px]">Distraction-Free Home</div>
              <div
                className="text-[12px] mt-0.5"
                style={{ color: 'var(--aether-on-surface-variant)' }}
              >
                Show only active profile essentials on Home
              </div>
            </div>
            <AetherSwitch
              checked={prefs.focusDistractionFree}
              onCheckedChange={(v) => updatePrefs({ focusDistractionFree: v })}
              ariaLabel="Distraction-Free Home"
            />
          </div>

          <div
            className="flex items-center justify-between py-4"
            style={{ borderColor: 'var(--aether-border)' }}
          >
            <div>
              <div className="text-[14px]">Monochrome Screen</div>
              <div
                className="text-[12px] mt-0.5"
                style={{ color: 'var(--aether-on-surface-variant)' }}
              >
                Apply grayscale calm filter across launcher
              </div>
            </div>
            <AetherSwitch
              checked={prefs.focusMonochrome}
              onCheckedChange={(v) => updatePrefs({ focusMonochrome: v })}
              ariaLabel="Monochrome Screen"
            />
          </div>
        </section>

        {/* Focus Session Timer */}
        <section className="mb-7">
          <div className="flex items-center justify-between mb-3">
            <span
              className="text-[11px] font-aether-mono uppercase tracking-[0.06em]"
              style={{ color: 'var(--aether-on-surface-disabled)' }}
            >
              Session Timer
            </span>
            <span className="font-aether-mono text-[20px]" style={{ color: 'var(--aether-on-surface)' }}>
              {mm}:{ss}
            </span>
          </div>

          <div className="grid grid-cols-4 gap-2 mb-3">
            {DURATIONS.map((mins) => {
              const selected = prefs.focusDurationMinutes === mins;
              return (
                <button
                  key={mins}
                  type="button"
                  onClick={() => {
                    updatePrefs({ focusDurationMinutes: mins });
                    if (!focusTimerActive) startFocusTimer(mins);
                  }}
                  className="py-2 rounded-lg border text-[12px] font-aether-mono cursor-pointer transition-colors"
                  style={{
                    backgroundColor: selected
                      ? 'var(--aether-accent-subtle)'
                      : 'var(--aether-surface)',
                    borderColor: selected
                      ? 'var(--aether-accent)'
                      : 'var(--aether-border)',
                    color: selected ? 'var(--aether-accent)' : 'var(--aether-on-surface)',
                  }}
                >
                  {mins}m
                </button>
              );
            })}
          </div>

          <div className="flex items-center gap-2">
            <button
              type="button"
              onClick={() => (focusTimerActive ? toggleFocusTimer() : startFocusTimer(prefs.focusDurationMinutes))}
              className="flex-1 h-10 rounded-full flex items-center justify-center gap-2 text-[13px] font-medium cursor-pointer"
              style={{
                backgroundColor: 'var(--aether-accent)',
                color: 'var(--aether-on-primary)',
              }}
            >
              {focusTimerActive ? <Pause size={14} /> : <Play size={14} />}
              <span>{focusTimerActive ? 'Pause Session' : 'Start Focus'}</span>
            </button>
            <button
              type="button"
              onClick={resetFocusTimer}
              aria-label="Reset timer"
              className="w-10 h-10 rounded-full border flex items-center justify-center cursor-pointer"
              style={{
                borderColor: 'var(--aether-border)',
                color: 'var(--aether-on-surface-variant)',
              }}
            >
              <RotateCcw size={14} />
            </button>
          </div>
        </section>

        {/* Automatic Profile Rows */}
        <section>
          <div
            className="text-[11px] font-aether-mono uppercase tracking-[0.06em] mb-2"
            style={{ color: 'var(--aether-on-surface-disabled)' }}
          >
            Automatic Profiles
          </div>
          <ul
            className="divide-y divide-[var(--aether-border)] border-y"
            style={{ borderColor: 'var(--aether-border)' }}
          >
            {profiles.map((p) => {
              const active = p.id === activeProfile.id;
              return (
                <li key={p.id} style={{ borderColor: 'var(--aether-border)' }}>
                  <button
                    type="button"
                    onClick={() => switchProfile(p.id)}
                    className="w-full py-4 flex items-center justify-between text-left cursor-pointer hover:opacity-85"
                  >
                    <div className="min-w-0 pr-3">
                      <div className="flex items-center gap-2">
                        {active && (
                          <span
                            className="w-1.5 h-1.5 rounded-full shrink-0"
                            style={{ backgroundColor: 'var(--aether-accent)' }}
                          />
                        )}
                        <span className="text-[15px] font-medium">{p.name}</span>
                      </div>
                      <div
                        className="text-[12px] mt-0.5 truncate"
                        style={{ color: 'var(--aether-on-surface-variant)' }}
                      >
                        {p.summary}
                      </div>
                    </div>
                    <span
                      className="text-[11px] font-aether-mono shrink-0"
                      style={{
                        color: active
                          ? 'var(--aether-accent)'
                          : 'var(--aether-on-surface-disabled)',
                      }}
                    >
                      {active ? 'Active' : p.triggerLabel}
                    </span>
                  </button>
                </li>
              );
            })}
          </ul>
        </section>
      </div>
    </div>
  );
};
