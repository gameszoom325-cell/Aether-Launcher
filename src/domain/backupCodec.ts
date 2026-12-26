import {
  type AetherBackup,
  CURRENT_BACKUP_SCHEMA_VERSION,
  DEFAULT_PREFERENCES,
  MAX_BACKUP_BYTES,
  type LauncherPreferences,
} from '../models/types';

export type BackupDecodeResult =
  | { ok: true; backup: AetherBackup }
  | { ok: false; reason: string };

/**
 * Safe versioned JSON codec for Aether Launcher backups.
 * Port of core/domain BackupCodec.kt.
 */
export function encodeBackup(backup: AetherBackup): string {
  return JSON.stringify(backup, null, 2);
}

export function decodeBackup(rawJson: string): BackupDecodeResult {
  const bytes = new TextEncoder().encode(rawJson).length;
  if (bytes === 0) return { ok: false, reason: 'Backup file is empty.' };
  if (bytes > MAX_BACKUP_BYTES) {
    return { ok: false, reason: 'Backup exceeds maximum allowed size (2 MB).' };
  }

  let parsed: Record<string, unknown>;
  try {
    const val = JSON.parse(rawJson);
    if (!val || typeof val !== 'object' || Array.isArray(val)) {
      return { ok: false, reason: 'Invalid backup JSON: expected an object.' };
    }
    parsed = val as Record<string, unknown>;
  } catch (err) {
    return {
      ok: false,
      reason: `Invalid backup JSON: ${err instanceof Error ? err.message : 'parse error'}`,
    };
  }

  // Legacy migration hook: default missing schemaVersion to 1
  const schemaVersion =
    typeof parsed.schemaVersion === 'number' ? parsed.schemaVersion : 1;

  if (schemaVersion <= 0 || schemaVersion > CURRENT_BACKUP_SCHEMA_VERSION) {
    return {
      ok: false,
      reason: `Unsupported backup schema version ${schemaVersion} (max ${CURRENT_BACKUP_SCHEMA_VERSION}).`,
    };
  }

  const rawPrefs =
    parsed.preferences && typeof parsed.preferences === 'object'
      ? (parsed.preferences as Partial<LauncherPreferences>)
      : {};

  const p: LauncherPreferences = {
    ...DEFAULT_PREFERENCES,
    ...rawPrefs,
    scrimAlpha: safeClamp(rawPrefs.scrimAlpha, 0, 1, 0.15),
    wallpaperZoom: safeClamp(rawPrefs.wallpaperZoom, 1, 3, 1),
    wallpaperOffsetX: safeClamp(rawPrefs.wallpaperOffsetX, -1, 1, 0),
    wallpaperOffsetY: safeClamp(rawPrefs.wallpaperOffsetY, -1, 1, 0),
    wallpaperBlurDp: safeClamp(rawPrefs.wallpaperBlurDp, 0, 24, 0),
    wallpaperOpacity: safeClamp(rawPrefs.wallpaperOpacity, 0.25, 1, 1),
    drawerScrimAlpha: safeClamp(rawPrefs.drawerScrimAlpha, 0, 1, 0.42),
    drawerWallpaperZoom: safeClamp(rawPrefs.drawerWallpaperZoom, 1, 3, 1),
    drawerWallpaperOffsetX: safeClamp(rawPrefs.drawerWallpaperOffsetX, -1, 1, 0),
    drawerWallpaperOffsetY: safeClamp(rawPrefs.drawerWallpaperOffsetY, -1, 1, 0),
    drawerWallpaperBlurDp: safeClamp(rawPrefs.drawerWallpaperBlurDp, 0, 24, 0),
    drawerWallpaperOpacity: safeClamp(rawPrefs.drawerWallpaperOpacity, 0.25, 1, 1),
    iconLabelScale: safeClamp(rawPrefs.iconLabelScale, 0.85, 1.25, 1),
    homeClockScale: safeClamp(rawPrefs.homeClockScale, 0.75, 1.4, 1),
    homeGridColumns: safeClampInt(rawPrefs.homeGridColumns, 3, 5, 4),
    homeIconSizeDp: safeClampInt(rawPrefs.homeIconSizeDp, 32, 56, 40),
    homeRowSpacingDp: safeClampInt(rawPrefs.homeRowSpacingDp, 0, 12, 2),
    drawerGridColumns: safeClampInt(rawPrefs.drawerGridColumns, 3, 5, 4),
    drawerIconSizeDp: safeClampInt(rawPrefs.drawerIconSizeDp, 32, 56, 40),
    fontScale: safeClamp(rawPrefs.fontScale, 0.85, 1.25, 1),
    fontLetterSpacingEm: safeClamp(rawPrefs.fontLetterSpacingEm, -0.05, 0.1, -0.01),
    fontLineHeight: safeClamp(rawPrefs.fontLineHeight, 1.1, 1.8, 1.4),
    focusDurationMinutes: safeClampInt(rawPrefs.focusDurationMinutes, 5, 180, 45),
    iconOverrides: sanitizeStringMap(rawPrefs.iconOverrides),
    recentWallpaperIds: sanitizeStringList(rawPrefs.recentWallpaperIds, 8),
    recentSearchQueries: sanitizeStringList(rawPrefs.recentSearchQueries, 8),
  };

  const appCustomizations = Array.isArray(parsed.appCustomizations)
    ? parsed.appCustomizations
        .filter((item): item is Record<string, unknown> => !!item && typeof item === 'object')
        .filter((item) => typeof item.key === 'string' && item.key.trim().length > 0)
        .map((item) => ({
          key: String(item.key).trim(),
          customLabel: typeof item.customLabel === 'string' ? item.customLabel : null,
          isPinnedHome: Boolean(item.isPinnedHome),
          homeRank: typeof item.homeRank === 'number' ? item.homeRank : -1,
          isPinnedDrawer: Boolean(item.isPinnedDrawer),
          drawerRank: typeof item.drawerRank === 'number' ? item.drawerRank : -1,
          isHidden: Boolean(item.isHidden),
        }))
    : [];

  const folders = Array.isArray(parsed.folders)
    ? parsed.folders
        .filter((item): item is Record<string, unknown> => !!item && typeof item === 'object')
        .map((item) => {
          const title = typeof item.title === 'string' ? item.title.trim() : '';
          if (!title) return null;
          const itemKeys = Array.isArray(item.itemKeys)
            ? item.itemKeys.filter((k): k is string => typeof k === 'string' && k.trim().length > 0)
            : [];
          return {
            title,
            homeRank: typeof item.homeRank === 'number' ? item.homeRank : 0,
            itemKeys,
          };
        })
        .filter((f): f is NonNullable<typeof f> => f !== null)
    : [];

  const gestures = Array.isArray(parsed.gestures)
    ? (parsed.gestures.filter((g) => g && typeof g === 'object') as AetherBackup['gestures'])
    : [];

  return {
    ok: true,
    backup: {
      schemaVersion,
      appVersion: typeof parsed.appVersion === 'string' ? parsed.appVersion : '1.0.0',
      exportedAtIso:
        typeof parsed.exportedAtIso === 'string' ? parsed.exportedAtIso : new Date().toISOString(),
      preferences: p,
      appCustomizations,
      folders,
      gestures,
    },
  };
}

function safeClamp(val: unknown, min: number, max: number, fallback: number): number {
  if (typeof val !== 'number' || !Number.isFinite(val)) return fallback;
  return Math.max(min, Math.min(max, val));
}

function safeClampInt(val: unknown, min: number, max: number, fallback: number): number {
  return Math.round(safeClamp(val, min, max, fallback));
}

function sanitizeStringMap(val: unknown): Record<string, string> {
  if (!val || typeof val !== 'object' || Array.isArray(val)) return {};
  const out: Record<string, string> = {};
  for (const [k, v] of Object.entries(val as Record<string, unknown>)) {
    if (k.trim() && typeof v === 'string' && v.trim()) {
      out[k.trim()] = v.trim();
    }
  }
  return out;
}

function sanitizeStringList(val: unknown, limit: number): string[] {
  if (!Array.isArray(val)) return [];
  const seen = new Set<string>();
  const out: string[] = [];
  for (const item of val) {
    if (typeof item !== 'string') continue;
    const trimmed = item.trim();
    if (!trimmed || seen.has(trimmed)) continue;
    seen.add(trimmed);
    out.push(trimmed);
    if (out.length >= limit) break;
  }
  return out;
}
