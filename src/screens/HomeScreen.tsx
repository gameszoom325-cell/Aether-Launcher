import React, { useMemo, useRef, useState } from 'react';
import {
  ChevronUp,
  Folder,
  MoreHorizontal,
  Pause,
  Play,
  SkipBack,
  SkipForward,
} from 'lucide-react';
import { useLauncher } from '../state/launcherStore';
import { AppIconGlyph } from '../components/AppIcon';
import { FolderBottomSheet } from './FolderBottomSheet';
import { getDisplayLabel } from '../models/types';
import {
  homeDisplayModeLabel,
  resolveAetherNow,
} from '../domain/aetherFeatures';
import { useMinuteClock } from '../hooks/useMinuteClock';
import { formatTemperature, wmoCodeToCondition } from '../domain/weatherService';

function formatClock(date: Date, use24Hour: boolean): { hours: string; mins: string } {
  const rawH = date.getHours();
  const h = use24Hour ? rawH : rawH % 12 || 12;
  return {
    hours: String(h).padStart(2, '0'),
    mins: String(date.getMinutes()).padStart(2, '0'),
  };
}

function formatDateLine(date: Date): string {
  return date.toLocaleDateString(undefined, {
    weekday: 'long',
    day: 'numeric',
    month: 'long',
  });
}

export const HomeScreen: React.FC = () => {
  const {
    prefs,
    apps,
    favorites,
    folders,
    notificationCounts,
    weatherSnapshot,
    batteryPercent,
    batteryCharging,
    activeProfile,
    focusTimerActive,
    focusRemainingSeconds,
    mediaPlaying,
    toggleMediaPlaying,
    cycleHomeMode,
    cycleAetherNow,
    launchApp,
    openAppContext,
    openFolderId,
    setOpenFolderId,
    persistFavoriteOrder,
    setScreen,
    openSettingsAt,
    executeGesture,
    showToast,
  } = useLauncher();

  const now = useMinuteClock();
  const clockParts = formatClock(now, prefs.homeClockUse24Hour);
  const dateLine = formatDateLine(now);

  const weatherText = useMemo(() => {
    if (!weatherSnapshot) return null;
    const temp = formatTemperature(weatherSnapshot.temperatureC, prefs.weatherTempUnit);
    const cond = wmoCodeToCondition(weatherSnapshot.weatherCode, weatherSnapshot.isDay).label;
    return `${temp} ${cond}`;
  }, [weatherSnapshot, prefs.weatherTempUnit]);

  const aetherNow = useMemo(
    () =>
      resolveAetherNow({
        mode: prefs.aetherNowMode,
        weatherText,
        batteryPercent,
        batteryCharging,
        focusTimerActive,
        focusRemainingSeconds,
        mediaPlaying,
      }),
    [
      prefs.aetherNowMode,
      weatherText,
      batteryPercent,
      batteryCharging,
      focusTimerActive,
      focusRemainingSeconds,
      mediaPlaying,
    ],
  );

  // Respect active profile curated apps when distraction-free mode is active
  const visibleApps = useMemo(() => {
    if (prefs.focusDistractionFree && activeProfile.appKeys.length > 0) {
      const fromProfile = activeProfile.appKeys
        .map((k) => apps.find((a) => a.key === k && !a.isHidden))
        .filter((a): a is NonNullable<typeof a> => Boolean(a));
      if (fromProfile.length > 0) return fromProfile.slice(0, 6);
    }
    return favorites.slice(0, 6);
  }, [prefs.focusDistractionFree, activeProfile.appKeys, apps, favorites]);

  const primaryFolder = folders[0] ?? null;
  const openFolder = useMemo(
    () => (openFolderId !== null ? folders.find((f) => f.id === openFolderId) ?? null : null),
    [openFolderId, folders],
  );

  // Minimal drag reorder state
  const [draggingKey, setDraggingKey] = useState<string | null>(null);
  const [dragOverKey, setDragOverKey] = useState<string | null>(null);
  const touchStartY = useRef<number | null>(null);
  const touchStartX = useRef<number | null>(null);
  const lastTapRef = useRef<number>(0);

  const handleDrop = (targetKey: string) => {
    if (!draggingKey || draggingKey === targetKey) {
      setDraggingKey(null);
      setDragOverKey(null);
      return;
    }
    const keys = visibleApps.map((a) => a.key);
    const fromIdx = keys.indexOf(draggingKey);
    const toIdx = keys.indexOf(targetKey);
    if (fromIdx < 0 || toIdx < 0) return;
    const next = [...keys];
    const [moved] = next.splice(fromIdx, 1);
    next.splice(toIdx, 0, moved);
    const rest = favorites.map((f) => f.key).filter((k) => !next.includes(k));
    persistFavoriteOrder([...next, ...rest]);
    setDraggingKey(null);
    setDragOverKey(null);
  };

  const handleSurfaceTouchStart = (e: React.TouchEvent) => {
    if (e.touches.length === 1) {
      touchStartY.current = e.touches[0].clientY;
      touchStartX.current = e.touches[0].clientX;
    }
  };

  const handleSurfaceTouchEnd = (e: React.TouchEvent) => {
    if (touchStartY.current === null || touchStartX.current === null) return;
    const endY = e.changedTouches[0]?.clientY ?? touchStartY.current;
    const endX = e.changedTouches[0]?.clientX ?? touchStartX.current;
    const dy = endY - touchStartY.current;
    const dx = endX - touchStartX.current;
    touchStartY.current = null;
    touchStartX.current = null;

    if (Math.abs(dy) > 72 && Math.abs(dy) > Math.abs(dx) * 1.4) {
      if (dy < 0) executeGesture('SWIPE_UP', 'OPEN_APP_DRAWER');
      else executeGesture('SWIPE_DOWN', 'EXPAND_NOTIFICATIONS');
    } else if (dx > 72 && Math.abs(dx) > Math.abs(dy) * 1.4) {
      executeGesture('SWIPE_RIGHT', 'OPEN_SEARCH');
    }
  };

  const handleEmptyDoubleTap = (e: React.MouseEvent) => {
    if (e.target !== e.currentTarget) return;
    const t = Date.now();
    if (t - lastTapRef.current < 320) {
      executeGesture('DOUBLE_TAP', 'OPEN_SEARCH');
    }
    lastTapRef.current = t;
  };

  const showIcon = prefs.homeDisplayMode !== 'TYPOGRAPHY';
  const showLabel = prefs.homeDisplayMode !== 'ICON';
  const batteryDisplay = batteryPercent !== null ? `${batteryPercent}%` : null;

  return (
    <div
      className={`relative w-full h-full flex flex-col justify-between overflow-hidden ${
        prefs.focusMonochrome ? 'aether-monochrome' : ''
      }`}
      style={{ backgroundColor: 'var(--aether-bg)', color: 'var(--aether-on-surface)' }}
      onTouchStart={handleSurfaceTouchStart}
      onTouchEnd={handleSurfaceTouchEnd}
      onClick={handleEmptyDoubleTap}
    >
      <div className="w-full max-w-[430px] mx-auto h-full flex flex-col justify-between px-6 pt-3 pb-4">
        {/* Top Status Strip (Reference Exact) */}
        <header
          className="flex items-center justify-between text-[11px] font-aether-mono shrink-0"
          style={{ color: 'var(--aether-on-surface-variant)' }}
        >
          <button
            type="button"
            onClick={() => openSettingsAt('FOCUS')}
            className="flex items-center gap-2 hover:opacity-80 cursor-pointer"
          >
            <span
              className="w-1.5 h-1.5 rounded-full inline-block"
              style={{ backgroundColor: 'var(--aether-accent)' }}
            />
            <span>{activeProfile.name}</span>
          </button>

          <div className="flex items-center gap-3">
            <button
              type="button"
              onClick={cycleHomeMode}
              title="Switch Home display mode"
              className="hover:opacity-100 transition-opacity cursor-pointer"
              style={{ color: 'var(--aether-on-surface-variant)' }}
            >
              {homeDisplayModeLabel(prefs.homeDisplayMode)}
            </button>
            <button
              type="button"
              onClick={() => setScreen('search')}
              className="hover:opacity-100 transition-opacity cursor-pointer"
              style={{ color: 'var(--aether-on-surface-variant)' }}
            >
              Search
            </button>
            {batteryDisplay && <span aria-label="Battery level">{batteryDisplay}</span>}
          </div>
        </header>

        {/* Clock + Date + Borderless Living Aether Now */}
        <section className="pt-8 shrink-0">
          <div className="flex items-baseline justify-between gap-2">
            <div
              className="font-aether-clock font-normal leading-none tracking-[-0.04em] tabular-nums flex items-baseline aether-digit-in"
              style={{
                fontSize: `${Math.round(64 * (prefs.homeClockScale || 1))}px`,
                color: 'var(--aether-on-surface)',
              }}
            >
              <span>{clockParts.hours}</span>
              <span className="opacity-35 mx-[1px]">:</span>
              <span>{clockParts.mins}</span>
            </div>

            <button
              type="button"
              onClick={cycleAetherNow}
              title="Tap to cycle Aether Now state"
              className="text-[11px] font-aether-mono pb-2 shrink-0 cursor-pointer hover:opacity-80 transition-opacity"
              style={{ color: 'var(--aether-on-surface-variant)' }}
            >
              {aetherNow.label}
            </button>
          </div>

          <p
            className="mt-2.5 text-[14px]"
            style={{ color: 'var(--aether-on-surface-variant)' }}
          >
            {dateLine}
          </p>

          {/* Living Aether Now Slot — Collapses completely when Idle */}
          {!aetherNow.hidden && (
            <div
              className="mt-7 flex items-center gap-3 aether-fade-up"
              role="status"
              aria-live="polite"
            >
              <span
                className="w-0.5 h-5 rounded-full shrink-0"
                style={{ backgroundColor: 'var(--aether-accent)' }}
              />
              <button
                type="button"
                onClick={cycleAetherNow}
                className="flex-1 min-w-0 text-left text-[13px] truncate cursor-pointer hover:opacity-80 transition-opacity"
                style={{ color: 'var(--aether-on-surface)' }}
              >
                {aetherNow.primaryText}
              </button>

              {aetherNow.showMediaControls && (
                <div
                  className="flex items-center gap-1 shrink-0"
                  style={{ color: 'var(--aether-on-surface-variant)' }}
                >
                  <button
                    type="button"
                    aria-label="Previous track"
                    onClick={() => showToast('Previous track')}
                    className="w-7 h-7 flex items-center justify-center rounded-md hover:opacity-80 cursor-pointer"
                  >
                    <SkipBack size={13} strokeWidth={1.75} />
                  </button>
                  <button
                    type="button"
                    aria-label={mediaPlaying ? 'Pause' : 'Play'}
                    onClick={toggleMediaPlaying}
                    className="w-7 h-7 flex items-center justify-center rounded-md hover:opacity-80 cursor-pointer"
                    style={{ color: 'var(--aether-on-surface)' }}
                  >
                    {mediaPlaying ? <Pause size={13} /> : <Play size={13} />}
                  </button>
                  <button
                    type="button"
                    aria-label="Next track"
                    onClick={() => showToast('Next track')}
                    className="w-7 h-7 flex items-center justify-center rounded-md hover:opacity-80 cursor-pointer"
                  >
                    <SkipForward size={13} strokeWidth={1.75} />
                  </button>
                </div>
              )}
            </div>
          )}
        </section>

        {/* Bottom-Weighted One-Handed Favorite Rows (No cards, no borders) */}
        <main className="mt-auto pb-5 pt-6 flex flex-col">
          {prefs.homeDisplayMode === 'ICON' ? (
            <div className="grid grid-cols-4 gap-y-5 gap-x-4 py-2">
              {visibleApps.map((app, i) => {
                const unread = notificationCounts[app.packageName] ?? 0;
                return (
                  <button
                    key={app.key}
                    type="button"
                    onClick={() => launchApp(app)}
                    onContextMenu={(e) => {
                      e.preventDefault();
                      openAppContext(app);
                    }}
                    className="relative flex items-center justify-center h-14 rounded-lg aether-app-row aether-row-stagger cursor-pointer hover:bg-black/[0.03] dark:hover:bg-white/[0.03]"
                    style={{ animationDelay: `${i * 18}ms` }}
                    aria-label={getDisplayLabel(app)}
                  >
                    <AppIconGlyph
                      app={app}
                      sizePx={24}
                      iconPackPackage={prefs.iconPackPackage}
                      overrideDrawable={prefs.iconOverrides[app.key]}
                      color={
                        prefs.iconAutoRecolorAccent
                          ? 'var(--aether-accent)'
                          : 'var(--aether-on-surface)'
                      }
                    />
                    {prefs.notificationDotsEnabled && unread > 0 && (
                      <span
                        className="absolute top-3 right-3 w-1.5 h-1.5 rounded-full"
                        style={{ backgroundColor: 'var(--aether-accent)' }}
                      />
                    )}
                  </button>
                );
              })}
            </div>
          ) : (
            <ul className="flex flex-col">
              {visibleApps.map((app, i) => {
                const unread = notificationCounts[app.packageName] ?? 0;
                const label = getDisplayLabel(app);
                const isDragOver = dragOverKey === app.key && draggingKey !== app.key;
                return (
                  <li
                    key={app.key}
                    draggable
                    onDragStart={() => setDraggingKey(app.key)}
                    onDragOver={(e) => {
                      e.preventDefault();
                      setDragOverKey(app.key);
                    }}
                    onDragLeave={() => setDragOverKey(null)}
                    onDrop={() => handleDrop(app.key)}
                    onDragEnd={() => {
                      setDraggingKey(null);
                      setDragOverKey(null);
                    }}
                    className="aether-row-stagger flex items-center justify-between min-h-[58px] transition-opacity"
                    style={{
                      animationDelay: `${i * 18}ms`,
                      borderTop: isDragOver ? '1px solid var(--aether-accent)' : '1px solid transparent',
                      opacity: draggingKey === app.key ? 0.45 : 1,
                    }}
                  >
                    <button
                      type="button"
                      onClick={() => launchApp(app)}
                      onContextMenu={(e) => {
                        e.preventDefault();
                        openAppContext(app);
                      }}
                      className="flex-1 flex items-center gap-4 text-left h-full py-2 aether-app-row cursor-pointer min-w-0"
                    >
                      {showIcon && (
                        <span className="w-6 flex items-center justify-center shrink-0">
                          <AppIconGlyph
                            app={app}
                            sizePx={20}
                            iconPackPackage={prefs.iconPackPackage}
                            overrideDrawable={prefs.iconOverrides[app.key]}
                            color={
                              prefs.iconAutoRecolorAccent
                                ? 'var(--aether-accent)'
                                : 'var(--aether-on-surface-variant)'
                            }
                          />
                        </span>
                      )}
                      {showLabel && (
                        <span
                          className="text-[19px] font-normal tracking-[-0.015em] truncate"
                          style={{ color: 'var(--aether-on-surface)' }}
                        >
                          {label}
                        </span>
                      )}
                      {prefs.notificationDotsEnabled && unread > 0 && (
                        <span
                          className="w-1.5 h-1.5 rounded-full shrink-0"
                          style={{ backgroundColor: 'var(--aether-accent)' }}
                        />
                      )}
                    </button>

                    <button
                      type="button"
                      aria-label={`More options for ${label}`}
                      onClick={() => openAppContext(app)}
                      className="w-8 h-8 flex items-center justify-center rounded-md opacity-40 hover:opacity-100 transition-opacity cursor-pointer shrink-0"
                      style={{ color: 'var(--aether-on-surface-variant)' }}
                    >
                      <MoreHorizontal size={15} />
                    </button>
                  </li>
                );
              })}

              {/* Primary Folder Inline Row (Matches Reference) */}
              {primaryFolder && (
                <li
                  className="aether-row-stagger flex items-center justify-between min-h-[54px]"
                  style={{ animationDelay: `${visibleApps.length * 18}ms` }}
                >
                  <button
                    type="button"
                    onClick={() => setOpenFolderId(primaryFolder.id)}
                    className="flex-1 flex items-center gap-4 text-left py-2 aether-app-row cursor-pointer"
                  >
                    {showIcon && (
                      <span className="w-6 flex items-center justify-center shrink-0">
                        <Folder
                          size={19}
                          strokeWidth={1.6}
                          style={{ color: 'var(--aether-on-surface-variant)' }}
                        />
                      </span>
                    )}
                    <span
                      className="text-[19px] font-normal tracking-[-0.015em]"
                      style={{ color: 'var(--aether-on-surface-variant)' }}
                    >
                      {primaryFolder.title}
                    </span>
                    <span
                      className="text-[11px] font-aether-mono ml-auto pr-2"
                      style={{ color: 'var(--aether-on-surface-disabled)' }}
                    >
                      {primaryFolder.itemKeys.length} apps
                    </span>
                  </button>
                </li>
              )}
            </ul>
          )}
        </main>

        {/* Minimal Footer (Reference Exact) */}
        <footer className="shrink-0 flex flex-col gap-3">
          <div
            className="flex items-center justify-between text-[12px]"
            style={{ color: 'var(--aether-on-surface-variant)' }}
          >
            <button
              type="button"
              onClick={() => setScreen('drawer')}
              className="flex items-center gap-1.5 hover:opacity-100 transition-opacity cursor-pointer"
              style={{ color: 'var(--aether-on-surface-variant)' }}
            >
              <ChevronUp size={14} strokeWidth={1.75} />
              <span>Apps</span>
            </button>

            <div className="flex items-center gap-5">
              <button
                type="button"
                onClick={() => setScreen('widgets')}
                className="hover:opacity-100 transition-opacity cursor-pointer"
                style={{ color: 'var(--aether-on-surface-variant)' }}
              >
                Widgets
              </button>
              <button
                type="button"
                onClick={() => openSettingsAt('HUB')}
                className="hover:opacity-100 transition-opacity cursor-pointer"
                style={{ color: 'var(--aether-on-surface-variant)' }}
              >
                Settings
              </button>
            </div>
          </div>

          <div
            className="w-24 h-1 rounded-full mx-auto"
            style={{ backgroundColor: 'var(--aether-border-bright)' }}
          />
        </footer>
      </div>

      {openFolder && (
        <FolderBottomSheet
          folder={openFolder}
          onClose={() => setOpenFolderId(null)}
        />
      )}
    </div>
  );
};
