import { type AppEntry, type AppUsageStat, type HomeWidgetInstance } from '../models/types';

export interface HighlightSegment {
  text: string;
  matched: boolean;
}

/**
 * Splits display text into highlighted/unhighlighted segments for search matches.
 * Uses direct case-insensitive substring fallback if fuzzy indices are empty.
 */
export function getHighlightSegments(
  label: string,
  query: string,
  matchIndices: number[] = [],
): HighlightSegment[] {
  if (!label) return [];
  if (matchIndices.length > 0 && matchIndices.every((i) => i >= 0 && i < label.length)) {
    const indexSet = new Set(matchIndices);
    const segments: HighlightSegment[] = [];
    for (let i = 0; i < label.length; i++) {
      const matched = indexSet.has(i);
      const last = segments[segments.length - 1];
      if (last && last.matched === matched) {
        last.text += label[i];
      } else {
        segments.push({ text: label[i], matched });
      }
    }
    return segments;
  }

  const trimmed = query.trim();
  if (!trimmed) return [{ text: label, matched: false }];
  const idx = label.toLowerCase().indexOf(trimmed.toLowerCase());
  if (idx < 0) return [{ text: label, matched: false }];

  const segments: HighlightSegment[] = [];
  if (idx > 0) segments.push({ text: label.slice(0, idx), matched: false });
  segments.push({ text: label.slice(idx, idx + trimmed.length), matched: true });
  if (idx + trimmed.length < label.length) {
    segments.push({ text: label.slice(idx + trimmed.length), matched: false });
  }
  return segments;
}

/**
 * Computes genuinely frequently used apps from recorded launch stats (zero fabricated data).
 */
export function computeFrequentlyUsedApps(
  apps: AppEntry[],
  usageStats: Record<string, AppUsageStat>,
  limit = 6,
): Array<{ app: AppEntry; launchCount: number; lastLaunchedMs: number }> {
  return apps
    .filter((a) => !a.isHidden && (usageStats[a.key]?.launchCount ?? 0) > 0)
    .map((app) => ({
      app,
      launchCount: usageStats[app.key].launchCount,
      lastLaunchedMs: usageStats[app.key].lastLaunchedMs,
    }))
    .sort((a, b) => {
      if (b.launchCount !== a.launchCount) return b.launchCount - a.launchCount;
      return b.lastLaunchedMs - a.lastLaunchedMs;
    })
    .slice(0, limit);
}

/**
 * Reorders home widgets cleanly and normalizes sequential order values.
 */
export function reorderWidgets(
  widgets: HomeWidgetInstance[],
  widgetId: string,
  delta: number,
): HomeWidgetInstance[] {
  const sorted = [...widgets].sort((a, b) => a.order - b.order);
  const idx = sorted.findIndex((w) => w.id === widgetId);
  if (idx < 0) return sorted;
  const targetIdx = idx + delta;
  if (targetIdx < 0 || targetIdx >= sorted.length) return sorted;
  const [moved] = sorted.splice(idx, 1);
  sorted.splice(targetIdx, 0, moved);
  return sorted.map((w, i) => ({ ...w, order: i }));
}
