import React, { useEffect, useState } from 'react';
import { type HomeClockStyle, type HomeDateFormat } from '../models/types';
import { formatClockParts, msUntilNextMinute } from '../domain/clockSchedule';

interface ClockDisplayProps {
  now: Date;
  styleOption: HomeClockStyle;
  clockScale: number;
  dateFormat: HomeDateFormat;
  use24Hour?: boolean;
  primaryColor: string;
  secondaryColor: string;
  accentColor: string;
  animationsEnabled: boolean;
  textShadowEnabled: boolean;
  isDarkBackdrop: boolean;
  previewDateText?: string;
}

/**
 * Battery-friendly minute-aligned wall clock hook.
 * Pauses scheduling while the tab is hidden and syncs immediately on return.
 */
export function useMinuteAlignedClock(): Date {
  const [now, setNow] = useState(() => new Date());

  useEffect(() => {
    let timeoutId: number | undefined;

    const scheduleNext = () => {
      if (timeoutId !== undefined) window.clearTimeout(timeoutId);
      if (document.visibilityState !== 'visible') return;
      const delay = msUntilNextMinute(Date.now());
      timeoutId = window.setTimeout(() => {
        setNow(new Date());
        scheduleNext();
      }, delay);
    };

    const handleVisibility = () => {
      if (document.visibilityState === 'visible') {
        setNow(new Date());
        scheduleNext();
      } else if (timeoutId !== undefined) {
        window.clearTimeout(timeoutId);
        timeoutId = undefined;
      }
    };

    scheduleNext();
    document.addEventListener('visibilitychange', handleVisibility);
    return () => {
      if (timeoutId !== undefined) window.clearTimeout(timeoutId);
      document.removeEventListener('visibilitychange', handleVisibility);
    };
  }, []);

  return now;
}

export function formatDateByPreference(date: Date, fmt: HomeDateFormat): string {
  if (fmt === 'HIDDEN') return '';
  if (fmt === 'SHORT_UPPER') {
    const weekday = date.toLocaleDateString(undefined, { weekday: 'short' });
    const month = date.toLocaleDateString(undefined, { month: 'short' });
    return `${weekday} · ${month} ${date.getDate()}`.toUpperCase();
  }
  if (fmt === 'FULL') {
    return date
      .toLocaleDateString(undefined, { weekday: 'long', month: 'long', day: 'numeric' })
      .toUpperCase();
  }
  const dd = String(date.getDate()).padStart(2, '0');
  const mm = String(date.getMonth() + 1).padStart(2, '0');
  return `${dd}/${mm}/${date.getFullYear()}`;
}

/**
 * Hero Aurora clock display supporting Inline (Digital), Stacked, Minimal, and Large Typography styles
 * with 12-hour / 24-hour format support and custom launcher font integration.
 */
export const ClockDisplay: React.FC<ClockDisplayProps> = ({
  now,
  styleOption,
  clockScale,
  dateFormat,
  use24Hour = true,
  primaryColor,
  secondaryColor,
  animationsEnabled,
  previewDateText,
}) => {
  const safeScale = Math.max(0.45, Math.min(1.4, clockScale));
  const { hoursText, minutesText, meridiem } = formatClockParts(now, use24Hour);
  const dateText = previewDateText ?? formatDateByPreference(now, dateFormat);

  const fontSize =
    styleOption === 'LARGE'
      ? Math.round(84 * safeScale)
      : styleOption === 'STACKED'
        ? Math.round(70 * safeScale)
        : styleOption === 'MINIMAL'
          ? Math.round(40 * safeScale)
          : Math.round(60 * safeScale);

  const lineHeight =
    styleOption === 'LARGE'
      ? 0.92
      : styleOption === 'STACKED'
        ? 0.94
        : styleOption === 'MINIMAL'
          ? 1.05
          : 0.98;

  return (
    <div className="flex flex-col select-none">
      {styleOption === 'STACKED' ? (
        <div
          className="font-aether-display font-medium tabular-nums"
          style={{
            fontSize,
            lineHeight,
            letterSpacing: `${(-2.8 * safeScale).toFixed(1)}px`,
          }}
        >
          <div key={`h-${hoursText}`} className={animationsEnabled ? 'aether-digit-in' : ''} style={{ color: primaryColor }}>
            {hoursText}
          </div>
          <div className="flex items-baseline gap-2">
            <span key={`m-${minutesText}`} className={animationsEnabled ? 'aether-digit-in' : ''} style={{ color: secondaryColor }}>
              {minutesText}
            </span>
            {meridiem && (
              <span
                className="font-aether-mono font-medium tracking-[0.12em]"
                style={{ fontSize: Math.max(11, Math.round(13 * safeScale)), color: secondaryColor }}
              >
                {meridiem}
              </span>
            )}
          </div>
        </div>
      ) : (
        <div
          className="font-aether-display tabular-nums flex items-baseline"
          style={{
            fontSize,
            lineHeight,
            fontWeight: styleOption === 'LARGE' ? 600 : 500,
            letterSpacing:
              styleOption === 'MINIMAL'
                ? `${(-1.4 * safeScale).toFixed(1)}px`
                : styleOption === 'LARGE'
                  ? `${(-3.4 * safeScale).toFixed(1)}px`
                  : `${(-2.2 * safeScale).toFixed(1)}px`,
          }}
        >
          <span key={`h-${hoursText}`} className={animationsEnabled ? 'aether-digit-in' : ''} style={{ color: primaryColor }}>
            {hoursText}
          </span>
          <span
            className="inline-block"
            style={{
              color: secondaryColor,
              fontWeight: 400,
              fontSize: '0.84em',
              margin: '0 0.06em',
              transform: 'translateY(-0.15em)',
              opacity: 0.58,
            }}
          >
            :
          </span>
          <span key={`m-${minutesText}`} className={animationsEnabled ? 'aether-digit-in' : ''} style={{ color: primaryColor }}>
            {minutesText}
          </span>
          {meridiem && (
            <span
              className="font-aether-mono font-medium tracking-[0.12em] ml-2"
              style={{
                fontSize: Math.max(11, Math.round(13 * safeScale)),
                color: secondaryColor,
              }}
            >
              {meridiem}
            </span>
          )}
        </div>
      )}

      {dateFormat !== 'HIDDEN' && dateText && (
        <span
          className="font-aether-mono font-medium"
          style={{
            marginTop: styleOption === 'MINIMAL' ? 4 : 8,
            fontSize: 11,
            letterSpacing: '0.14em',
            color: secondaryColor,
          }}
        >
          {dateText}
        </span>
      )}
    </div>
  );
};
