import React, { useMemo, useState } from 'react';
import {
  ArrowLeft,
  BatteryCharging,
  Calendar,
  Clock,
  CloudSun,
  MapPin,
  Maximize2,
  Minimize2,
  MoveDown,
  MoveUp,
  Pause,
  Play,
  Plus,
  RefreshCw,
  Timer,
  X,
} from 'lucide-react';
import { useLauncher } from '../state/launcherStore';
import { type HomeWidgetType } from '../models/types';
import { useMinuteClock } from '../hooks/useMinuteClock';
import {
  formatTemperature,
  formatUpdatedAgo,
  wmoCodeToCondition,
} from '../domain/weatherService';

const WIDGET_CATALOG: Array<{
  type: HomeWidgetType;
  label: string;
  desc: string;
}> = [
  { type: 'CLOCK', label: 'Clock & Date', desc: 'Large typography minute-aligned readout' },
  { type: 'WEATHER', label: 'Weather', desc: 'Live Open-Meteo conditions & location' },
  { type: 'FOCUS_TIMER', label: 'Focus Countdown', desc: 'Start/pause distraction-free session' },
  { type: 'DEVICE_PULSE', label: 'Battery & Status', desc: 'Live battery level & active profile' },
  { type: 'CALENDAR', label: 'Upcoming Schedule', desc: 'Next agenda slot at a glance' },
  { type: 'QUICK_ACTIONS', label: 'Quick Actions', desc: 'One-tap Search, Drawer, Settings' },
];

export const WidgetsScreen: React.FC = () => {
  const {
    prefs,
    updatePrefs,
    addHomeWidget,
    removeHomeWidget,
    updateHomeWidget,
    moveHomeWidget,
    weatherSnapshot,
    weatherLoading,
    weatherError,
    refreshWeather,
    requestGpsWeatherLocation,
    setManualWeatherLocation,
    batteryPercent,
    batteryCharging,
    activeProfile,
    focusTimerActive,
    focusRemainingSeconds,
    toggleFocusTimer,
    startFocusTimer,
    setScreen,
    openSettingsAt,
  } = useLauncher();

  const now = useMinuteClock();
  const [cityOpen, setCityOpen] = useState(false);

  const sortedWidgets = useMemo(
    () => [...prefs.homeWidgets].sort((a, b) => a.order - b.order),
    [prefs.homeWidgets],
  );

  const timeStr = useMemo(() => {
    const h = prefs.homeClockUse24Hour ? now.getHours() : now.getHours() % 12 || 12;
    return `${String(h).padStart(2, '0')}:${String(now.getMinutes()).padStart(2, '0')}`;
  }, [now, prefs.homeClockUse24Hour]);

  const mm = String(Math.floor(focusRemainingSeconds / 60)).padStart(2, '0');
  const ss = String(focusRemainingSeconds % 60).padStart(2, '0');

  const presetCities = [
    { name: 'San Francisco', country: 'US', latitude: 37.7749, longitude: -122.4194 },
    { name: 'London', country: 'UK', latitude: 51.5072, longitude: -0.1276 },
    { name: 'Tokyo', country: 'JP', latitude: 35.6762, longitude: 139.6503 },
    { name: 'Berlin', country: 'DE', latitude: 52.52, longitude: 13.405 },
  ];

  return (
    <div
      className={`w-full h-full flex flex-col overflow-hidden aether-step-fade ${
        prefs.focusMonochrome ? 'aether-monochrome' : ''
      }`}
      style={{ backgroundColor: 'var(--aether-bg)', color: 'var(--aether-on-surface)' }}
    >
      <div className="w-full max-w-[430px] mx-auto h-full flex flex-col overflow-y-auto aether-no-scrollbar px-6 pt-4 pb-10">
        {/* Top Bar */}
        <header className="flex items-center justify-between mb-6 shrink-0">
          <button
            type="button"
            onClick={() => setScreen('home')}
            className="flex items-center gap-2 text-[14px] cursor-pointer hover:opacity-80"
            style={{ color: 'var(--aether-on-surface)' }}
          >
            <ArrowLeft size={17} strokeWidth={1.75} />
            <span className="font-medium">Widgets</span>
          </button>

          <button
            type="button"
            onClick={() => updatePrefs({ widgetGridSnapped: !prefs.widgetGridSnapped })}
            className="text-[11px] font-aether-mono cursor-pointer hover:opacity-80"
            style={{
              color: prefs.widgetGridSnapped
                ? 'var(--aether-accent)'
                : 'var(--aether-on-surface-variant)',
            }}
          >
            {prefs.widgetGridSnapped ? 'Snap 4×4' : 'Free Grid'}
          </button>
        </header>

        {/* Live Snap Canvas Dot Grid */}
        <section
          className={`rounded-xl border p-4 mb-6 ${prefs.widgetGridSnapped ? 'snap-canvas' : ''}`}
          style={{
            borderColor: 'var(--aether-border)',
            backgroundColor: 'var(--aether-surface)',
          }}
        >
          <div className="flex items-center justify-between mb-3">
            <span
              className="text-[11px] font-aether-mono uppercase tracking-[0.06em]"
              style={{ color: 'var(--aether-on-surface-disabled)' }}
            >
              Active Canvas ({sortedWidgets.length})
            </span>
            <button
              type="button"
              onClick={() => setCityOpen((v) => !v)}
              className="flex items-center gap-1 text-[11px] font-aether-mono cursor-pointer hover:opacity-80"
              style={{ color: 'var(--aether-accent)' }}
            >
              <MapPin size={11} />
              <span>{prefs.weatherLocation?.name ?? 'Set Location'}</span>
            </button>
          </div>

          {cityOpen && (
            <div
              className="rounded-lg border p-3 mb-3 space-y-2 aether-fade-up"
              style={{
                backgroundColor: 'var(--aether-bg)',
                borderColor: 'var(--aether-border)',
              }}
            >
              <div className="flex items-center justify-between">
                <span className="text-[12px] font-medium">Weather Location</span>
                <button
                  type="button"
                  onClick={requestGpsWeatherLocation}
                  className="text-[11px] font-aether-mono cursor-pointer"
                  style={{ color: 'var(--aether-accent)' }}
                >
                  Use GPS
                </button>
              </div>
              <div className="grid grid-cols-2 gap-1.5">
                {presetCities.map((c) => (
                  <button
                    key={c.name}
                    type="button"
                    onClick={() => {
                      setManualWeatherLocation({ ...c, source: 'MANUAL' });
                      setCityOpen(false);
                    }}
                    className="px-2.5 py-1.5 rounded-md border text-[11px] text-left cursor-pointer hover:border-[var(--aether-accent)]"
                    style={{
                      borderColor: 'var(--aether-border)',
                      color: 'var(--aether-on-surface)',
                    }}
                  >
                    {c.name}
                  </button>
                ))}
              </div>
              {weatherError && (
                <p className="text-[11px]" style={{ color: 'var(--aether-error)' }}>
                  {weatherError}
                </p>
              )}
            </div>
          )}

          {sortedWidgets.length === 0 ? (
            <div
              className="py-10 text-center text-[13px]"
              style={{ color: 'var(--aether-on-surface-variant)' }}
            >
              Canvas is clean. Add a widget below to snap it into place.
            </div>
          ) : (
            <div className="grid grid-cols-2 gap-2.5">
              {sortedWidgets.map((w, idx) => {
                const isFull = w.span === 'FULL';
                return (
                  <div
                    key={w.id}
                    className={`aether-widget-node rounded-lg border p-3.5 flex flex-col justify-between gap-3 ${
                      isFull ? 'col-span-2' : 'col-span-1'
                    }`}
                    style={{
                      backgroundColor: 'var(--aether-bg)',
                      borderColor: 'var(--aether-border)',
                    }}
                  >
                    {/* Widget Controls */}
                    <div className="flex items-center justify-between gap-1">
                      <span
                        className="text-[10px] font-aether-mono uppercase tracking-[0.06em] truncate"
                        style={{ color: 'var(--aether-on-surface-disabled)' }}
                      >
                        {w.type.replace('_', ' ')}
                      </span>
                      <div className="flex items-center gap-1">
                        <button
                          type="button"
                          aria-label="Toggle widget size"
                          onClick={() =>
                            updateHomeWidget(w.id, { span: isFull ? 'HALF' : 'FULL' })
                          }
                          className="w-6 h-6 flex items-center justify-center opacity-50 hover:opacity-100 cursor-pointer"
                        >
                          {isFull ? <Minimize2 size={11} /> : <Maximize2 size={11} />}
                        </button>
                        {idx > 0 && (
                          <button
                            type="button"
                            aria-label="Move widget up"
                            onClick={() => moveHomeWidget(w.id, -1)}
                            className="w-6 h-6 flex items-center justify-center opacity-50 hover:opacity-100 cursor-pointer"
                          >
                            <MoveUp size={11} />
                          </button>
                        )}
                        {idx < sortedWidgets.length - 1 && (
                          <button
                            type="button"
                            aria-label="Move widget down"
                            onClick={() => moveHomeWidget(w.id, 1)}
                            className="w-6 h-6 flex items-center justify-center opacity-50 hover:opacity-100 cursor-pointer"
                          >
                            <MoveDown size={11} />
                          </button>
                        )}
                        <button
                          type="button"
                          aria-label="Remove widget"
                          onClick={() => removeHomeWidget(w.id)}
                          className="w-6 h-6 flex items-center justify-center opacity-50 hover:opacity-100 cursor-pointer"
                        >
                          <X size={12} />
                        </button>
                      </div>
                    </div>

                    {/* Widget Body */}
                    {w.type === 'CLOCK' && (
                      <div className="flex items-baseline justify-between gap-2">
                        <span className="font-aether-clock text-[32px] leading-none tracking-[-0.03em] tabular-nums">
                          {timeStr}
                        </span>
                        <span
                          className="text-[11px]"
                          style={{ color: 'var(--aether-on-surface-variant)' }}
                        >
                          {now.toLocaleDateString(undefined, { weekday: 'short', day: 'numeric' })}
                        </span>
                      </div>
                    )}

                    {w.type === 'WEATHER' && (
                      <div className="flex items-center justify-between gap-2">
                        <div className="min-w-0">
                          {weatherSnapshot ? (
                            <>
                              <div className="text-[24px] font-aether-clock leading-none">
                                {formatTemperature(
                                  weatherSnapshot.temperatureC,
                                  prefs.weatherTempUnit,
                                )}
                              </div>
                              <div
                                className="text-[11px] mt-1 truncate"
                                style={{ color: 'var(--aether-on-surface-variant)' }}
                              >
                                {
                                  wmoCodeToCondition(
                                    weatherSnapshot.weatherCode,
                                    weatherSnapshot.isDay,
                                  ).label
                                }{' '}
                                · {formatUpdatedAgo(weatherSnapshot.fetchedAtMs, Date.now())}
                              </div>
                            </>
                          ) : (
                            <div
                              className="text-[12px]"
                              style={{ color: 'var(--aether-on-surface-variant)' }}
                            >
                              {weatherLoading ? 'Fetching weather…' : 'Select location above'}
                            </div>
                          )}
                        </div>
                        <button
                          type="button"
                          onClick={() => refreshWeather(true)}
                          aria-label="Refresh weather"
                          className="w-7 h-7 flex items-center justify-center rounded-md border cursor-pointer hover:border-[var(--aether-accent)]"
                          style={{ borderColor: 'var(--aether-border)' }}
                        >
                          <RefreshCw
                            size={12}
                            className={weatherLoading ? 'animate-spin' : ''}
                          />
                        </button>
                      </div>
                    )}

                    {w.type === 'FOCUS_TIMER' && (
                      <div className="flex items-center justify-between gap-2">
                        <div className="flex items-center gap-2">
                          <Timer size={15} style={{ color: 'var(--aether-accent)' }} />
                          <span className="font-aether-mono text-[20px]">
                            {mm}:{ss}
                          </span>
                        </div>
                        <button
                          type="button"
                          onClick={() =>
                            focusTimerActive ? toggleFocusTimer() : startFocusTimer(25)
                          }
                          className="w-7 h-7 rounded-md flex items-center justify-center cursor-pointer"
                          style={{
                            backgroundColor: 'var(--aether-accent)',
                            color: 'var(--aether-on-primary)',
                          }}
                          aria-label={focusTimerActive ? 'Pause timer' : 'Start timer'}
                        >
                          {focusTimerActive ? <Pause size={12} /> : <Play size={12} />}
                        </button>
                      </div>
                    )}

                    {w.type === 'DEVICE_PULSE' && (
                      <div className="flex items-center justify-between">
                        <div className="flex items-center gap-2">
                          <BatteryCharging
                            size={15}
                            style={{ color: 'var(--aether-accent)' }}
                          />
                          <span className="font-aether-mono text-[18px]">
                            {batteryPercent !== null ? `${batteryPercent}%` : '—'}
                          </span>
                        </div>
                        <span
                          className="text-[11px] font-aether-mono"
                          style={{ color: 'var(--aether-on-surface-variant)' }}
                        >
                          {batteryCharging
                            ? 'Charging'
                            : batteryPercent !== null
                              ? activeProfile.name
                              : 'No OS Battery API'}
                        </span>
                      </div>
                    )}

                    {w.type === 'CALENDAR' && (
                      <div className="flex items-center gap-2.5">
                        <Calendar size={15} style={{ color: 'var(--aether-accent)' }} />
                        <div className="min-w-0">
                          <div className="text-[13px] truncate">No calendar connected</div>
                          <div
                            className="text-[11px] font-aether-mono"
                            style={{ color: 'var(--aether-on-surface-variant)' }}
                          >
                            Local calendar access required
                          </div>
                        </div>
                      </div>
                    )}

                    {w.type === 'QUICK_ACTIONS' && (
                      <div className="flex items-center gap-2">
                        <button
                          type="button"
                          onClick={() => setScreen('search')}
                          className="flex-1 py-1.5 rounded-md border text-[11px] font-aether-mono cursor-pointer"
                          style={{ borderColor: 'var(--aether-border)' }}
                        >
                          Search
                        </button>
                        <button
                          type="button"
                          onClick={() => setScreen('drawer')}
                          className="flex-1 py-1.5 rounded-md border text-[11px] font-aether-mono cursor-pointer"
                          style={{ borderColor: 'var(--aether-border)' }}
                        >
                          Drawer
                        </button>
                        <button
                          type="button"
                          onClick={() => openSettingsAt('HUB')}
                          className="flex-1 py-1.5 rounded-md border text-[11px] font-aether-mono cursor-pointer"
                          style={{ borderColor: 'var(--aether-border)' }}
                        >
                          System
                        </button>
                      </div>
                    )}
                  </div>
                );
              })}
            </div>
          )}
        </section>

        {/* Widget Board Add List */}
        <section>
          <div
            className="text-[11px] font-aether-mono uppercase tracking-[0.06em] mb-2"
            style={{ color: 'var(--aether-on-surface-disabled)' }}
          >
            Widget Board
          </div>
          <ul
            className="divide-y divide-[var(--aether-border)] border-y"
            style={{ borderColor: 'var(--aether-border)' }}
          >
            {WIDGET_CATALOG.map((item) => (
              <li
                key={item.type}
                className="flex items-center justify-between py-3.5"
                style={{ borderColor: 'var(--aether-border)' }}
              >
                <div className="min-w-0 pr-3">
                  <div className="text-[14px] flex items-center gap-2">
                    {item.type === 'CLOCK' && <Clock size={13} style={{ color: 'var(--aether-on-surface-variant)' }} />}
                    {item.type === 'WEATHER' && <CloudSun size={13} style={{ color: 'var(--aether-on-surface-variant)' }} />}
                    <span>{item.label}</span>
                  </div>
                  <div
                    className="text-[12px] mt-0.5 truncate"
                    style={{ color: 'var(--aether-on-surface-variant)' }}
                  >
                    {item.desc}
                  </div>
                </div>

                <button
                  type="button"
                  onClick={() => addHomeWidget(item.type)}
                  className="flex items-center gap-1 px-2.5 py-1.5 rounded-md border text-[11px] font-aether-mono shrink-0 cursor-pointer hover:border-[var(--aether-accent)]"
                  style={{
                    borderColor: 'var(--aether-border)',
                    color: 'var(--aether-on-surface)',
                  }}
                >
                  <Plus size={12} />
                  <span>Add</span>
                </button>
              </li>
            ))}
          </ul>
        </section>
      </div>
    </div>
  );
};
