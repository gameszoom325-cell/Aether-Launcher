import { useEffect, useState } from 'react';
import { msUntilNextMinute } from '../domain/clockSchedule';

/**
 * Battery-friendly clock hook that aligns updates strictly to the next minute boundary
 * (no 1-second polling loop) and resyncs when the tab returns to visibility.
 */
export function useMinuteClock(): Date {
  const [now, setNow] = useState<Date>(() => new Date());

  useEffect(() => {
    let timerId: number | null = null;

    const schedule = () => {
      const current = new Date();
      setNow(current);
      const delay = Math.max(1000, msUntilNextMinute(current.getTime()));
      timerId = window.setTimeout(schedule, delay);
    };

    const onVisibility = () => {
      if (document.visibilityState === 'visible') {
        if (timerId !== null) window.clearTimeout(timerId);
        schedule();
      }
    };

    schedule();
    document.addEventListener('visibilitychange', onVisibility);
    return () => {
      if (timerId !== null) window.clearTimeout(timerId);
      document.removeEventListener('visibilitychange', onVisibility);
    };
  }, []);

  return now;
}
