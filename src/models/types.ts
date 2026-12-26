import type { AetherNowState, HomeDisplayMode, ProfileId } from '../domain/aetherFeatures';

export type ThemePolarity = 'DARK' | 'LIGHT' | 'SYSTEM';
export type SurfaceTheme = 'OBSIDIAN_NEUTRAL' | 'SWISS_PAPER';
export type AccentPalette = 'AURORA_BLUE' | 'CYBER_CYAN' | 'ELECTRIC_VIOLET' | 'SOFT_LAVENDER';
export type IconMaskShape = 'SQUIRCLE' | 'CIRCLE' | 'SHARP';
export type IconPackMode = 'AETHER_MONOCHROME' | 'SYSTEM_ADAPTIVE';
export type GestureTrigger =
  | 'SWIPE_UP'
  | 'SWIPE_DOWN'
  | 'DOUBLE_TAP'
  | 'SWIPE_RIGHT'
  | 'PINCH_IN'
  | 'LONG_PRESS'
  | 'TWO_FINGER_TAP';

export type GestureActionType =
  | 'NONE'
  | 'OPEN_APP_DRAWER'
  | 'EXPAND_NOTIFICATIONS'
  | 'OPEN_QUICK_SETTINGS'
  | 'LOCK_SCREEN'
  | 'OPEN_SEARCH'
  | 'OPEN_WIDGETS'
  | 'OPEN_SETTINGS'
  | 'LAUNCH_APP';

export type WallpaperScaleMode = 'CROP' | 'FIT' | 'FILL_WIDTH';
export type WallpaperScrimTone = 'AUTO' | 'DARK' | 'LIGHT';
export type WallpaperTarget = 'HOME' | 'DRAWER';
export type WallpaperApplyTarget = 'HOME' | 'DRAWER' | 'BOTH';

export type FontCategory =
  | 'ALL'
  | 'MINIMAL'
  | 'MODERN'
  | 'ROUNDED'
  | 'ELEGANT'
  | 'FUTURISTIC'
  | 'GEOMETRIC'
  | 'BOLD'
  | 'SANS'
  | 'MONO'
  | 'SERIF'
  | 'CUSTOM';

export type AppFontWeight = 'REGULAR' | 'MEDIUM' | 'SEMIBOLD' | 'BOLD';
export type ManagedFontSource = 'DOWNLOADED' | 'IMPORTED';
export type FontApplyScope = 'ALL' | 'CLOCK_ONLY';

export type AppFontFamily =
  | 'INTER'
  | 'GEIST'
  | 'MANROPE'
  | 'DM_SANS'
  | 'SPACE_GROTESK'
  | 'PLUS_JAKARTA_SANS'
  | 'GENERAL_SANS'
  | 'SATOSHI'
  | 'CABINET_GROTESK'
  | 'CLASH_DISPLAY'
  | 'AETHER_DEFAULT'
  | 'SYSTEM'
  | 'OUTFIT'
  | 'SORA'
  | 'SYNE'
  | 'JETBRAINS_MONO'
  | 'GRENZE_GOTISCH'
  | 'JERSEY_15'
  | 'METAL_MANIA'
  | 'PLAYWRITE_FR_TRAD_GUIDES'
  | 'CUSTOM';

export type HomeClockStyle = 'INLINE' | 'STACKED' | 'MINIMAL' | 'LARGE';
export type HomeLayoutMode = 'LIST' | 'GRID';
export type DrawerLayoutMode = 'LIST' | 'GRID';
export type DrawerSortMode = 'ALPHABETICAL' | 'RECENTLY_UPDATED' | 'REVERSE_ALPHA';
export type FolderStyle = 'SQUIRCLE' | 'PILL' | 'MINIMAL';
export type FolderIconPreviewMode = 'GRID_2X2' | 'STACK' | 'LETTER';
export type HomeDateFormat = 'SHORT_UPPER' | 'FULL' | 'NUMERIC' | 'HIDDEN';
export type HomeWidgetPosition = 'HIDDEN' | 'ABOVE_APPS' | 'BOTTOM';

export type ClockFontFamily = 'SANS' | 'GEO' | 'MONO' | 'LIGHT';

export type LauncherScreen =
  | 'onboarding'
  | 'home'
  | 'drawer'
  | 'search'
  | 'widgets'
  | 'vault'
  | 'settings';

export type SettingsPage =
  | 'HUB'
  | 'HOME_DRAWER'
  | 'APP_MANAGEMENT'
  | 'THEME'
  | 'WALLPAPERS'
  | 'FONTS'
  | 'ICONS'
  | 'FOCUS'
  | 'EFFECTS'
  | 'GESTURES'
  | 'QUICK_ACTIONS'
  | 'BACKUP'
  | 'ABOUT'
  | 'DIAGNOSTICS';

export type HomeWidgetType =
  | 'CLOCK'
  | 'WEATHER'
  | 'DEVICE_PULSE'
  | 'QUICK_ACTIONS'
  | 'FOCUS_TIMER'
  | 'CALENDAR';

export type HomeWidgetSize = 'COMPACT' | 'REGULAR' | 'EXPANDED';

export interface HomeWidgetConfig {
  showDate?: boolean;
  clockStyle?: HomeClockStyle;
  use24Hour?: boolean;
  clockScale?: number;
  tempUnit?: 'C' | 'F';
  timerPresetMinutes?: number;
  actionIds?: string[];
}

export interface HomeWidgetInstance {
  id: string;
  type: HomeWidgetType;
  size: HomeWidgetSize;
  span: 'HALF' | 'FULL';
  order: number;
  config: HomeWidgetConfig;
}

export interface WeatherLocation {
  name: string;
  region?: string;
  country?: string;
  latitude: number;
  longitude: number;
  source: 'GPS' | 'MANUAL';
}

export interface WeatherSnapshot {
  location: WeatherLocation;
  temperatureC: number;
  apparentTemperatureC: number | null;
  humidityPercent: number | null;
  windKmh: number | null;
  weatherCode: number;
  isDay: boolean;
  fetchedAtMs: number;
}

export type QuickActionKind =
  | 'OPEN_APP'
  | 'OPEN_FOLDER'
  | 'OPEN_SEARCH'
  | 'OPEN_DRAWER'
  | 'OPEN_WIDGETS'
  | 'OPEN_SETTINGS'
  | 'OPEN_SETTINGS_PAGE';

export interface QuickActionItem {
  id: string;
  label: string;
  kind: QuickActionKind;
  target?: string;
  iconName: string;
  accentHex?: string;
}

export interface AppEntry {
  key: string;
  packageName: string;
  activityName: string;
  userSerial: number;
  label: string;
  normalizedLabel: string;
  customLabel: string | null;
  isPinnedHome: boolean;
  homeRank: number;
  isPinnedDrawer: boolean;
  drawerRank: number;
  isHidden: boolean;
  isWorkProfile: boolean;
  lastUpdatedMs: number;
  iconName: string;
  accentHex: string;
  category: string;
  description: string;
  externalUrl?: string;
}

export function getDisplayLabel(app: AppEntry): string {
  return app.customLabel && app.customLabel.trim().length > 0 ? app.customLabel : app.label;
}

export interface FolderInfo {
  id: number;
  title: string;
  homeRank: number;
  itemKeys: string[];
}

export interface GestureBinding {
  trigger: GestureTrigger;
  actionType: GestureActionType;
  actionTarget: string | null;
}

export interface WallpaperLibraryItem {
  id: string;
  displayName: string;
  dataUrl: string;
  thumbnailUrl: string;
  formatLabel: string;
  widthPx: number;
  heightPx: number;
  sizeBytes: number;
  accentHex: string | null;
  secondaryHex: string | null;
  addedAtMs: number;
  lastAppliedAtMs: number;
}

export interface ManagedFontRecord {
  id: string;
  displayName: string;
  category: string;
  source: ManagedFontSource;
  sourceLabel: string;
  fontFamilyCss: string;
  dataUrl?: string;
  downloadUrl?: string;
  sizeBytes: number;
  isVariable: boolean;
  addedAtMs: number;
}

export interface DownloadableFontSpec {
  id: string;
  displayName: string;
  styleHint: string;
  category: FontCategory;
  source: string;
  license: string;
  downloadUrl: string;
  googleCssName: string;
  approxSizeKb: number;
  isVariable: boolean;
}

export interface BundledFontSpec {
  id: AppFontFamily;
  displayName: string;
  styleHint: string;
  source: string;
  category: FontCategory;
  license: string;
  isVariable: boolean;
  cssFamily: string;
}

export interface AppUsageStat {
  appKey: string;
  launchCount: number;
  lastLaunchedMs: number;
}

export type SearchResultItem =
  | {
      kind: 'app';
      stableKey: string;
      score: number;
      app: AppEntry;
      matchIndices: number[];
    }
  | {
      kind: 'calc';
      stableKey: string;
      score: number;
      expression: string;
      formattedResult: string;
    }
  | {
      kind: 'setting';
      stableKey: string;
      score: number;
      id: string;
      title: string;
      subtitle: string;
      routeKey: 'settings' | 'widgets';
      settingsPage?: SettingsPage;
    };

export interface BackupAppCustomization {
  key: string;
  customLabel: string | null;
  isPinnedHome: boolean;
  homeRank: number;
  isPinnedDrawer: boolean;
  drawerRank: number;
  isHidden: boolean;
}

export interface BackupFolder {
  title: string;
  homeRank: number;
  itemKeys: string[];
}

export interface LauncherPreferences {
  themePolarity: ThemePolarity;
  surfaceTheme: SurfaceTheme;
  accentPalette: AccentPalette;
  iconPackMode: IconPackMode;
  iconMaskShape: IconMaskShape;
  iconLabelScale: number;
  iconPackPackage: string | null;
  iconAutoRecolorAccent: boolean;
  iconOverrides: Record<string, string>;
  fontFamily: AppFontFamily;
  fontApplyScope: FontApplyScope;
  fontWeight: AppFontWeight;
  fontLetterSpacingEm: number;
  fontLineHeight: number;
  fontScale: number;
  activeManagedFontId: string | null;
  customFontPath: string | null;
  customFontName: string | null;
  customFontVersion: number;
  // Home wallpaper
  wallpaperId: string;
  activeWallpaperLibraryId: string | null;
  customWallpaperPath: string | null;
  customWallpaperVersion: number;
  wallpaperScaleMode: WallpaperScaleMode;
  wallpaperZoom: number;
  wallpaperOffsetX: number;
  wallpaperOffsetY: number;
  scrimAlpha: number;
  scrimTone: WallpaperScrimTone;
  wallpaperBlurDp: number;
  wallpaperOpacity: number;
  // Drawer wallpaper (independent)
  drawerSameAsHome: boolean;
  drawerWallpaperId: string;
  drawerActiveWallpaperLibraryId: string | null;
  drawerCustomWallpaperPath: string | null;
  drawerCustomWallpaperVersion: number;
  drawerWallpaperScaleMode: WallpaperScaleMode;
  drawerWallpaperZoom: number;
  drawerWallpaperOffsetX: number;
  drawerWallpaperOffsetY: number;
  drawerScrimAlpha: number;
  drawerScrimTone: WallpaperScrimTone;
  drawerWallpaperBlurDp: number;
  drawerWallpaperOpacity: number;
  // Wallpaper library & color extraction
  recentWallpaperIds: string[];
  useWallpaperAccent: boolean;
  extractedAccentHex: string | null;
  extractedSecondaryHex: string | null;
  // Independent visual effects
  gradientVignetteEnabled: boolean;
  textShadowEnabled: boolean;
  starParticlesEnabled: boolean;
  twinkleEnabled: boolean;
  glowEffectsEnabled: boolean;
  clockAnimationsEnabled: boolean;
  listAnimationsEnabled: boolean;
  ambientBackgroundEffectsEnabled: boolean;
  // Home & Drawer customization
  homeClockStyle: HomeClockStyle;
  homeClockScale: number;
  homeClockUse24Hour: boolean;
  homeDateFormat: HomeDateFormat;
  homeWidgetPosition: HomeWidgetPosition;
  homeLayoutMode: HomeLayoutMode;
  homeGridColumns: number;
  homeIconSizeDp: number;
  homeRowSpacingDp: number;
  homeShowLabels: boolean;
  drawerLayoutMode: DrawerLayoutMode;
  drawerGridColumns: number;
  drawerIconSizeDp: number;
  drawerSortMode: DrawerSortMode;
  drawerShowLabels: boolean;
  drawerShowRecentSection: boolean;
  drawerShowFavoritesSection: boolean;
  folderStyle: FolderStyle;
  folderIconPreviewMode: FolderIconPreviewMode;
  recentSearchQueries: string[];
  // Phase 8: smart widgets, weather & productivity
  homeWidgets: HomeWidgetInstance[];
  weatherLocation: WeatherLocation | null;
  weatherTempUnit: 'C' | 'F';
  quickActions: QuickActionItem[];
  settingsUsageCounts: Record<string, number>;
  // Behavior
  oneHandedMode: boolean;
  showIconsOnHome: boolean;
  reduceAnimations: boolean;
  searchHistoryBoost: boolean;
  notificationDotsEnabled: boolean;
  inlinePreviewsEnabled: boolean;
  hapticGesturesEnabled: boolean;
  onboardingCompleted: boolean;
  // Aether reference experience & productivity features
  homeDisplayMode: HomeDisplayMode;
  aetherNowMode: AetherNowState;
  activeProfileId: ProfileId;
  focusDistractionFree: boolean;
  focusMonochrome: boolean;
  focusDurationMinutes: number;
  drawerRightHanded: boolean;
  vaultLocked: boolean;
  clockFontFamily: ClockFontFamily;
  widgetGridSnapped: boolean;
}

export interface AetherBackup {
  schemaVersion: number;
  appVersion: string;
  exportedAtIso: string;
  preferences: LauncherPreferences;
  appCustomizations: BackupAppCustomization[];
  folders: BackupFolder[];
  gestures: GestureBinding[];
}

export const CURRENT_BACKUP_SCHEMA_VERSION = 1;
export const MAX_BACKUP_BYTES = 2 * 1024 * 1024;
export const APP_VERSION = '1.0.0';
export const APP_VERSION_CODE = 4;

export const WallpaperPresets = {
  AURORA_NEBULA: 'aurora_nebula',
  MIDNIGHT_IRIS: 'midnight_iris',
  ELECTRIC_HORIZON: 'electric_horizon',
  OBSIDIAN_RIDGE: 'obsidian_ridge',
  SOLID: 'solid',
  GALLERY: 'gallery',
  DEFAULT: 'aurora_nebula',
} as const;

export const ACCENT_PALETTES: Array<{
  id: AccentPalette;
  displayName: string;
  hexLabel: string;
  darkPrimary: string;
  lightPrimary: string;
  darkSecondary: string;
  lightSecondary: string;
}> = [
  {
    id: 'AURORA_BLUE',
    displayName: 'Cobalt',
    hexLabel: '#2563EB',
    darkPrimary: '#2563EB',
    lightPrimary: '#1D4ED8',
    darkSecondary: '#3B82F6',
    lightSecondary: '#2563EB',
  },
  {
    id: 'CYBER_CYAN',
    displayName: 'Slate',
    hexLabel: '#94A3B8',
    darkPrimary: '#94A3B8',
    lightPrimary: '#334155',
    darkSecondary: '#64748B',
    lightSecondary: '#475569',
  },
  {
    id: 'ELECTRIC_VIOLET',
    displayName: 'Cobalt',
    hexLabel: '#60A5FA',
    darkPrimary: '#60A5FA',
    lightPrimary: '#2563EB',
    darkSecondary: '#3B82F6',
    lightSecondary: '#1D4ED8',
  },
  {
    id: 'SOFT_LAVENDER',
    displayName: 'Warm Stone',
    hexLabel: '#C8BFB5',
    darkPrimary: '#C8BFB5',
    lightPrimary: '#57534E',
    darkSecondary: '#A8A29E',
    lightSecondary: '#78716C',
  },
];

export const FONT_WEIGHTS: Array<{ id: AppFontWeight; label: string; value: number }> = [
  { id: 'REGULAR', label: 'Regular', value: 400 },
  { id: 'MEDIUM', label: 'Medium', value: 500 },
  { id: 'SEMIBOLD', label: 'SemiBold', value: 600 },
  { id: 'BOLD', label: 'Bold', value: 700 },
];

export const FONT_CATEGORIES: Array<{ id: FontCategory; label: string }> = [
  { id: 'ALL', label: 'All' },
  { id: 'MINIMAL', label: 'Minimal' },
  { id: 'MODERN', label: 'Modern' },
  { id: 'ROUNDED', label: 'Rounded' },
  { id: 'ELEGANT', label: 'Elegant' },
  { id: 'FUTURISTIC', label: 'Futuristic' },
  { id: 'GEOMETRIC', label: 'Geometric' },
  { id: 'BOLD', label: 'Bold' },
  { id: 'SANS', label: 'Sans Serif' },
  { id: 'MONO', label: 'Mono' },
  { id: 'SERIF', label: 'Serif' },
  { id: 'CUSTOM', label: 'Custom' },
];

export const BUNDLED_FONTS: BundledFontSpec[] = [
  {
    id: 'INTER',
    displayName: 'Inter',
    styleHint: 'Neutral variable UI standard',
    source: 'Bundled',
    category: 'MINIMAL',
    license: 'SIL OFL 1.1',
    isVariable: true,
    cssFamily: '"Inter", system-ui, sans-serif',
  },
  {
    id: 'GEIST',
    displayName: 'Geist',
    styleHint: 'Crisp precision developer sans',
    source: 'Bundled',
    category: 'MODERN',
    license: 'SIL OFL 1.1',
    isVariable: true,
    cssFamily: '"Geist", system-ui, sans-serif',
  },
  {
    id: 'MANROPE',
    displayName: 'Manrope',
    styleHint: 'Semi-rounded modern geometric',
    source: 'Bundled',
    category: 'MODERN',
    license: 'SIL OFL 1.1',
    isVariable: true,
    cssFamily: '"Manrope", system-ui, sans-serif',
  },
  {
    id: 'DM_SANS',
    displayName: 'DM Sans',
    styleHint: 'Low-contrast minimal geometric',
    source: 'Bundled',
    category: 'MINIMAL',
    license: 'SIL OFL 1.1',
    isVariable: true,
    cssFamily: '"DM Sans", system-ui, sans-serif',
  },
  {
    id: 'SPACE_GROTESK',
    displayName: 'Space Grotesk',
    styleHint: 'Sharp technical geometric',
    source: 'Bundled',
    category: 'GEOMETRIC',
    license: 'SIL OFL 1.1',
    isVariable: true,
    cssFamily: '"Space Grotesk", system-ui, sans-serif',
  },
  {
    id: 'PLUS_JAKARTA_SANS',
    displayName: 'Plus Jakarta Sans',
    styleHint: 'Clean modern neo-grotesk',
    source: 'Bundled',
    category: 'MODERN',
    license: 'SIL OFL 1.1',
    isVariable: true,
    cssFamily: '"Plus Jakarta Sans", system-ui, sans-serif',
  },
  {
    id: 'GENERAL_SANS',
    displayName: 'General Sans',
    styleHint: 'Balanced rationalist Swiss sans',
    source: 'Fontshare',
    category: 'SANS',
    license: 'ITF FFL',
    isVariable: true,
    cssFamily: '"General Sans", system-ui, sans-serif',
  },
  {
    id: 'SATOSHI',
    displayName: 'Satoshi',
    styleHint: 'Crisp editorial Swiss sans',
    source: 'Fontshare',
    category: 'MINIMAL',
    license: 'ITF FFL',
    isVariable: true,
    cssFamily: '"Satoshi", system-ui, sans-serif',
  },
  {
    id: 'CABINET_GROTESK',
    displayName: 'Cabinet Grotesk',
    styleHint: 'Refined contemporary grotesque',
    source: 'Fontshare',
    category: 'BOLD',
    license: 'ITF FFL',
    isVariable: true,
    cssFamily: '"Cabinet Grotesk", system-ui, sans-serif',
  },
  {
    id: 'CLASH_DISPLAY',
    displayName: 'Clash Display',
    styleHint: 'Expressive geometric display',
    source: 'Fontshare',
    category: 'BOLD',
    license: 'ITF FFL',
    isVariable: true,
    cssFamily: '"Clash Display", system-ui, sans-serif',
  },
  {
    id: 'AETHER_DEFAULT',
    displayName: 'Aether Default',
    styleHint: 'Red Hat Display · Commissioner',
    source: 'Built-in',
    category: 'MINIMAL',
    license: 'SIL OFL 1.1',
    isVariable: false,
    cssFamily: '"Red Hat Display", "Commissioner", system-ui, sans-serif',
  },
  {
    id: 'SYSTEM',
    displayName: 'System Sans',
    styleHint: 'Native device typography',
    source: 'System',
    category: 'SANS',
    license: 'System',
    isVariable: false,
    cssFamily: 'system-ui, -apple-system, BlinkMacSystemFont, sans-serif',
  },
  {
    id: 'SORA',
    displayName: 'Sora',
    styleHint: 'Wide futuristic clarity',
    source: 'Google Fonts',
    category: 'FUTURISTIC',
    license: 'SIL OFL 1.1',
    isVariable: true,
    cssFamily: '"Sora", system-ui, sans-serif',
  },
  {
    id: 'SYNE',
    displayName: 'Syne',
    styleHint: 'Sculptural avant-garde display',
    source: 'Google Fonts',
    category: 'FUTURISTIC',
    license: 'SIL OFL 1.1',
    isVariable: true,
    cssFamily: '"Syne", system-ui, sans-serif',
  },
  {
    id: 'JETBRAINS_MONO',
    displayName: 'JetBrains Mono',
    styleHint: 'Precision developer mono',
    source: 'Google Fonts',
    category: 'MONO',
    license: 'SIL OFL 1.1',
    isVariable: true,
    cssFamily: '"JetBrains Mono", ui-monospace, monospace',
  },
  {
    id: 'GRENZE_GOTISCH',
    displayName: 'Grenze Gotisch',
    styleHint: 'Modern gothic serif',
    source: 'Google Fonts',
    category: 'SERIF',
    license: 'SIL OFL 1.1',
    isVariable: false,
    cssFamily: '"Grenze Gotisch", Georgia, serif',
  },
  {
    id: 'JERSEY_15',
    displayName: 'Jersey 15',
    styleHint: 'Sharp retro pixel display',
    source: 'Google Fonts',
    category: 'BOLD',
    license: 'SIL OFL 1.1',
    isVariable: false,
    cssFamily: '"Jersey 15", monospace',
  },
  {
    id: 'METAL_MANIA',
    displayName: 'Metal Mania',
    styleHint: 'Bold dramatic display',
    source: 'Google Fonts',
    category: 'BOLD',
    license: 'SIL OFL 1.1',
    isVariable: false,
    cssFamily: '"Metal Mania", Georgia, serif',
  },
  {
    id: 'PLAYWRITE_FR_TRAD_GUIDES',
    displayName: 'Playwrite FR Trad',
    styleHint: 'Guided French cursive',
    source: 'Google Fonts',
    category: 'ELEGANT',
    license: 'SIL OFL 1.1',
    isVariable: false,
    cssFamily: '"Playwrite FR Trad Guides", cursive',
  },
];

export const DOWNLOADABLE_FONTS: DownloadableFontSpec[] = [
  {
    id: 'dl_dm_sans',
    displayName: 'DM Sans',
    styleHint: 'Crisp low-contrast minimal sans',
    category: 'MINIMAL',
    source: 'Google Fonts',
    license: 'SIL OFL 1.1',
    downloadUrl: 'https://github.com/google/fonts/raw/main/ofl/dmsans/DMSans%5Bopsz,wght%5D.ttf',
    googleCssName: 'DM+Sans:wght@400;500;600;700',
    approxSizeKb: 190,
    isVariable: true,
  },
  {
    id: 'dl_manrope',
    displayName: 'Manrope',
    styleHint: 'Semi-rounded modern geometric',
    category: 'MODERN',
    source: 'Google Fonts',
    license: 'SIL OFL 1.1',
    downloadUrl: 'https://github.com/google/fonts/raw/main/ofl/manrope/Manrope%5Bwght%5D.ttf',
    googleCssName: 'Manrope:wght@400;500;600;700',
    approxSizeKb: 160,
    isVariable: true,
  },
  {
    id: 'dl_urbanist',
    displayName: 'Urbanist',
    styleHint: 'Low-contrast modern geometric',
    category: 'MODERN',
    source: 'Google Fonts',
    license: 'SIL OFL 1.1',
    downloadUrl: 'https://github.com/google/fonts/raw/main/ofl/urbanist/Urbanist%5Bwght%5D.ttf',
    googleCssName: 'Urbanist:wght@400;500;600;700',
    approxSizeKb: 130,
    isVariable: true,
  },
  {
    id: 'dl_nunito',
    displayName: 'Nunito',
    styleHint: 'Warm balanced rounded terminals',
    category: 'ROUNDED',
    source: 'Google Fonts',
    license: 'SIL OFL 1.1',
    downloadUrl: 'https://github.com/google/fonts/raw/main/ofl/nunito/Nunito%5Bwght%5D.ttf',
    googleCssName: 'Nunito:wght@400;500;600;700',
    approxSizeKb: 280,
    isVariable: true,
  },
  {
    id: 'dl_quicksand',
    displayName: 'Quicksand',
    styleHint: 'Friendly rounded display sans',
    category: 'ROUNDED',
    source: 'Google Fonts',
    license: 'SIL OFL 1.1',
    downloadUrl: 'https://github.com/google/fonts/raw/main/ofl/quicksand/Quicksand%5Bwght%5D.ttf',
    googleCssName: 'Quicksand:wght@400;500;600;700',
    approxSizeKb: 120,
    isVariable: true,
  },
  {
    id: 'dl_comfortaa',
    displayName: 'Comfortaa',
    styleHint: 'Sculpted geometric rounded',
    category: 'ROUNDED',
    source: 'Google Fonts',
    license: 'SIL OFL 1.1',
    downloadUrl: 'https://github.com/google/fonts/raw/main/ofl/comfortaa/Comfortaa%5Bwght%5D.ttf',
    googleCssName: 'Comfortaa:wght@400;500;600;700',
    approxSizeKb: 160,
    isVariable: true,
  },
  {
    id: 'dl_playfair',
    displayName: 'Playfair Display',
    styleHint: 'High-contrast editorial serif',
    category: 'ELEGANT',
    source: 'Google Fonts',
    license: 'SIL OFL 1.1',
    downloadUrl: 'https://github.com/google/fonts/raw/main/ofl/playfairdisplay/PlayfairDisplay%5Bwght%5D.ttf',
    googleCssName: 'Playfair+Display:wght@400;500;600;700',
    approxSizeKb: 310,
    isVariable: true,
  },
  {
    id: 'dl_cormorant',
    displayName: 'Cormorant Garamond',
    styleHint: 'Delicate classic display serif',
    category: 'ELEGANT',
    source: 'Google Fonts',
    license: 'SIL OFL 1.1',
    downloadUrl: 'https://github.com/google/fonts/raw/main/ofl/cormorantgaramond/CormorantGaramond%5Bwght%5D.ttf',
    googleCssName: 'Cormorant+Garamond:wght@400;500;600;700',
    approxSizeKb: 460,
    isVariable: true,
  },
  {
    id: 'dl_orbitron',
    displayName: 'Orbitron',
    styleHint: 'Geometric sci-fi display',
    category: 'FUTURISTIC',
    source: 'Google Fonts',
    license: 'SIL OFL 1.1',
    downloadUrl: 'https://github.com/google/fonts/raw/main/ofl/orbitron/Orbitron%5Bwght%5D.ttf',
    googleCssName: 'Orbitron:wght@400;500;600;700',
    approxSizeKb: 80,
    isVariable: true,
  },
  {
    id: 'dl_lexend',
    displayName: 'Lexend',
    styleHint: 'Readability-tuned geometric sans',
    category: 'GEOMETRIC',
    source: 'Google Fonts',
    license: 'SIL OFL 1.1',
    downloadUrl: 'https://github.com/google/fonts/raw/main/ofl/lexend/Lexend%5Bwght%5D.ttf',
    googleCssName: 'Lexend:wght@400;500;600;700',
    approxSizeKb: 175,
    isVariable: true,
  },
  {
    id: 'dl_archivo_black',
    displayName: 'Archivo Black',
    styleHint: 'Heavy grotesque headline punch',
    category: 'BOLD',
    source: 'Google Fonts',
    license: 'SIL OFL 1.1',
    downloadUrl: 'https://github.com/google/fonts/raw/main/ofl/archivoblack/ArchivoBlack-Regular.ttf',
    googleCssName: 'Archivo+Black',
    approxSizeKb: 85,
    isVariable: false,
  },
];

export const DEFAULT_PREFERENCES: LauncherPreferences = {
  themePolarity: 'DARK',
  surfaceTheme: 'OBSIDIAN_NEUTRAL',
  accentPalette: 'AURORA_BLUE',
  iconPackMode: 'SYSTEM_ADAPTIVE',
  iconMaskShape: 'SQUIRCLE',
  iconLabelScale: 1.0,
  iconPackPackage: 'lucide',
  iconAutoRecolorAccent: false,
  iconOverrides: {},
  fontFamily: 'INTER',
  fontApplyScope: 'ALL',
  fontWeight: 'REGULAR',
  fontLetterSpacingEm: -0.01,
  fontLineHeight: 1.4,
  fontScale: 1.0,
  activeManagedFontId: null,
  customFontPath: null,
  customFontName: null,
  customFontVersion: 0,
  wallpaperId: WallpaperPresets.DEFAULT,
  activeWallpaperLibraryId: null,
  customWallpaperPath: null,
  customWallpaperVersion: 0,
  wallpaperScaleMode: 'CROP',
  wallpaperZoom: 1.0,
  wallpaperOffsetX: 0,
  wallpaperOffsetY: 0,
  scrimAlpha: 0.15,
  scrimTone: 'AUTO',
  wallpaperBlurDp: 0,
  wallpaperOpacity: 1.0,
  drawerSameAsHome: true,
  drawerWallpaperId: WallpaperPresets.MIDNIGHT_IRIS,
  drawerActiveWallpaperLibraryId: null,
  drawerCustomWallpaperPath: null,
  drawerCustomWallpaperVersion: 0,
  drawerWallpaperScaleMode: 'CROP',
  drawerWallpaperZoom: 1.0,
  drawerWallpaperOffsetX: 0,
  drawerWallpaperOffsetY: 0,
  drawerScrimAlpha: 0.42,
  drawerScrimTone: 'AUTO',
  drawerWallpaperBlurDp: 0,
  drawerWallpaperOpacity: 1.0,
  recentWallpaperIds: [],
  useWallpaperAccent: false,
  extractedAccentHex: null,
  extractedSecondaryHex: null,
  gradientVignetteEnabled: true,
  textShadowEnabled: false,
  starParticlesEnabled: false,
  twinkleEnabled: false,
  glowEffectsEnabled: false,
  clockAnimationsEnabled: true,
  listAnimationsEnabled: true,
  ambientBackgroundEffectsEnabled: true,
  homeClockStyle: 'INLINE',
  homeClockScale: 1.0,
  homeClockUse24Hour: true,
  homeDateFormat: 'SHORT_UPPER',
  homeWidgetPosition: 'HIDDEN',
  homeLayoutMode: 'LIST',
  homeGridColumns: 4,
  homeIconSizeDp: 40,
  homeRowSpacingDp: 2,
  homeShowLabels: true,
  drawerLayoutMode: 'LIST',
  drawerGridColumns: 4,
  drawerIconSizeDp: 40,
  drawerSortMode: 'ALPHABETICAL',
  drawerShowLabels: true,
  drawerShowRecentSection: true,
  drawerShowFavoritesSection: true,
  folderStyle: 'SQUIRCLE',
  folderIconPreviewMode: 'GRID_2X2',
  recentSearchQueries: [],
  homeWidgets: [],
  weatherLocation: null,
  weatherTempUnit: 'C',
  quickActions: [
    { id: 'qa_search', label: 'Search', kind: 'OPEN_SEARCH', iconName: 'Compass' },
    { id: 'qa_drawer', label: 'Drawer', kind: 'OPEN_DRAWER', iconName: 'FolderOpen' },
    { id: 'qa_widgets', label: 'Widgets', kind: 'OPEN_WIDGETS', iconName: 'Sparkles' },
    { id: 'qa_settings', label: 'Settings', kind: 'OPEN_SETTINGS', iconName: 'SlidersHorizontal' },
  ],
  settingsUsageCounts: {},
  oneHandedMode: true,
  showIconsOnHome: true,
  reduceAnimations: false,
  searchHistoryBoost: true,
  notificationDotsEnabled: true,
  inlinePreviewsEnabled: true,
  hapticGesturesEnabled: true,
  onboardingCompleted: true,
  homeDisplayMode: 'HYBRID',
  aetherNowMode: 'AUTO',
  activeProfileId: 'work',
  focusDistractionFree: true,
  focusMonochrome: false,
  focusDurationMinutes: 45,
  drawerRightHanded: true,
  vaultLocked: false,
  clockFontFamily: 'SANS',
  widgetGridSnapped: true,
};

export const ALL_GESTURE_TRIGGERS: GestureTrigger[] = [
  'SWIPE_UP',
  'SWIPE_DOWN',
  'DOUBLE_TAP',
  'SWIPE_RIGHT',
  'PINCH_IN',
  'LONG_PRESS',
  'TWO_FINGER_TAP',
];

export const ALL_GESTURE_ACTIONS: GestureActionType[] = [
  'NONE',
  'OPEN_APP_DRAWER',
  'EXPAND_NOTIFICATIONS',
  'OPEN_QUICK_SETTINGS',
  'LOCK_SCREEN',
  'OPEN_SEARCH',
  'OPEN_WIDGETS',
  'OPEN_SETTINGS',
  'LAUNCH_APP',
];

export const DEFAULT_GESTURES: GestureBinding[] = [
  { trigger: 'SWIPE_UP', actionType: 'OPEN_APP_DRAWER', actionTarget: null },
  { trigger: 'SWIPE_DOWN', actionType: 'EXPAND_NOTIFICATIONS', actionTarget: null },
  { trigger: 'DOUBLE_TAP', actionType: 'OPEN_SEARCH', actionTarget: null },
  { trigger: 'SWIPE_RIGHT', actionType: 'OPEN_SEARCH', actionTarget: null },
  { trigger: 'PINCH_IN', actionType: 'OPEN_WIDGETS', actionTarget: null },
  { trigger: 'LONG_PRESS', actionType: 'OPEN_SETTINGS', actionTarget: null },
  { trigger: 'TWO_FINGER_TAP', actionType: 'OPEN_WIDGETS', actionTarget: null },
];

export function gestureTriggerLabel(trigger: GestureTrigger): string {
  switch (trigger) {
    case 'SWIPE_UP':
      return 'Swipe up';
    case 'SWIPE_DOWN':
      return 'Swipe down';
    case 'DOUBLE_TAP':
      return 'Double tap';
    case 'SWIPE_RIGHT':
      return 'Swipe right';
    case 'PINCH_IN':
      return 'Pinch in';
    case 'LONG_PRESS':
      return 'Long press (empty space)';
    case 'TWO_FINGER_TAP':
      return 'Two-finger tap';
  }
}

export function gestureActionLabel(action: GestureActionType): string {
  switch (action) {
    case 'NONE':
      return 'Disabled';
    case 'OPEN_APP_DRAWER':
      return 'Open App Drawer';
    case 'EXPAND_NOTIFICATIONS':
      return 'Open notifications';
    case 'OPEN_QUICK_SETTINGS':
      return 'Open Quick Settings';
    case 'LOCK_SCREEN':
      return 'Lock / Settings';
    case 'OPEN_SEARCH':
      return 'Instant Global Search';
    case 'OPEN_WIDGETS':
      return 'Open Widgets Hub';
    case 'OPEN_SETTINGS':
      return 'Open Launcher Settings';
    case 'LAUNCH_APP':
      return 'Launch selected app…';
  }
}

export const BUILTIN_SETTING_SHORTCUTS: Array<{
  id: string;
  title: string;
  subtitle: string;
  routeKey: 'settings' | 'widgets';
  settingsPage?: SettingsPage;
  score: number;
  searchKey: string;
}> = [
  {
    id: 'settings_hub',
    title: 'Settings',
    subtitle: 'Preferences & system',
    routeKey: 'settings',
    settingsPage: 'HUB',
    score: 400,
    searchKey: 'settings preferences & system',
  },
  {
    id: 'settings_theme',
    title: 'Theme & Colors',
    subtitle: 'Aurora Dark · Polar Mist',
    routeKey: 'settings',
    settingsPage: 'THEME',
    score: 380,
    searchKey: 'theme & colors aurora dark polar mist accent palette',
  },
  {
    id: 'settings_gestures',
    title: 'Gesture Settings',
    subtitle: 'Swipe, double tap, pinch',
    routeKey: 'settings',
    settingsPage: 'GESTURES',
    score: 380,
    searchKey: 'gesture settings swipe double tap pinch',
  },
  {
    id: 'settings_wallpaper',
    title: 'Wallpapers',
    subtitle: 'Separate Home & Drawer · gallery',
    routeKey: 'settings',
    settingsPage: 'WALLPAPERS',
    score: 385,
    searchKey: 'wallpapers separate home & drawer gallery blur dim',
  },
  {
    id: 'settings_fonts',
    title: 'Fonts',
    subtitle: 'Google Fonts, Fontshare & TTF/OTF',
    routeKey: 'settings',
    settingsPage: 'FONTS',
    score: 382,
    searchKey: 'fonts typography google fonts fontshare ttf otf',
  },
  {
    id: 'settings_icons',
    title: 'Icons',
    subtitle: 'Shape, style & label size',
    routeKey: 'settings',
    settingsPage: 'ICONS',
    score: 381,
    searchKey: 'icons pack shape style label size',
  },
  {
    id: 'settings_widgets',
    title: 'Widgets',
    subtitle: 'Smart widgets, weather, focus timer & calendar',
    routeKey: 'widgets',
    score: 380,
    searchKey: 'widgets smart weather focus timer calendar pulse home',
  },
  {
    id: 'settings_quick_actions',
    title: 'Quick Actions & Shortcuts',
    subtitle: 'Configurable launcher actions & frequent shortcuts',
    routeKey: 'settings',
    settingsPage: 'QUICK_ACTIONS',
    score: 383,
    searchKey: 'quick actions shortcuts productivity frequent favorite folder',
  },
  {
    id: 'settings_backup',
    title: 'Backup & Restore',
    subtitle: 'Local JSON snapshot',
    routeKey: 'settings',
    settingsPage: 'BACKUP',
    score: 360,
    searchKey: 'backup & restore local json snapshot export import',
  },
];

export const BUILTIN_ICON_PACKS: Array<{
  packageName: string;
  label: string;
  iconCount: number;
  style: 'MONOCHROME' | 'DUOTONE' | 'GLOW';
  accentHex: string;
}> = [
  {
    packageName: 'app.aether.pack.aurora_line',
    label: 'Crisp Line',
    iconCount: 24,
    style: 'MONOCHROME',
    accentHex: '#F2F2F4',
  },
  {
    packageName: 'app.aether.pack.slate_mono',
    label: 'Slate Mono',
    iconCount: 24,
    style: 'MONOCHROME',
    accentHex: '#94A3B8',
  },
  {
    packageName: 'app.aether.pack.iris_duotone',
    label: 'Tonal Surface',
    iconCount: 24,
    style: 'DUOTONE',
    accentHex: '#A1A1AA',
  },
];
