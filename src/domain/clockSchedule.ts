/**
 * Pure clock formatting and battery-friendly minute-aligned scheduling helpers.
 */

export interface ClockParts {
  hoursText: string;
  minutesText: string;
  meridiem: 'AM' | 'PM' | null;
}

export function formatClockParts(date: Date, use24Hour: boolean): ClockParts {
  const rawHours = date.getHours();
  const minutesText = String(date.getMinutes()).padStart(2, '0');
  if (use24Hour) {
    return {
      hoursText: String(rawHours).padStart(2, '0'),
      minutesText,
      meridiem: null,
    };
  }
  const meridiem: 'AM' | 'PM' = rawHours >= 12 ? 'PM' : 'AM';
  const h12 = rawHours % 12 === 0 ? 12 : rawHours % 12;
  return {
    hoursText: String(h12).padStart(2, '0'),
    minutesText,
    meridiem,
  };
}

/**
 * Returns milliseconds remaining until the start of the next wall-clock minute (+50ms guard),
 * avoiding wasteful 1-second or 10-second polling loops.
 */
export function msUntilNextMinute(nowMs: number): number {
  const remainder = nowMs % 60_000;
  return Math.max(250, 60_000 - remainder + 50);
}
