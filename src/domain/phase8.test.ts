import test from 'node:test';
import assert from 'node:assert/strict';
import { formatClockParts, msUntilNextMinute } from './clockSchedule';
import {
  celsiusToFahrenheit,
  formatTemperature,
  formatUpdatedAgo,
  isWeatherCacheFresh,
  wmoCodeToCondition,
} from './weatherService';
import {
  computeFrequentlyUsedApps,
  getHighlightSegments,
  reorderWidgets,
} from './searchHighlight';
import { type AppEntry, type HomeWidgetInstance, type WeatherSnapshot } from '../models/types';

test('formatClockParts handles 24h and 12h formats accurately', () => {
  assert.deepEqual(formatClockParts(new Date(2026, 0, 1, 0, 5), true), {
    hoursText: '00',
    minutesText: '05',
    meridiem: null,
  });
  assert.deepEqual(formatClockParts(new Date(2026, 0, 1, 0, 5), false), {
    hoursText: '12',
    minutesText: '05',
    meridiem: 'AM',
  });
  assert.deepEqual(formatClockParts(new Date(2026, 0, 1, 15, 42), false), {
    hoursText: '03',
    minutesText: '42',
    meridiem: 'PM',
  });
});

test('msUntilNextMinute aligns to next minute boundary with guard buffer', () => {
  assert.equal(msUntilNextMinute(120_000), 60_050);
  assert.equal(msUntilNextMinute(120_000 + 45_000), 15_050);
  assert.equal(msUntilNextMinute(120_000 + 59_900), 250);
});

test('wmoCodeToCondition maps standard WMO codes', () => {
  assert.equal(wmoCodeToCondition(0, true).label, 'Clear sky');
  assert.equal(wmoCodeToCondition(0, false).label, 'Clear night');
  assert.equal(wmoCodeToCondition(63, true).icon, 'rain');
  assert.equal(wmoCodeToCondition(95, true).icon, 'storm');
  assert.equal(wmoCodeToCondition(999, true).label, 'Conditions unavailable');
});

test('weather temperature formatting and TTL caching', () => {
  assert.equal(Math.round(celsiusToFahrenheit(20)), 68);
  assert.equal(formatTemperature(20.4, 'C'), '20°C');
  assert.equal(formatTemperature(0, 'F'), '32°F');

  const loc = { name: 'Tokyo', latitude: 35.68, longitude: 139.76, source: 'MANUAL' as const };
  const snap: WeatherSnapshot = {
    location: loc,
    temperatureC: 18,
    apparentTemperatureC: 17,
    humidityPercent: 55,
    windKmh: 12,
    weatherCode: 1,
    isDay: true,
    fetchedAtMs: 1_000_000,
  };

  assert.equal(isWeatherCacheFresh(snap, loc, 1_000_000 + 10 * 60_000), true);
  assert.equal(isWeatherCacheFresh(snap, loc, 1_000_000 + 35 * 60_000), false);
  assert.equal(
    isWeatherCacheFresh(snap, { ...loc, latitude: 40.71 }, 1_000_000 + 1000),
    false,
  );
  assert.equal(formatUpdatedAgo(1_000_000, 1_000_000 + 20_000), 'Just now');
  assert.equal(formatUpdatedAgo(1_000_000, 1_000_000 + 7 * 60_000), '7m ago');
});

test('getHighlightSegments highlights fuzzy indices and falls back to substring', () => {
  assert.deepEqual(getHighlightSegments('Camera', 'cam', [0, 1, 2]), [
    { text: 'Cam', matched: true },
    { text: 'era', matched: false },
  ]);
  assert.deepEqual(getHighlightSegments('Proton Mail', 'mail', []), [
    { text: 'Proton ', matched: false },
    { text: 'Mail', matched: true },
  ]);
  assert.deepEqual(getHighlightSegments('Notes', 'xyz', []), [
    { text: 'Notes', matched: false },
  ]);
});

test('computeFrequentlyUsedApps ranks strictly by recorded launches and excludes hidden', () => {
  const mk = (key: string, isHidden = false): AppEntry => ({
    key,
    packageName: `app.${key}`,
    activityName: 'Main',
    userSerial: 0,
    label: key,
    normalizedLabel: key,
    customLabel: null,
    isPinnedHome: false,
    homeRank: -1,
    isPinnedDrawer: false,
    drawerRank: -1,
    isHidden,
    isWorkProfile: false,
    lastUpdatedMs: 0,
    iconName: 'Sparkles',
    accentHex: '#4F9EFF',
    category: 'Tools',
    description: '',
  });
  const apps = [mk('a'), mk('b'), mk('c', true), mk('d')];
  const stats = {
    a: { appKey: 'a', launchCount: 3, lastLaunchedMs: 100 },
    b: { appKey: 'b', launchCount: 5, lastLaunchedMs: 200 },
    c: { appKey: 'c', launchCount: 99, lastLaunchedMs: 999 },
  };
  const ranked = computeFrequentlyUsedApps(apps, stats, 4);
  assert.deepEqual(
    ranked.map((r) => r.app.key),
    ['b', 'a'],
  );
});

test('reorderWidgets swaps adjacent items and reindexes sequentially', () => {
  const widgets: HomeWidgetInstance[] = [
    { id: 'w1', type: 'CLOCK', size: 'REGULAR', span: 'FULL', order: 0, config: {} },
    { id: 'w2', type: 'WEATHER', size: 'REGULAR', span: 'FULL', order: 1, config: {} },
    { id: 'w3', type: 'CALENDAR', size: 'COMPACT', span: 'HALF', order: 2, config: {} },
  ];
  const moved = reorderWidgets(widgets, 'w2', -1);
  assert.deepEqual(
    moved.map((w) => [w.id, w.order]),
    [
      ['w2', 0],
      ['w1', 1],
      ['w3', 2],
    ],
  );
});
