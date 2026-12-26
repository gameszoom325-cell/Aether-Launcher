import React, { useMemo, useRef, useState } from 'react';
import { ArrowLeft, Check, ChevronDown, ChevronUp, RotateCcw, Upload } from 'lucide-react';
import { useLauncher } from '../../state/launcherStore';
import {
  type AppFontWeight,
  BUNDLED_FONTS,
  type ClockFontFamily,
  FONT_WEIGHTS,
} from '../../models/types';
import { SliderRow } from '../../components/UiPrimitives';

const CLOCK_FONTS: Array<{ id: ClockFontFamily; label: string }> = [
  { id: 'SANS', label: 'Sans' },
  { id: 'GEO', label: 'Geo' },
  { id: 'MONO', label: 'Mono' },
  { id: 'LIGHT', label: 'Light' },
];

export const FontPickerPane: React.FC<{ onBack: () => void }> = ({ onBack }) => {
  const {
    prefs,
    updatePrefs,
    managedFonts,
    importCustomFontFile,
    applyManagedFont,
    restoreDefaultFont,
    showToast,
  } = useLauncher();

  const [showAll, setShowAll] = useState(false);
  const fileRef = useRef<HTMLInputElement>(null);

  const quickFonts = useMemo(() => BUNDLED_FONTS.slice(0, 4), []);
  const displayFonts = showAll ? BUNDLED_FONTS : quickFonts;

  const weightValue =
    FONT_WEIGHTS.find((w) => w.id === prefs.fontWeight)?.value ?? 400;

  const handleWeightSlider = (val: number) => {
    let next: AppFontWeight = 'REGULAR';
    if (val >= 650) next = 'BOLD';
    else if (val >= 550) next = 'SEMIBOLD';
    else if (val >= 450) next = 'MEDIUM';
    updatePrefs({ fontWeight: next });
  };

  const handleImport = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file) return;
    try {
      await importCustomFontFile(file);
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Invalid font file.');
    }
  };

  return (
    <div
      className="flex-1 flex flex-col overflow-hidden aether-step-fade"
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
            <span className="font-medium">Typography</span>
          </button>

          <button
            type="button"
            onClick={restoreDefaultFont}
            className="flex items-center gap-1 text-[11px] font-aether-mono cursor-pointer hover:opacity-80"
            style={{ color: 'var(--aether-on-surface-variant)' }}
          >
            <RotateCcw size={11} />
            <span>Restore</span>
          </button>
        </header>

        {/* Live Preview Box (Reference Exact) */}
        <section
          className="rounded-xl border p-5 mb-6"
          style={{
            backgroundColor: 'var(--aether-surface)',
            borderColor: 'var(--aether-border)',
          }}
        >
          <div className="flex items-baseline justify-between mb-3">
            <span
              className="font-aether-clock text-[42px] leading-none tracking-[-0.03em] tabular-nums"
              style={{ color: 'var(--aether-on-surface)' }}
            >
              09:41
            </span>
            <span
              className="text-[11px] font-aether-mono"
              style={{ color: 'var(--aether-on-surface-disabled)' }}
            >
              {weightValue} · {Math.round(prefs.fontScale * 100)}%
            </span>
          </div>

          <div
            className="space-y-1.5 border-t pt-3 font-aether-display"
            style={{
              borderColor: 'var(--aether-border)',
              fontWeight: weightValue,
              letterSpacing: `${prefs.fontLetterSpacingEm}em`,
              lineHeight: prefs.fontLineHeight,
              fontSize: `${15 * prefs.fontScale}px`,
            }}
          >
            <div className="flex items-center justify-between">
              <span>Messages</span>
              <span
                className="text-[10px] font-aether-mono font-normal"
                style={{ color: 'var(--aether-on-surface-disabled)' }}
              >
                Home
              </span>
            </div>
            <div className="flex items-center justify-between">
              <span>Music</span>
              <span
                className="text-[10px] font-aether-mono font-normal"
                style={{ color: 'var(--aether-on-surface-disabled)' }}
              >
                Home
              </span>
            </div>
            <div
              className="flex items-center justify-between"
              style={{ color: 'var(--aether-on-surface-variant)' }}
            >
              <span>A · Authenticator</span>
              <span
                className="text-[10px] font-aether-mono font-normal"
                style={{ color: 'var(--aether-on-surface-disabled)' }}
              >
                Drawer
              </span>
            </div>
          </div>
        </section>

        {/* Typeface Grid + Import */}
        <section className="mb-6">
          <div className="flex items-center justify-between mb-3">
            <span
              className="text-[11px] font-aether-mono uppercase tracking-[0.06em]"
              style={{ color: 'var(--aether-on-surface-disabled)' }}
            >
              Typeface
            </span>
            <button
              type="button"
              onClick={() => fileRef.current?.click()}
              className="flex items-center gap-1.5 text-[11px] font-aether-mono cursor-pointer hover:opacity-80"
              style={{ color: 'var(--aether-accent)' }}
            >
              <Upload size={11} />
              <span>Import TTF / OTF</span>
            </button>
            <input
              ref={fileRef}
              type="file"
              accept=".ttf,.otf,.woff2"
              className="hidden"
              onChange={handleImport}
            />
          </div>

          <div className="grid grid-cols-2 gap-2">
            {displayFonts.map((f) => {
              const active = prefs.fontFamily === f.id;
              return (
                <button
                  key={f.id}
                  type="button"
                  onClick={() => updatePrefs({ fontFamily: f.id, activeManagedFontId: null })}
                  className="rounded-lg border px-3.5 py-3 text-left cursor-pointer transition-colors flex items-center justify-between gap-2"
                  style={{
                    backgroundColor: active
                      ? 'var(--aether-accent-subtle)'
                      : 'var(--aether-surface)',
                    borderColor: active
                      ? 'var(--aether-accent)'
                      : 'var(--aether-border)',
                  }}
                >
                  <div className="min-w-0">
                    <div
                      className="text-[14px] truncate"
                      style={{ fontFamily: f.cssFamily }}
                    >
                      {f.displayName}
                    </div>
                    <div
                      className="text-[10px] font-aether-mono mt-0.5 truncate"
                      style={{ color: 'var(--aether-on-surface-disabled)' }}
                    >
                      {f.category}
                    </div>
                  </div>
                  {active && (
                    <Check size={13} style={{ color: 'var(--aether-accent)' }} className="shrink-0" />
                  )}
                </button>
              );
            })}
          </div>

          <button
            type="button"
            onClick={() => setShowAll((v) => !v)}
            className="mt-2.5 flex items-center gap-1 text-[11px] font-aether-mono cursor-pointer hover:opacity-80"
            style={{ color: 'var(--aether-on-surface-variant)' }}
          >
            {showAll ? <ChevronUp size={12} /> : <ChevronDown size={12} />}
            <span>
              {showAll ? 'Show fewer' : `Browse all ${BUNDLED_FONTS.length} bundled fonts`}
            </span>
          </button>

          {managedFonts.length > 0 && (
            <div className="mt-4 pt-3 border-t" style={{ borderColor: 'var(--aether-border)' }}>
              <div
                className="text-[10px] font-aether-mono uppercase tracking-[0.06em] mb-2"
                style={{ color: 'var(--aether-on-surface-disabled)' }}
              >
                Imported Fonts
              </div>
              <div className="flex flex-wrap gap-2">
                {managedFonts.map((mf) => {
                  const active = prefs.fontFamily === 'CUSTOM' && prefs.activeManagedFontId === mf.id;
                  return (
                    <button
                      key={mf.id}
                      type="button"
                      onClick={() => applyManagedFont(mf)}
                      className="px-3 py-1.5 rounded-md border text-[12px] cursor-pointer"
                      style={{
                        borderColor: active ? 'var(--aether-accent)' : 'var(--aether-border)',
                        backgroundColor: active
                          ? 'var(--aether-accent-subtle)'
                          : 'var(--aether-surface)',
                      }}
                    >
                      {mf.displayName}
                    </button>
                  );
                })}
              </div>
            </div>
          )}
        </section>

        {/* Variable Axes Sliders (2px Reference Sliders) */}
        <section
          className="border-t pt-4 mb-6"
          style={{ borderColor: 'var(--aether-border)' }}
        >
          <SliderRow
            label="Weight Axis (wght)"
            valueText={String(weightValue)}
            value={weightValue}
            min={400}
            max={700}
            step={100}
            onChange={handleWeightSlider}
          />
          <SliderRow
            label="Dynamic Scale"
            valueText={`${Math.round(prefs.fontScale * 100)}%`}
            value={prefs.fontScale}
            min={0.85}
            max={1.2}
            step={0.05}
            onChange={(v) => updatePrefs({ fontScale: Number(v.toFixed(2)) })}
          />
          <SliderRow
            label="Letter Spacing"
            valueText={`${prefs.fontLetterSpacingEm.toFixed(2)}em`}
            value={prefs.fontLetterSpacingEm}
            min={-0.04}
            max={0.08}
            step={0.01}
            onChange={(v) => updatePrefs({ fontLetterSpacingEm: Number(v.toFixed(2)) })}
          />
          <SliderRow
            label="Line Height"
            valueText={prefs.fontLineHeight.toFixed(2)}
            value={prefs.fontLineHeight}
            min={1.15}
            max={1.75}
            step={0.05}
            onChange={(v) => updatePrefs({ fontLineHeight: Number(v.toFixed(2)) })}
          />
        </section>

        {/* Clock Typeface 4-Button Selector */}
        <section
          className="border-t pt-5"
          style={{ borderColor: 'var(--aether-border)' }}
        >
          <div
            className="text-[11px] font-aether-mono uppercase tracking-[0.06em] mb-3"
            style={{ color: 'var(--aether-on-surface-disabled)' }}
          >
            Clock Typeface
          </div>
          <div className="grid grid-cols-4 gap-2">
            {CLOCK_FONTS.map((cf) => {
              const active = prefs.clockFontFamily === cf.id;
              return (
                <button
                  key={cf.id}
                  type="button"
                  onClick={() => updatePrefs({ clockFontFamily: cf.id })}
                  className="py-2.5 rounded-lg border text-[12px] font-medium cursor-pointer transition-colors"
                  style={{
                    backgroundColor: active
                      ? 'var(--aether-accent-subtle)'
                      : 'var(--aether-surface)',
                    borderColor: active
                      ? 'var(--aether-accent)'
                      : 'var(--aether-border)',
                    color: active ? 'var(--aether-accent)' : 'var(--aether-on-surface)',
                  }}
                >
                  {cf.label}
                </button>
              );
            })}
          </div>
        </section>
      </div>
    </div>
  );
};
