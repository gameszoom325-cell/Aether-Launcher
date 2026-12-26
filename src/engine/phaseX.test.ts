import test from 'node:test';
import assert from 'node:assert/strict';
import {
  CANONICAL_ICON_KEYS,
  clampTypographyMetrics,
  matchIconFileName,
  resolveIconAsset,
  sanitizeSvgMarkup,
} from './svgSanitizer';
import { LruCache } from './assetCache';

test('sanitizeSvgMarkup strips scripts/handlers and recolors monochrome fills to currentColor', () => {
  const dirty =
    '<svg xmlns="http://www.w3.org/2000/svg" width="24" height="24" viewBox="0 0 24 24" onclick="alert(1)"><script>evil()</script><path fill="#000000" stroke="black" d="M1 1h22"/></svg>';
  const clean = sanitizeSvgMarkup(dirty, true);
  assert.ok(clean);
  assert.equal(clean.includes('<script'), false);
  assert.equal(clean.includes('onclick'), false);
  assert.equal(clean.includes('width="24"'), false);
  assert.equal(clean.includes('fill="currentColor"'), true);
  assert.equal(clean.includes('stroke="currentColor"'), true);
  assert.equal(sanitizeSvgMarkup('<div>not svg</div>'), null);
});

test('matchIconFileName discovers SVG/PNG entries and maps aliases to canonical keys', () => {
  assert.equal(matchIconFileName('__MACOSX/._phone.svg'), null);
  assert.equal(matchIconFileName('icons/camera-outline.svg')?.canonicalKey, 'Camera');
  assert.equal(matchIconFileName('icons/gear.png')?.canonicalKey, 'Settings');
  assert.equal(matchIconFileName('icons/gear.png')?.format, 'png');
  assert.equal(matchIconFileName('icons/my-custom.svg')?.key, 'my-custom');
  assert.equal(CANONICAL_ICON_KEYS.length, 36);
});

test('resolveIconAsset prefers SVG and falls back to PNG', () => {
  const svg = { Phone: '<svg viewBox="0 0 24 24"><path d="M0 0"/></svg>' };
  const png = { Phone: 'data:image/png;base64,AAA', Mail: 'data:image/png;base64,BBB' };
  assert.equal(resolveIconAsset(svg, png, 'Phone')?.kind, 'svg');
  assert.equal(resolveIconAsset(svg, png, 'mail')?.kind, 'png');
  assert.equal(resolveIconAsset(svg, png, 'Missing'), null);
});

test('clampTypographyMetrics enforces safe ranges', () => {
  assert.deepEqual(
    clampTypographyMetrics({ letterSpacingEm: 1.5, lineHeight: 0.4, fontScale: 3.0 }),
    { letterSpacingEm: 0.16, lineHeight: 1.1, fontScale: 1.25 },
  );
  assert.deepEqual(
    clampTypographyMetrics({ letterSpacingEm: -0.02, lineHeight: 1.5, fontScale: 1.05 }),
    { letterSpacingEm: -0.02, lineHeight: 1.5, fontScale: 1.05 },
  );
});

test('LruCache evicts least recently used entry when exceeding capacity', () => {
  const cache = new LruCache<number>(2);
  cache.set('a', 1);
  cache.set('b', 2);
  // Touch 'a' so 'b' becomes LRU
  assert.equal(cache.get('a'), 1);
  cache.set('c', 3);
  assert.equal(cache.has('b'), false);
  assert.equal(cache.has('a'), true);
  assert.equal(cache.has('c'), true);
  assert.equal(cache.size, 2);
});
