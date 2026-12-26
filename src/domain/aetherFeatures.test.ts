import assert from 'node:assert/strict';
import test from 'node:test';
import {
  cycleHomeDisplayMode,
  DEFAULT_PROFILES,
  parseQuickCommand,
  resolveAetherNow,
} from './aetherFeatures';

test('cycleHomeDisplayMode cycles HYBRID -> ICON -> TYPOGRAPHY -> HYBRID', () => {
  assert.equal(cycleHomeDisplayMode('HYBRID'), 'ICON');
  assert.equal(cycleHomeDisplayMode('ICON'), 'TYPOGRAPHY');
  assert.equal(cycleHomeDisplayMode('TYPOGRAPHY'), 'HYBRID');
});

test('resolveAetherNow hides slot completely in IDLE state', () => {
  const res = resolveAetherNow({
    mode: 'IDLE',
    batteryPercent: 80,
    batteryCharging: false,
    focusTimerActive: false,
    focusRemainingSeconds: 1500,
    mediaPlaying: false,
  });
  assert.equal(res.hidden, true);
  assert.equal(res.primaryText, '');
});

test('resolveAetherNow prioritizes active focus timer in AUTO mode', () => {
  const res = resolveAetherNow({
    mode: 'AUTO',
    batteryPercent: 88,
    batteryCharging: false,
    focusTimerActive: true,
    focusRemainingSeconds: 125,
    mediaPlaying: true,
  });
  assert.equal(res.state, 'WORKING');
  assert.equal(res.hidden, false);
  assert.match(res.primaryText, /02:05/);
});

test('resolveAetherNow surfaces low battery alert in AUTO mode when <= 20%', () => {
  const res = resolveAetherNow({
    mode: 'AUTO',
    batteryPercent: 14,
    batteryCharging: false,
    focusTimerActive: false,
    focusRemainingSeconds: 0,
    mediaPlaying: false,
  });
  assert.equal(res.state, 'BATTERY');
  assert.match(res.primaryText, /14%/);
});

test('resolveAetherNow exposes media controls in MEDIA mode', () => {
  const res = resolveAetherNow({
    mode: 'MEDIA',
    batteryPercent: 88,
    batteryCharging: false,
    focusTimerActive: false,
    focusRemainingSeconds: 0,
    mediaPlaying: true,
  });
  assert.equal(res.showMediaControls, true);
  assert.equal(res.hidden, false);
});

test('parseQuickCommand recognizes focus, profile, vault, and theme commands', () => {
  assert.deepEqual(parseQuickCommand('focus 45')?.kind, 'focus');
  assert.equal(parseQuickCommand('focus 45')?.payload, '45');
  assert.equal(parseQuickCommand('work')?.payload, 'work');
  assert.equal(parseQuickCommand('sleep')?.payload, 'sleep');
  assert.equal(parseQuickCommand('vault')?.kind, 'vault');
  assert.equal(parseQuickCommand('light')?.payload, 'off');
  assert.equal(parseQuickCommand('oled on')?.payload, 'on');
  assert.equal(parseQuickCommand('not a command'), null);
});

test('DEFAULT_PROFILES provides Home, Work, Sleep, and Travel profiles', () => {
  const ids = DEFAULT_PROFILES.map((p) => p.id);
  assert.deepEqual(ids, ['home', 'work', 'sleep', 'travel']);
  const sleep = DEFAULT_PROFILES.find((p) => p.id === 'sleep')!;
  assert.equal(sleep.monochrome, true);
  assert.equal(sleep.aetherNowMode, 'IDLE');
});
