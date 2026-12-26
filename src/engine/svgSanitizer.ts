/**
 * Lightweight pure helpers for SVG normalization/sanitization,
 * ZIP icon asset discovery, and typography metric clamping.
 * Zero DOM dependencies so it can be unit-tested cleanly with node:test.
 */

export const CANONICAL_ICON_KEYS = [
  'Sparkles',
  'MessageSquare',
  'Phone',
  'Globe',
  'Camera',
  'Mail',
  'Image',
  'FolderOpen',
  'Folder',
  'Calendar',
  'Clock',
  'Users',
  'HardDrive',
  'Compass',
  'MapPin',
  'Music',
  'FileText',
  'Headphones',
  'Shield',
  'SlidersHorizontal',
  'Terminal',
  'Languages',
  'Lock',
  'CloudSun',
  'Play',
  'Search',
  'Settings',
  'Home',
  'Bell',
  'Battery',
  'Wifi',
  'Bookmark',
  'Star',
  'Heart',
  'Download',
  'Zap',
] as const;

export type CanonicalIconKey = (typeof CANONICAL_ICON_KEYS)[number];

const ALIAS_MAP: Record<string, CanonicalIconKey> = {
  sparkle: 'Sparkles',
  sparkles: 'Sparkles',
  stars: 'Sparkles',
  autofix: 'Sparkles',
  message: 'MessageSquare',
  messages: 'MessageSquare',
  messagesquare: 'MessageSquare',
  chat: 'MessageSquare',
  chatbubble: 'MessageSquare',
  call: 'Phone',
  phone: 'Phone',
  telephone: 'Phone',
  globe: 'Globe',
  world: 'Globe',
  web: 'Globe',
  browser: 'Globe',
  camera: 'Camera',
  mail: 'Mail',
  email: 'Mail',
  envelope: 'Mail',
  gmail: 'Mail',
  image: 'Image',
  photo: 'Image',
  photos: 'Image',
  gallery: 'Image',
  folderopen: 'FolderOpen',
  folder: 'Folder',
  files: 'FolderOpen',
  calendar: 'Calendar',
  clock: 'Clock',
  time: 'Clock',
  users: 'Users',
  people: 'Users',
  contacts: 'Users',
  group: 'Users',
  harddrive: 'HardDrive',
  harddisk: 'HardDrive',
  hdd: 'HardDrive',
  drive: 'HardDrive',
  server: 'HardDrive',
  compass: 'Compass',
  mappin: 'MapPin',
  mapmarker: 'MapPin',
  location: 'MapPin',
  maps: 'MapPin',
  music: 'Music',
  audio: 'Music',
  filetext: 'FileText',
  document: 'FileText',
  notes: 'FileText',
  page: 'FileText',
  headphones: 'Headphones',
  headset: 'Headphones',
  podcasts: 'Headphones',
  shield: 'Shield',
  security: 'Shield',
  sliders: 'SlidersHorizontal',
  slidershorizontal: 'SlidersHorizontal',
  options: 'SlidersHorizontal',
  tune: 'SlidersHorizontal',
  terminal: 'Terminal',
  console: 'Terminal',
  commandline: 'Terminal',
  languages: 'Languages',
  language: 'Languages',
  translate: 'Languages',
  lock: 'Lock',
  vault: 'Lock',
  cloudsun: 'CloudSun',
  weather: 'CloudSun',
  sun: 'CloudSun',
  play: 'Play',
  youtube: 'Play',
  video: 'Play',
  search: 'Search',
  magnify: 'Search',
  magnifyingglass: 'Search',
  settings: 'Settings',
  gear: 'Settings',
  cog: 'Settings',
  home: 'Home',
  house: 'Home',
  bell: 'Bell',
  notification: 'Bell',
  alert: 'Bell',
  battery: 'Battery',
  batterycharging: 'Battery',
  wifi: 'Wifi',
  bookmark: 'Bookmark',
  star: 'Star',
  heart: 'Heart',
  download: 'Download',
  zap: 'Zap',
  bolt: 'Zap',
  flash: 'Zap',
  lightning: 'Zap',
};

/**
 * Normalizes raw SVG markup by removing active/dangerous constructs and
 * converting solid monochrome fills/strokes to currentColor when requested.
 */
export function sanitizeSvgMarkup(raw: string, recolorMonochrome = true): string | null {
  if (!raw || typeof raw !== 'string') return null;
  const trimmed = raw.trim();
  if (!/<svg[\s>]/i.test(trimmed) || !/<\/svg>/i.test(trimmed)) return null;

  let clean = trimmed
    .replace(/<!--[\s\S]*?-->/g, '')
    .replace(/<\?xml[\s\S]*?\?>/gi, '')
    .replace(/<!DOCTYPE[\s\S]*?>/gi, '')
    .replace(/<script[\s\S]*?<\/script>/gi, '')
    .replace(/<foreignObject[\s\S]*?<\/foreignObject>/gi, '')
    .replace(/\son[a-z]+\s*=\s*(?:"[^"]*"|'[^']*'|[^\s>]+)/gi, '')
    .replace(/(?:xlink:)?href\s*=\s*(?:"\s*javascript:[^"]*"|'\s*javascript:[^']*')/gi, '')
    .replace(/<image\b[^>]*>/gi, '')
    .replace(/<svg\b([^>]*)>/i, (_m, attrs: string) => {
      const stripped = attrs
        .replace(/\s(?:width|height)\s*=\s*(?:"[^"]*"|'[^']*')/gi, '')
        .trim();
      return `<svg ${stripped}>`;
    });

  if (recolorMonochrome) {
    // Recolor explicit black/dark monochrome fills & strokes to currentColor, preserving "none"
    clean = clean
      .replace(
        /\b(stroke|fill)\s*=\s*"(#000000|#000|#111111|#18181b|black|currentcolor)"/gi,
        '$1="currentColor"',
      )
      .replace(
        /\b(stroke|fill)\s*=\s*'(#000000|#000|#111111|#18181b|black|currentcolor)'/gi,
        '$1="currentColor"',
      );
  }

  return clean.replace(/\s+/g, ' ').replace(/> </g, '><').trim();
}

/**
 * Matches an arbitrary filename inside a .zip icon pack to a canonical launcher icon key.
 */
export function matchIconFileName(filePath: string): {
  key: string;
  canonicalKey: CanonicalIconKey | null;
  format: 'svg' | 'png';
} | null {
  const normalizedPath = filePath.replace(/\\/g, '/');
  if (normalizedPath.includes('__MACOSX/') || normalizedPath.endsWith('/')) return null;

  const base = normalizedPath.split('/').pop() ?? '';
  const match = base.match(/^(.+)\.(svg|png)$/i);
  if (!match) return null;

  const rawStem = match[1].trim();
  const format = match[2].toLowerCase() as 'svg' | 'png';
  const cleaned = rawStem
    .toLowerCase()
    .replace(/-(outline|line|regular|filled|solid|24|20|16)$/g, '')
    .replace(/[^a-z0-9]/g, '');

  const canonical = ALIAS_MAP[cleaned] ?? null;
  return {
    key: canonical ?? rawStem,
    canonicalKey: canonical,
    format,
  };
}

/**
 * Selects SVG first when available, otherwise falls back to PNG data URL.
 */
export function resolveIconAsset(
  svgIcons: Record<string, string> | undefined,
  pngIcons: Record<string, string> | undefined,
  requestedKey: string,
): { kind: 'svg'; data: string } | { kind: 'png'; data: string } | null {
  const lower = requestedKey.toLowerCase();
  if (svgIcons) {
    if (svgIcons[requestedKey]) return { kind: 'svg', data: svgIcons[requestedKey] };
    const found = Object.keys(svgIcons).find((k) => k.toLowerCase() === lower);
    if (found) return { kind: 'svg', data: svgIcons[found] };
  }
  if (pngIcons) {
    if (pngIcons[requestedKey]) return { kind: 'png', data: pngIcons[requestedKey] };
    const found = Object.keys(pngIcons).find((k) => k.toLowerCase() === lower);
    if (found) return { kind: 'png', data: pngIcons[found] };
  }
  return null;
}

/**
 * Clamps typography engine metrics safely for ThemeSynchronizer.
 */
export function clampTypographyMetrics(metrics: {
  letterSpacingEm?: number;
  lineHeight?: number;
  fontScale?: number;
}): {
  letterSpacingEm: number;
  lineHeight: number;
  fontScale: number;
} {
  const ls = Number.isFinite(metrics.letterSpacingEm)
    ? Math.max(-0.08, Math.min(0.16, metrics.letterSpacingEm!))
    : 0;
  const lh = Number.isFinite(metrics.lineHeight)
    ? Math.max(1.1, Math.min(1.9, metrics.lineHeight!))
    : 1.45;
  const sc = Number.isFinite(metrics.fontScale)
    ? Math.max(0.85, Math.min(1.25, metrics.fontScale!))
    : 1.0;
  return {
    letterSpacingEm: Number(ls.toFixed(3)),
    lineHeight: Number(lh.toFixed(2)),
    fontScale: Number(sc.toFixed(2)),
  };
}
