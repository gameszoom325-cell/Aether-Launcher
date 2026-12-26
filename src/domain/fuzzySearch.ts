import { type AppEntry, type AppUsageStat, type SearchResultItem, getDisplayLabel } from '../models/types';
import { evaluateQuickCalc } from './quickCalc';
import { normalizeText, tokenizeText } from './textNormalizer';

export interface IndexedApp {
  app: AppEntry;
  normalizedLabel: string;
  tokens: string[];
  initials: string;
}

export function buildSearchIndex(apps: AppEntry[]): IndexedApp[] {
  return apps.map((app) => {
    const label = getDisplayLabel(app);
    const normalizedLabel = normalizeText(label);
    const tokens = tokenizeText(label);
    const initials = tokens.map((t) => t[0]).join('');
    return { app, normalizedLabel, tokens, initials };
  });
}

/**
 * Offline KISS-inspired fuzzy search & ranking engine.
 * Port of core/domain FuzzySearchEngine.kt.
 */
export function searchIndexedApps(
  query: string,
  index: IndexedApp[],
  usageStats: Record<string, AppUsageStat> = {},
  includeHidden = false,
  maxResults = 24,
  useUsageBoost = true,
): SearchResultItem[] {
  const raw = query.trim();
  if (!raw) return [];

  const results: SearchResultItem[] = [];

  const calc = evaluateQuickCalc(raw);
  if (calc !== null) {
    results.push({
      kind: 'calc',
      stableKey: `calc:${raw}`,
      score: 10_000,
      expression: raw,
      formattedResult: calc,
    });
  }

  const normalizedQuery = normalizeText(raw);
  if (!normalizedQuery) return results;

  const now = Date.now();
  const matches: Array<{
    match: Extract<SearchResultItem, { kind: 'app' }>;
    sortKey: string;
  }> = [];

  for (const item of index) {
    if (!includeHidden && item.app.isHidden) continue;
    const scored = scoreApp(normalizedQuery, item);
    if (!scored) continue;
    const boost = useUsageBoost ? computeUsageBoost(usageStats[item.app.key], now) : 0;
    matches.push({
      match: {
        kind: 'app',
        stableKey: `app:${item.app.key}`,
        app: item.app,
        score: scored.score + boost,
        matchIndices: scored.indices,
      },
      sortKey: item.normalizedLabel,
    });
  }

  matches.sort((a, b) => {
    if (b.match.score !== a.match.score) return b.match.score - a.match.score;
    return a.sortKey.localeCompare(b.sortKey);
  });

  const limit = Math.min(matches.length, maxResults);
  for (let i = 0; i < limit; i++) {
    results.push(matches[i].match);
  }

  return results;
}

function scoreApp(
  query: string,
  item: IndexedApp,
): { score: number; indices: number[] } | null {
  const label = item.normalizedLabel;
  if (!label) return null;

  // 1. Exact match
  if (label === query) {
    return { score: 1000, indices: Array.from({ length: query.length }, (_, i) => i) };
  }

  // 2. Direct prefix ("chr" -> "chrome")
  if (label.startsWith(query)) {
    const lengthBonus = clamp(40 - (label.length - query.length), 0, 40);
    return { score: 800 + lengthBonus, indices: Array.from({ length: query.length }, (_, i) => i) };
  }

  // 3. Token prefix ("foc" -> "firefox focus")
  for (const token of item.tokens) {
    if (token.startsWith(query)) {
      const idx = label.indexOf(token);
      const indices = idx >= 0 ? Array.from({ length: query.length }, (_, i) => idx + i) : [];
      const bonus = clamp(20 - (token.length - query.length), 0, 20);
      return { score: 650 + bonus, indices };
    }
  }

  // 4. Substring match
  const subIdx = label.indexOf(query);
  if (subIdx >= 0) {
    const bonus = clamp(30 - subIdx, 0, 30);
    return { score: 500 + bonus, indices: Array.from({ length: query.length }, (_, i) => subIdx + i) };
  }

  // 5. Acronym / initials match ("pm" -> "Proton Mail")
  if (query.length >= 2 && item.initials.startsWith(query)) {
    return { score: 450, indices: [] };
  }

  // 6. Ordered subsequence match ("ff" -> "Firefox", "cmr" -> "Camera")
  const subseq = subsequenceMatch(query, label);
  if (subseq) {
    const span = subseq[subseq.length - 1] - subseq[0] - query.length;
    const compactness = clamp(60 - span * 4, 0, 60);
    return { score: 300 + compactness, indices: subseq };
  }

  // 7. Bounded Damerau-Levenshtein typo tolerance ("camra" -> "camera")
  if (query.length >= 3) {
    const maxDist = query.length <= 4 ? 1 : 2;
    let bestDist = maxDist + 1;
    for (const token of item.tokens) {
      if (Math.abs(token.length - query.length) > maxDist) continue;
      const d = boundedDamerauLevenshtein(query, token, maxDist);
      if (d < bestDist) bestDist = d;
    }
    if (bestDist <= maxDist) {
      return { score: 260 - bestDist * 50, indices: [] };
    }
  }

  return null;
}

function subsequenceMatch(query: string, target: string): number[] | null {
  if (query.length > target.length) return null;
  const indices: number[] = [];
  let qi = 0;
  for (let ti = 0; ti < target.length; ti++) {
    if (target[ti] === query[qi]) {
      indices.push(ti);
      qi++;
      if (qi === query.length) return indices;
    }
  }
  return null;
}

function boundedDamerauLevenshtein(a: string, b: string, maxDist: number): number {
  const n = a.length;
  const m = b.length;
  if (Math.abs(n - m) > maxDist) return maxDist + 1;
  let prevPrev = new Array<number>(m + 1).fill(0);
  let prev = Array.from({ length: m + 1 }, (_, j) => j);
  let curr = new Array<number>(m + 1).fill(0);

  for (let i = 1; i <= n; i++) {
    curr[0] = i;
    let rowMin = i;
    const ai = a[i - 1];
    for (let j = 1; j <= m; j++) {
      const bj = b[j - 1];
      const cost = ai === bj ? 0 : 1;
      let v = Math.min(prev[j] + 1, curr[j - 1] + 1, prev[j - 1] + cost);
      if (i > 1 && j > 1 && ai === b[j - 2] && a[i - 2] === bj) {
        v = Math.min(v, prevPrev[j - 2] + 1);
      }
      curr[j] = v;
      if (v < rowMin) rowMin = v;
    }
    if (rowMin > maxDist) return maxDist + 1;
    const tmp = prevPrev;
    prevPrev = prev;
    prev = curr;
    curr = tmp;
  }
  return prev[m];
}

function computeUsageBoost(stat: AppUsageStat | undefined, nowMs: number): number {
  if (!stat || stat.launchCount <= 0) return 0;
  const freqBoost = Math.min(stat.launchCount * 4, 60);
  const ageHours = Math.max(0, nowMs - stat.lastLaunchedMs) / 3_600_000;
  let recencyBoost = 0;
  if (ageHours < 6) recencyBoost = 40;
  else if (ageHours < 24) recencyBoost = 28;
  else if (ageHours < 24 * 7) recencyBoost = 16;
  else if (ageHours < 24 * 30) recencyBoost = 8;
  return freqBoost + recencyBoost;
}

function clamp(value: number, min: number, max: number): number {
  return Math.max(min, Math.min(max, value));
}
