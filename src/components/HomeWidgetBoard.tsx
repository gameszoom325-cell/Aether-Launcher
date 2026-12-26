import React, { useEffect, useMemo, useState } from 'react';
import {
  ArrowDown,
  ArrowUp,
  Maximize2,
  Minimize2,
  Pause,
  Play,
  RotateCcw,
  Settings2,
  Sparkles,
  Trash2,
} from 'lucide-react';
import { useLauncher } from '../state/launcherStore';
import {
  type HomeClockStyle,
  type HomeWidgetInstance,
  type HomeWidgetSize,
  type QuickActionItem,
} from '../models/types';
import { ICON_MAP } from './AppIcon';
import { ClockDisplay } from './ClockDisplay';
import { LiveWeatherCard } from './WeatherWidget';
import {
  AetherSwitch,
  BottomSheetCard,
  SectionHeader,
  SegmentedControl,
} from './UiPrimitives';

const WEEKDAYS = ['S', 'M', 'T', 'W', 'T', 'F', 'S'];

const WIDGET_LABELS: Record<HomeWidgetInstance['type'], string> = {
  CLOCK: 'Clock & Date',
  WEATHER: 'Weather',
  DEVICE_PULSE: 'Device Pulse',
  QUICK_ACTIONS: 'Quick Actions',
  FOCUS_TIMER: 'Focus Timer',
  CALENDAR: 'Calendar',
};

export const HomeWidgetBoard: React.FC<{
  now: Date;
  editMode: boolean;
  chipSurface: string;
  primaryInk: string;
  secondaryInk: string;
  isDarkBackdrop: boolean;
  onOpenFolder?: (folderId: number) => void;
}> = ({
  now,
  editMode,
  chipSurface,
  primaryInk,
  secondaryInk,
  isDarkBackdrop,
  onOpenFolder,
}) => {
  const {
    prefs,
    apps,
    folders,
    batteryPercent,
    batteryCharging,
    removeHomeWidget,
    updateHomeWidget,
    moveHomeWidget,
    setScreen,
    executeQuickAction,
  } = useLauncher();

  const [configuring, setConfiguring] = useState<HomeWidgetInstance | null>(null);

  const sortedWidgets = useMemo(
    () => [...prefs.homeWidgets].sort((a, b) => a.order - b.order),
    [prefs.homeWidgets],
  );

  if (sortedWidgets.length === 0) return null;

  const cycleSize = (w: HomeWidgetInstance) => {
    const order: HomeWidgetSize[] = ['COMPACT', 'REGULAR', 'EXPANDED'];
    const next = order[(order.indexOf(w.size) + 1) % order.length];
    updateHomeWidget(w.id, { size: next });
  };

  const handleAction = (item: QuickActionItem) => {
    if (item.kind === 'OPEN_FOLDER' && item.target && onOpenFolder) {
      const fId = Number(item.target);
      if (!Number.isNaN(fId)) {
        onOpenFolder(fId);
        return;
      }
    }
    executeQuickAction(item);
  };

  return (
    <div className="grid grid-cols-2 gap-3 my-2 shrink-0">
      {sortedWidgets.map((w, idx) => (
        <div
          key={w.id}
          className={`relative ${w.span === 'FULL' ? 'col-span-2' : 'col-span-1'}`}
        >
          {w.type === 'CLOCK' && (
            <div
              className="aether-card px-4 py-3.5"
              style={{ backgroundColor: chipSurface }}
            >
              <ClockDisplay
                now={now}
                styleOption={w.config.clockStyle ?? 'MINIMAL'}
                clockScale={
                  w.size === 'EXPANDED' ? 0.92 : w.size === 'COMPACT' ? 0.56 : 0.72
                }
                dateFormat={w.config.showDate === false ? 'HIDDEN' : prefs.homeDateFormat}
                use24Hour={w.config.use24Hour ?? prefs.homeClockUse24Hour}
                primaryColor={primaryInk}
                secondaryColor={secondaryInk}
                accentColor={secondaryInk}
                animationsEnabled={prefs.clockAnimationsEnabled && !prefs.reduceAnimations}
                textShadowEnabled={false}
                isDarkBackdrop={isDarkBackdrop}
              />
            </div>
          )}

          {w.type === 'WEATHER' && (
            <LiveWeatherCard
              size={w.size}
              unit={w.config.tempUnit ?? prefs.weatherTempUnit}
              onToggleUnit={() =>
                updateHomeWidget(w.id, {
                  config: {
                    tempUnit: (w.config.tempUnit ?? prefs.weatherTempUnit) === 'C' ? 'F' : 'C',
                  },
                })
              }
              surfaceBg={chipSurface}
              primaryInk={primaryInk}
              secondaryInk={secondaryInk}
              compactMode={w.size === 'COMPACT'}
            />
          )}

          {w.type === 'DEVICE_PULSE' && (
            <button
              type="button"
              onClick={() => {
                if (!editMode) setScreen('widgets');
              }}
              className="w-full aether-card px-4 py-3.5 flex items-center justify-between gap-3 cursor-pointer text-left transition-colors hover:bg-black/[0.02] dark:hover:bg-white/[0.03]"
              style={{ backgroundColor: chipSurface }}
            >
              <div className={`flex items-center ${w.span === 'HALF' ? 'gap-4' : 'gap-6'} flex-wrap`}>
                <div>
                  <div className="text-[10px] font-medium uppercase tracking-[0.08em]" style={{ color: secondaryInk }}>
                    Battery
                  </div>
                  <div className="font-aether-mono text-sm font-medium mt-0.5" style={{ color: primaryInk }}>
                    {batteryPercent !== null ? `${batteryPercent}%${batteryCharging ? '+' : ''}` : 'N/A'}
                  </div>
                </div>
                <div>
                  <div className="text-[10px] font-medium uppercase tracking-[0.08em]" style={{ color: secondaryInk }}>
                    Apps
                  </div>
                  <div className="font-aether-mono text-sm font-medium mt-0.5" style={{ color: primaryInk }}>
                    {apps.length}
                  </div>
                </div>
                {w.size !== 'COMPACT' && (
                  <div>
                    <div className="text-[10px] font-medium uppercase tracking-[0.08em]" style={{ color: secondaryInk }}>
                      Folders
                    </div>
                    <div className="font-aether-mono text-sm font-medium mt-0.5" style={{ color: primaryInk }}>
                      {folders.length}
                    </div>
                  </div>
                )}
              </div>
              {w.size === 'EXPANDED' && (
                <span className="font-aether-mono text-[11px]" style={{ color: secondaryInk }}>
                  {navigator.onLine ? 'Online' : 'Offline'}
                </span>
              )}
            </button>
          )}

          {w.type === 'QUICK_ACTIONS' && (
            <div
              className="aether-card p-1.5 flex flex-wrap items-center justify-between gap-1"
              style={{ backgroundColor: chipSurface }}
            >
              {prefs.quickActions.map((act) => {
                const Ic = ICON_MAP[act.iconName] ?? Sparkles;
                return (
                  <button
                    key={act.id}
                    type="button"
                    onClick={() => {
                      if (!editMode) handleAction(act);
                    }}
                    className="flex items-center justify-center gap-1.5 px-2.5 py-2 rounded-lg text-xs font-medium whitespace-nowrap flex-1 min-w-[70px] hover:bg-black/5 dark:hover:bg-white/[0.06] transition-colors cursor-pointer"
                    style={{ color: primaryInk }}
                  >
                    <Ic size={14} strokeWidth={1.7} color={secondaryInk} className="shrink-0" />
                    {w.size !== 'COMPACT' && <span>{act.label}</span>}
                  </button>
                );
              })}
            </div>
          )}

          {w.type === 'FOCUS_TIMER' && (
            <InlineFocusTimerWidget
              presetMinutes={w.config.timerPresetMinutes ?? 25}
              compact={w.size === 'COMPACT'}
              chipSurface={chipSurface}
              primaryInk={primaryInk}
              secondaryInk={secondaryInk}
            />
          )}

          {w.type === 'CALENDAR' && (
            <InlineCalendarWidget
              today={now}
              compact={w.size === 'COMPACT'}
              chipSurface={chipSurface}
              primaryInk={primaryInk}
              secondaryInk={secondaryInk}
            />
          )}

          {editMode && (
            <div
              className="mt-1.5 flex items-center justify-between gap-1 px-2.5 py-1.5 rounded-lg border text-[11px]"
              style={{
                backgroundColor: 'var(--aether-surface-container-high)',
                borderColor: 'var(--aether-border)',
                color: 'var(--aether-on-surface)',
              }}
            >
              <span className="font-aether-mono text-[10px] truncate" style={{ color: 'var(--aether-on-surface-variant)' }}>
                {WIDGET_LABELS[w.type]} · {w.size.slice(0, 1)}
              </span>
              <div className="flex items-center gap-0.5 shrink-0">
                <button
                  type="button"
                  disabled={idx === 0}
                  onClick={() => moveHomeWidget(w.id, -1)}
                  aria-label={`Move ${WIDGET_LABELS[w.type]} up`}
                  className="p-1 rounded hover:bg-black/10 dark:hover:bg-white/10 disabled:opacity-30 cursor-pointer"
                >
                  <ArrowUp size={12} />
                </button>
                <button
                  type="button"
                  disabled={idx === sortedWidgets.length - 1}
                  onClick={() => moveHomeWidget(w.id, 1)}
                  aria-label={`Move ${WIDGET_LABELS[w.type]} down`}
                  className="p-1 rounded hover:bg-black/10 dark:hover:bg-white/10 disabled:opacity-30 cursor-pointer"
                >
                  <ArrowDown size={12} />
                </button>
                <button
                  type="button"
                  onClick={() => cycleSize(w)}
                  aria-label={`Resize ${WIDGET_LABELS[w.type]}`}
                  className="p-1 rounded hover:bg-black/10 dark:hover:bg-white/10 cursor-pointer"
                >
                  {w.size === 'EXPANDED' ? <Minimize2 size={12} /> : <Maximize2 size={12} />}
                </button>
                <button
                  type="button"
                  onClick={() => setConfiguring(w)}
                  aria-label={`Configure ${WIDGET_LABELS[w.type]}`}
                  className="p-1 rounded hover:bg-black/10 dark:hover:bg-white/10 cursor-pointer"
                >
                  <Settings2 size={12} />
                </button>
                <button
                  type="button"
                  onClick={() => removeHomeWidget(w.id)}
                  aria-label={`Remove ${WIDGET_LABELS[w.type]}`}
                  className="p-1 rounded hover:bg-black/10 dark:hover:bg-white/10 cursor-pointer"
                  style={{ color: 'var(--aether-error)' }}
                >
                  <Trash2 size={12} />
                </button>
              </div>
            </div>
          )}
        </div>
      ))}

      {configuring && (
        <BottomSheetCard
          title={`Configure ${WIDGET_LABELS[configuring.type]}`}
          subtitleMono={`${configuring.size} · ${configuring.span}`}
          onClose={() => setConfiguring(null)}
        >
          <div className="space-y-4 pt-1">
            <div>
              <SectionHeader title="Size" />
              <SegmentedControl
                options={['Compact', 'Regular', 'Expanded']}
                selectedIndex={['COMPACT', 'REGULAR', 'EXPANDED'].indexOf(configuring.size)}
                onSelect={(i) => {
                  const next = (['COMPACT', 'REGULAR', 'EXPANDED'] as HomeWidgetSize[])[i];
                  updateHomeWidget(configuring.id, { size: next });
                  setConfiguring((c) => (c ? { ...c, size: next } : c));
                }}
              />
            </div>

            <div>
              <SectionHeader title="Width" />
              <SegmentedControl
                options={['Half Width', 'Full Width']}
                selectedIndex={configuring.span === 'HALF' ? 0 : 1}
                onSelect={(i) => {
                  const next = i === 0 ? 'HALF' : 'FULL';
                  updateHomeWidget(configuring.id, { span: next });
                  setConfiguring((c) => (c ? { ...c, span: next } : c));
                }}
              />
            </div>

            {configuring.type === 'CLOCK' && (
              <>
                <div>
                  <SectionHeader title="Clock Style" />
                  <SegmentedControl
                    options={['Inline', 'Minimal', 'Large']}
                    selectedIndex={(['INLINE', 'MINIMAL', 'LARGE'] as HomeClockStyle[]).indexOf(
                      configuring.config.clockStyle === 'STACKED'
                        ? 'INLINE'
                        : configuring.config.clockStyle ?? 'MINIMAL',
                    )}
                    onSelect={(i) => {
                      const next = (['INLINE', 'MINIMAL', 'LARGE'] as HomeClockStyle[])[i];
                      updateHomeWidget(configuring.id, { config: { clockStyle: next } });
                      setConfiguring((c) =>
                        c ? { ...c, config: { ...c.config, clockStyle: next } } : c,
                      );
                    }}
                  />
                </div>
                <div className="flex items-center justify-between py-1">
                  <span className="text-sm font-medium" style={{ color: 'var(--aether-on-surface)' }}>
                    24-hour format
                  </span>
                  <AetherSwitch
                    checked={configuring.config.use24Hour ?? prefs.homeClockUse24Hour}
                    onCheckedChange={(v) => {
                      updateHomeWidget(configuring.id, { config: { use24Hour: v } });
                      setConfiguring((c) =>
                        c ? { ...c, config: { ...c.config, use24Hour: v } } : c,
                      );
                    }}
                  />
                </div>
                <div className="flex items-center justify-between py-1">
                  <span className="text-sm font-medium" style={{ color: 'var(--aether-on-surface)' }}>
                    Show date
                  </span>
                  <AetherSwitch
                    checked={configuring.config.showDate !== false}
                    onCheckedChange={(v) => {
                      updateHomeWidget(configuring.id, { config: { showDate: v } });
                      setConfiguring((c) =>
                        c ? { ...c, config: { ...c.config, showDate: v } } : c,
                      );
                    }}
                  />
                </div>
              </>
            )}

            {configuring.type === 'WEATHER' && (
              <div>
                <SectionHeader title="Temperature Unit" />
                <SegmentedControl
                  options={['Celsius (°C)', 'Fahrenheit (°F)']}
                  selectedIndex={(configuring.config.tempUnit ?? prefs.weatherTempUnit) === 'C' ? 0 : 1}
                  onSelect={(i) => {
                    const next = i === 0 ? 'C' : 'F';
                    updateHomeWidget(configuring.id, { config: { tempUnit: next } });
                    setConfiguring((c) =>
                      c ? { ...c, config: { ...c.config, tempUnit: next } } : c,
                    );
                  }}
                />
              </div>
            )}

            {configuring.type === 'FOCUS_TIMER' && (
              <div>
                <SectionHeader title="Default Preset" />
                <SegmentedControl
                  options={['5 min', '15 min', '25 min']}
                  selectedIndex={[5, 15, 25].indexOf(configuring.config.timerPresetMinutes ?? 25)}
                  onSelect={(i) => {
                    const next = [5, 15, 25][i];
                    updateHomeWidget(configuring.id, { config: { timerPresetMinutes: next } });
                    setConfiguring((c) =>
                      c ? { ...c, config: { ...c.config, timerPresetMinutes: next } } : c,
                    );
                  }}
                />
              </div>
            )}
          </div>
        </BottomSheetCard>
      )}
    </div>
  );
};

const InlineFocusTimerWidget: React.FC<{
  presetMinutes: number;
  compact: boolean;
  chipSurface: string;
  primaryInk: string;
  secondaryInk: string;
}> = ({ presetMinutes, compact, chipSurface, primaryInk, secondaryInk }) => {
  const [secondsLeft, setSecondsLeft] = useState(presetMinutes * 60);
  const [endAtMs, setEndAtMs] = useState<number | null>(null);

  useEffect(() => {
    if (endAtMs === null) {
      setSecondsLeft(presetMinutes * 60);
    }
  }, [presetMinutes, endAtMs]);

  useEffect(() => {
    if (endAtMs === null) return;
    const tick = () => {
      if (document.visibilityState !== 'visible') return;
      const rem = Math.max(0, Math.ceil((endAtMs - Date.now()) / 1000));
      setSecondsLeft(rem);
      if (rem === 0) setEndAtMs(null);
    };
    tick();
    const id = window.setInterval(tick, 1000);
    document.addEventListener('visibilitychange', tick);
    return () => {
      window.clearInterval(id);
      document.removeEventListener('visibilitychange', tick);
    };
  }, [endAtMs]);

  const running = endAtMs !== null;
  const mm = String(Math.floor(secondsLeft / 60)).padStart(2, '0');
  const ss = String(secondsLeft % 60).padStart(2, '0');

  return (
    <div
      className="aether-card px-4 py-3.5 flex items-center justify-between gap-3"
      style={{ backgroundColor: chipSurface }}
    >
      <div>
        {!compact && (
          <div className="text-[10px] font-medium uppercase tracking-[0.08em]" style={{ color: secondaryInk }}>
            Focus Timer
          </div>
        )}
        <div
          className="font-aether-mono text-xl font-medium tabular-nums mt-0.5"
          style={{ color: primaryInk }}
        >
          {mm}:{ss}
        </div>
      </div>
      <div className="flex items-center gap-1.5">
        <button
          type="button"
          onClick={() => {
            if (running) {
              setEndAtMs(null);
            } else {
              const base = secondsLeft > 0 ? secondsLeft : presetMinutes * 60;
              setEndAtMs(Date.now() + base * 1000);
            }
          }}
          aria-label={running ? 'Pause focus timer' : 'Start focus timer'}
          className="w-8 h-8 rounded-lg flex items-center justify-center cursor-pointer hover:opacity-90"
          style={{
            backgroundColor: 'var(--aether-accent)',
            color: 'var(--aether-on-primary)',
          }}
        >
          {running ? <Pause size={13} strokeWidth={2} /> : <Play size={13} strokeWidth={2} />}
        </button>
        <button
          type="button"
          onClick={() => {
            setEndAtMs(null);
            setSecondsLeft(presetMinutes * 60);
          }}
          aria-label="Reset focus timer"
          className="w-8 h-8 rounded-lg border flex items-center justify-center hover:bg-black/5 dark:hover:bg-white/10 cursor-pointer"
          style={{ borderColor: 'var(--aether-border)', color: secondaryInk }}
        >
          <RotateCcw size={13} strokeWidth={1.75} />
        </button>
      </div>
    </div>
  );
};

const InlineCalendarWidget: React.FC<{
  today: Date;
  compact: boolean;
  chipSurface: string;
  primaryInk: string;
  secondaryInk: string;
}> = ({ today, compact, chipSurface, primaryInk, secondaryInk }) => {
  const year = today.getFullYear();
  const month = today.getMonth();
  const monthName = today.toLocaleDateString(undefined, { month: 'long', year: 'numeric' });
  const firstDay = new Date(year, month, 1).getDay();
  const days = new Date(year, month + 1, 0).getDate();

  if (compact) {
    return (
      <div
        className="aether-card px-4 py-3.5 flex items-center justify-between"
        style={{ backgroundColor: chipSurface }}
      >
        <div>
          <div className="text-[10px] font-medium uppercase tracking-[0.08em]" style={{ color: secondaryInk }}>
            {today.toLocaleDateString(undefined, { weekday: 'long' })}
          </div>
          <div className="font-aether-display text-lg font-medium tracking-[-0.02em] mt-0.5" style={{ color: primaryInk }}>
            {today.toLocaleDateString(undefined, { month: 'long', day: 'numeric' })}
          </div>
        </div>
        <span className="font-aether-mono text-xs" style={{ color: secondaryInk }}>
          {year}
        </span>
      </div>
    );
  }

  return (
    <div
      className="aether-card p-4"
      style={{ backgroundColor: chipSurface }}
    >
      <div className="text-[10px] font-semibold uppercase tracking-[0.08em] mb-2.5" style={{ color: secondaryInk }}>
        {monthName}
      </div>
      <div className="grid grid-cols-7 gap-y-1 text-center">
        {WEEKDAYS.map((d, i) => (
          <div key={`${d}-${i}`} className="font-aether-mono text-[10px] opacity-60" style={{ color: secondaryInk }}>
            {d}
          </div>
        ))}
        {Array.from({ length: firstDay }).map((_, i) => (
          <div key={`b-${i}`} />
        ))}
        {Array.from({ length: days }, (_, i) => {
          const day = i + 1;
          const isToday = day === today.getDate();
          return (
            <div key={day} className="flex items-center justify-center h-6">
              <span
                className="w-5 h-5 rounded-md flex items-center justify-center font-aether-mono text-[10px]"
                style={{
                  backgroundColor: isToday ? 'var(--aether-accent)' : undefined,
                  color: isToday ? 'var(--aether-on-primary)' : primaryInk,
                  fontWeight: isToday ? 600 : 400,
                }}
              >
                {day}
              </span>
            </div>
          );
        })}
      </div>
    </div>
  );
};
