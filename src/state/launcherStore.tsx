import React, { createContext, useCallback, useContext, useEffect, useMemo, useState } from 'react';
import {
  ACCENT_PALETTES,
  type AetherBackup,
  APP_VERSION,
  type AppEntry,
  type AppUsageStat,
  CURRENT_BACKUP_SCHEMA_VERSION,
  DEFAULT_GESTURES,
  DEFAULT_PREFERENCES,
  type DownloadableFontSpec,
  type FolderInfo,
  type GestureActionType,
  type GestureBinding,
  type GestureTrigger,
  type LauncherPreferences,
  type LauncherScreen,
  type ManagedFontRecord,
  type QuickActionItem,
  type SettingsPage,
  type WallpaperApplyTarget,
  type WallpaperLibraryItem,
  WallpaperPresets,
  type WallpaperScaleMode,
  type WallpaperScrimTone,
  type WallpaperTarget,
  type WeatherLocation,
  type WeatherSnapshot,
  type HomeWidgetConfig,
  type HomeWidgetInstance,
  type HomeWidgetSize,
  type HomeWidgetType,
} from '../models/types';
import { INITIAL_APPS, INITIAL_FOLDERS, INITIAL_NOTIFICATION_COUNTS } from '../data/defaultApps';
import { buildSearchIndex, type IndexedApp, searchIndexedApps } from '../domain/fuzzySearch';
import { encodeBackup } from '../domain/backupCodec';
import { ensureContrastHex } from './colorExtract';
import { normalizeText } from '../domain/textNormalizer';
import { fetchLiveWeather, isWeatherCacheFresh } from '../domain/weatherService';
import { reorderWidgets } from '../domain/searchHighlight';
import { FontManager, injectGoogleFontStylesheet } from '../engine/fontManager';
import { IconPackManager } from '../engine/iconPackManager';
import { ThemeSynchronizer } from '../engine/themeSynchronizer';
import {
  type AetherNowState,
  cycleHomeDisplayMode,
  DEFAULT_PROFILES,
  type LauncherProfile,
  type ProfileId,
} from '../domain/aetherFeatures';

const STORAGE_KEY = 'aether_launcher_state_v1';

export interface WallpaperPreviewSession {
  wallpaperId: string;
  libraryItem?: WallpaperLibraryItem;
  dataUrl?: string;
  target: WallpaperTarget;
  accentHex?: string | null;
  secondaryHex?: string | null;
  displayName?: string;
}

interface PersistedState {
  prefs: LauncherPreferences;
  apps: AppEntry[];
  folders: FolderInfo[];
  gestures: GestureBinding[];
  usageStats: Record<string, AppUsageStat>;
  wallpaperLibrary: WallpaperLibraryItem[];
  managedFonts: ManagedFontRecord[];
  weatherSnapshot: WeatherSnapshot | null;
}

function loadPersistedState(): PersistedState {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) {
      const parsed = JSON.parse(raw) as Partial<PersistedState>;
      const mergedPrefs: LauncherPreferences = {
        ...DEFAULT_PREFERENCES,
        ...(parsed.prefs ?? {}),
        homeWidgets: Array.isArray(parsed.prefs?.homeWidgets)
          ? parsed.prefs.homeWidgets
          : DEFAULT_PREFERENCES.homeWidgets,
        quickActions:
          Array.isArray(parsed.prefs?.quickActions) && parsed.prefs.quickActions.length > 0
            ? parsed.prefs.quickActions
            : DEFAULT_PREFERENCES.quickActions,
        settingsUsageCounts:
          parsed.prefs?.settingsUsageCounts && typeof parsed.prefs.settingsUsageCounts === 'object'
            ? parsed.prefs.settingsUsageCounts
            : {},
      };
      const apps = Array.isArray(parsed.apps) && parsed.apps.length > 0 ? parsed.apps : INITIAL_APPS;
      const folders = Array.isArray(parsed.folders) ? parsed.folders : INITIAL_FOLDERS;
      const gestures =
        Array.isArray(parsed.gestures) && parsed.gestures.length > 0 ? parsed.gestures : DEFAULT_GESTURES;
      return {
        prefs: mergedPrefs,
        apps,
        folders,
        gestures,
        usageStats: parsed.usageStats ?? {},
        wallpaperLibrary: Array.isArray(parsed.wallpaperLibrary) ? parsed.wallpaperLibrary : [],
        managedFonts: Array.isArray(parsed.managedFonts) ? parsed.managedFonts : [],
        weatherSnapshot: parsed.weatherSnapshot ?? null,
      };
    }
  } catch {
    // Fallback cleanly to defaults
  }
  return {
    prefs: DEFAULT_PREFERENCES,
    apps: INITIAL_APPS,
    folders: INITIAL_FOLDERS,
    gestures: DEFAULT_GESTURES,
    usageStats: {},
    wallpaperLibrary: [],
    managedFonts: [],
    weatherSnapshot: null,
  };
}

export interface LauncherContextValue {
  screen: LauncherScreen;
  setScreen: (screen: LauncherScreen) => void;
  settingsPage: SettingsPage;
  setSettingsPage: (page: SettingsPage) => void;
  openSettingsAt: (page?: SettingsPage) => void;

  prefs: LauncherPreferences;
  updatePrefs: (patch: Partial<LauncherPreferences>) => void;
  isDarkTheme: boolean;
  activeAccentHex: string;
  activeSecondaryHex: string;

  apps: AppEntry[];
  favorites: AppEntry[];
  folders: FolderInfo[];
  gestures: GestureBinding[];
  usageStats: Record<string, AppUsageStat>;
  notificationCounts: Record<string, number>;
  searchIndex: IndexedApp[];
  wallpaperLibrary: WallpaperLibraryItem[];
  managedFonts: ManagedFontRecord[];

  wallpaperPreview: WallpaperPreviewSession | null;
  setWallpaperPreview: (session: WallpaperPreviewSession | null) => void;

  toastMessage: string | null;
  showToast: (msg: string) => void;

  // App operations
  launchApp: (app: AppEntry, queryText?: string) => void;
  launchAppByKey: (key: string | null | undefined) => boolean;
  togglePinHome: (appKey: string) => void;
  togglePinDrawer: (appKey: string) => void;
  toggleHidden: (appKey: string) => void;
  setAppCustomLabel: (appKey: string, label: string | null) => void;
  persistFavoriteOrder: (orderedKeys: string[]) => void;
  clearNotificationDot: (packageName: string) => void;

  // Folder operations
  createFolder: (title: string, initialAppKey?: string) => FolderInfo;
  renameFolder: (folderId: number, newTitle: string) => void;
  deleteFolder: (folderId: number) => void;
  addAppToFolder: (folderId: number, appKey: string) => void;
  removeAppFromFolder: (folderId: number, appKey: string) => void;
  reorderFolderApps: (folderId: number, orderedKeys: string[]) => void;

  // Search history
  recordSearchQuery: (q: string) => void;
  removeSearchQuery: (q: string) => void;
  clearSearchHistory: () => void;
  runSearch: (query: string, includeHidden?: boolean, maxResults?: number) => ReturnType<typeof searchIndexedApps>;

  // Phase 8: Smart home widgets
  addHomeWidget: (type: HomeWidgetType) => HomeWidgetInstance;
  removeHomeWidget: (id: string) => void;
  updateHomeWidget: (
    id: string,
    patch: { size?: HomeWidgetSize; span?: 'HALF' | 'FULL'; config?: Partial<HomeWidgetConfig> },
  ) => void;
  moveHomeWidget: (id: string, delta: number) => void;

  // Phase 8: Live weather (Open-Meteo, zero fake data)
  weatherSnapshot: WeatherSnapshot | null;
  weatherLoading: boolean;
  weatherError: string | null;
  weatherPermissionState: 'idle' | 'granted' | 'denied' | 'unsupported';
  refreshWeather: (force?: boolean) => Promise<void>;
  requestGpsWeatherLocation: () => void;
  setManualWeatherLocation: (location: WeatherLocation) => Promise<void>;
  clearWeatherLocation: () => void;

  // Phase 8: Quick actions & shortcuts
  addQuickAction: (item: Omit<QuickActionItem, 'id'>) => void;
  removeQuickAction: (id: string) => void;
  moveQuickAction: (id: string, delta: number) => void;
  executeQuickAction: (item: QuickActionItem) => void;

  // Gestures
  setGestureBinding: (trigger: GestureTrigger, actionType: GestureActionType, actionTarget?: string | null) => void;
  resetGestures: () => void;
  executeGesture: (trigger: GestureTrigger, fallback: GestureActionType) => void;

  // Wallpapers
  addWallpaperToLibrary: (item: WallpaperLibraryItem) => void;
  deleteLibraryWallpaper: (id: string) => void;
  applyWallpaperPreview: (params: {
    applyTarget: WallpaperApplyTarget;
    scaleMode: WallpaperScaleMode;
    zoom: number;
    offsetX: number;
    offsetY: number;
    scrimAlpha: number;
    scrimTone: WallpaperScrimTone;
    blurDp: number;
    opacity: number;
    gradientVignetteEnabled: boolean;
    textShadowEnabled: boolean;
  }) => void;
  resetWallpaperToDefault: (target: WallpaperTarget) => void;
  getWallpaperDataUrl: (target: WallpaperTarget) => string | null;

  // Fonts & Icon Packs (Phase X)
  activeIconPackVersion: number;
  applyIconPack: (packId: string | null, label?: string) => Promise<void>;
  importIconPackZip: (file: File) => Promise<void>;
  deleteImportedIconPack: (id: string) => Promise<void>;
  restoreDefaultIcons: () => void;
  downloadGoogleFont: (spec: DownloadableFontSpec) => Promise<void>;
  importCustomFontFile: (file: File) => Promise<void>;
  renameManagedFont: (id: string, newName: string) => void;
  deleteManagedFont: (id: string) => void;
  applyManagedFont: (record: ManagedFontRecord) => void;
  restoreDefaultFont: () => void;

  // Backup & Reset
  exportBackupJson: () => string;
  restoreBackup: (backup: AetherBackup) => void;
  resetAllToDefaults: () => void;

  // Device battery (live when supported)
  batteryPercent: number | null;
  batteryCharging: boolean;

  // Aether reference features: profiles, Aether Now, Focus timer, Media, App Context, Vault
  profiles: LauncherProfile[];
  activeProfile: LauncherProfile;
  switchProfile: (id: ProfileId) => void;
  cycleHomeMode: () => void;
  cycleAetherNow: () => void;
  focusTimerActive: boolean;
  focusRemainingSeconds: number;
  startFocusTimer: (minutes?: number) => void;
  toggleFocusTimer: () => void;
  resetFocusTimer: () => void;
  mediaPlaying: boolean;
  toggleMediaPlaying: () => void;
  appContextTarget: AppEntry | null;
  openAppContext: (app: AppEntry) => void;
  closeAppContext: () => void;
  openFolderId: number | null;
  setOpenFolderId: (id: number | null) => void;
}

const globalForCtx = globalThis as typeof globalThis & {
  __aetherLauncherCtx?: React.Context<LauncherContextValue | null>;
};
const LauncherContext =
  globalForCtx.__aetherLauncherCtx ??
  (globalForCtx.__aetherLauncherCtx = createContext<LauncherContextValue | null>(null));

export function LauncherProvider({ children }: { children: React.ReactNode }) {
  const [state, setState] = useState<PersistedState>(() => loadPersistedState());
  const [screen, setScreen] = useState<LauncherScreen>(() =>
    state.prefs.onboardingCompleted ? 'home' : 'onboarding',
  );
  const [settingsPage, setSettingsPage] = useState<SettingsPage>('HUB');
  const [wallpaperPreview, setWallpaperPreview] = useState<WallpaperPreviewSession | null>(null);
  const [notificationCounts, setNotificationCounts] = useState<Record<string, number>>(
    INITIAL_NOTIFICATION_COUNTS,
  );
  const [toastMessage, setToastMessage] = useState<string | null>(null);
  const [activeIconPackVersion, setActiveIconPackVersion] = useState(0);
  const [batteryPercent, setBatteryPercent] = useState<number | null>(null);
  const [batteryCharging, setBatteryCharging] = useState(false);
  const [focusTimerActive, setFocusTimerActive] = useState(false);
  const [focusRemainingSeconds, setFocusRemainingSeconds] = useState(
    () => (state.prefs.focusDurationMinutes || 45) * 60,
  );
  const [mediaPlaying, setMediaPlaying] = useState(false);
  const [appContextTarget, setAppContextTarget] = useState<AppEntry | null>(null);
  const [openFolderId, setOpenFolderId] = useState<number | null>(null);
  const [weatherLoading, setWeatherLoading] = useState(false);
  const [weatherError, setWeatherError] = useState<string | null>(null);
  const [weatherPermissionState, setWeatherPermissionState] = useState<
    'idle' | 'granted' | 'denied' | 'unsupported'
  >(() => (typeof navigator !== 'undefined' && 'geolocation' in navigator ? 'idle' : 'unsupported'));

  const [systemDark, setSystemDark] = useState<boolean>(() => {
    if (typeof window === 'undefined' || !window.matchMedia) return true;
    return window.matchMedia('(prefers-color-scheme: dark)').matches;
  });

  useEffect(() => {
    if (!window.matchMedia) return;
    const mq = window.matchMedia('(prefers-color-scheme: dark)');
    const handler = (e: MediaQueryListEvent) => setSystemDark(e.matches);
    mq.addEventListener('change', handler);
    return () => mq.removeEventListener('change', handler);
  }, []);

  // Optional live Battery API when available in browser
  useEffect(() => {
    const nav = navigator as Navigator & {
      getBattery?: () => Promise<{
        level: number;
        charging: boolean;
        addEventListener: (ev: string, fn: () => void) => void;
        removeEventListener: (ev: string, fn: () => void) => void;
      }>;
    };
    if (!nav.getBattery) return;
    let disposed = false;
    nav.getBattery().then((battery) => {
      if (disposed) return;
      const sync = () => {
        setBatteryPercent(Math.round(battery.level * 100));
        setBatteryCharging(battery.charging);
      };
      sync();
      battery.addEventListener('levelchange', sync);
      battery.addEventListener('chargingchange', sync);
    }).catch(() => {});
    return () => {
      disposed = true;
    };
  }, []);

  // Single battery-friendly countdown interval ONLY while a focus session is actively running
  useEffect(() => {
    if (!focusTimerActive) return;
    const id = window.setInterval(() => {
      setFocusRemainingSeconds((prev) => {
        if (prev <= 1) {
          setFocusTimerActive(false);
          setToastMessage('Focus session complete');
          return (state.prefs.focusDurationMinutes || 45) * 60;
        }
        return prev - 1;
      });
    }, 1000);
    return () => window.clearInterval(id);
  }, [focusTimerActive, state.prefs.focusDurationMinutes]);

  // Persist to localStorage whenever state changes
  useEffect(() => {
    try {
      localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
    } catch {
      // Gracefully ignore storage quota issues (e.g. very large imported wallpaper)
    }
  }, [state]);

  // Hydrate previously saved custom/downloaded fonts on mount via FontManager + LocalDatabase
  useEffect(() => {
    FontManager.hydrateManagedFonts(state.managedFonts).catch(() => {});
  }, []); // eslint-disable-line react-hooks/exhaustive-deps

  // Subscribe to IconPackManager updates & lazy-load ONLY the currently selected icon pack
  useEffect(() => {
    const unsub = IconPackManager.subscribe(() => {
      setActiveIconPackVersion((v) => v + 1);
    });
    return unsub;
  }, []);

  useEffect(() => {
    const packId = state.prefs.iconPackPackage;
    if (!packId || packId.startsWith('app.aether.pack.')) return;
    IconPackManager.loadPack(packId)
      .then((bundle) => {
        if (bundle) setActiveIconPackVersion((v) => v + 1);
      })
      .catch(() => {});
  }, [state.prefs.iconPackPackage]);

  const showToast = useCallback((msg: string) => {
    setToastMessage(msg);
  }, []);

  useEffect(() => {
    if (!toastMessage) return;
    const t = window.setTimeout(() => setToastMessage(null), 2400);
    return () => window.clearTimeout(t);
  }, [toastMessage]);

  const isDarkTheme = useMemo(() => {
    if (state.prefs.themePolarity === 'DARK') return true;
    if (state.prefs.themePolarity === 'LIGHT') return false;
    return systemDark;
  }, [state.prefs.themePolarity, systemDark]);

  const paletteDef = useMemo(
    () => ACCENT_PALETTES.find((p) => p.id === state.prefs.accentPalette) ?? ACCENT_PALETTES[0],
    [state.prefs.accentPalette],
  );

  const activeAccentHex = useMemo(() => {
    if (state.prefs.useWallpaperAccent && state.prefs.extractedAccentHex) {
      return ensureContrastHex(state.prefs.extractedAccentHex, isDarkTheme);
    }
    return isDarkTheme ? paletteDef.darkPrimary : paletteDef.lightPrimary;
  }, [state.prefs.useWallpaperAccent, state.prefs.extractedAccentHex, isDarkTheme, paletteDef]);

  const activeSecondaryHex = useMemo(() => {
    if (state.prefs.useWallpaperAccent && state.prefs.extractedSecondaryHex) {
      return ensureContrastHex(state.prefs.extractedSecondaryHex, isDarkTheme);
    }
    return isDarkTheme ? paletteDef.darkSecondary : paletteDef.lightSecondary;
  }, [state.prefs.useWallpaperAccent, state.prefs.extractedSecondaryHex, isDarkTheme, paletteDef]);

  // Sync Tailwind dark class + CSS variables on <html> via ThemeSynchronizer
  useEffect(() => {
    ThemeSynchronizer.sync({
      isDarkTheme,
      activeAccentHex,
      activeSecondaryHex,
      prefs: state.prefs,
      managedFonts: state.managedFonts,
    });
  }, [
    isDarkTheme,
    activeAccentHex,
    activeSecondaryHex,
    state.prefs,
    state.managedFonts,
  ]);

  const updatePrefs = useCallback((patch: Partial<LauncherPreferences>) => {
    setState((prev) => ({
      ...prev,
      prefs: { ...prev.prefs, ...patch },
    }));
  }, []);

  const openSettingsAt = useCallback((page: SettingsPage = 'HUB') => {
    setSettingsPage(page);
    setScreen('settings');
    if (page !== 'HUB') {
      setState((prev) => ({
        ...prev,
        prefs: {
          ...prev.prefs,
          settingsUsageCounts: {
            ...prev.prefs.settingsUsageCounts,
            [page]: (prev.prefs.settingsUsageCounts[page] ?? 0) + 1,
          },
        },
      }));
    }
  }, []);

  const searchIndex = useMemo(() => buildSearchIndex(state.apps), [state.apps]);

  const favorites = useMemo(
    () =>
      state.apps
        .filter((a) => a.isPinnedHome && !a.isHidden)
        .sort((a, b) => a.homeRank - b.homeRank),
    [state.apps],
  );

  const clearNotificationDot = useCallback((packageName: string) => {
    setNotificationCounts((prev) => {
      if (!prev[packageName]) return prev;
      const next = { ...prev };
      delete next[packageName];
      return next;
    });
  }, []);

  const recordSearchQuery = useCallback((q: string) => {
    const trimmed = q.trim();
    if (trimmed.length < 2) return;
    setState((prev) => {
      const next = [trimmed, ...prev.prefs.recentSearchQueries.filter((x) => x !== trimmed)].slice(0, 8);
      return { ...prev, prefs: { ...prev.prefs, recentSearchQueries: next } };
    });
  }, []);

  const removeSearchQuery = useCallback((q: string) => {
    setState((prev) => ({
      ...prev,
      prefs: {
        ...prev.prefs,
        recentSearchQueries: prev.prefs.recentSearchQueries.filter((x) => x !== q),
      },
    }));
  }, []);

  const clearSearchHistory = useCallback(() => {
    updatePrefs({ recentSearchQueries: [] });
    showToast('Search history cleared');
  }, [updatePrefs, showToast]);

  const runSearch = useCallback(
    (query: string, includeHidden = false, maxResults = 24) =>
      searchIndexedApps(
        query,
        searchIndex,
        state.usageStats,
        includeHidden,
        maxResults,
        state.prefs.searchHistoryBoost,
      ),
    [searchIndex, state.usageStats, state.prefs.searchHistoryBoost],
  );

  const launchApp = useCallback(
    (app: AppEntry, queryText?: string) => {
      if (queryText && queryText.trim().length >= 2) {
        recordSearchQuery(queryText);
      }
      setState((prev) => {
        const existing = prev.usageStats[app.key];
        return {
          ...prev,
          usageStats: {
            ...prev.usageStats,
            [app.key]: {
              appKey: app.key,
              launchCount: (existing?.launchCount ?? 0) + 1,
              lastLaunchedMs: Date.now(),
            },
          },
        };
      });
      clearNotificationDot(app.packageName);

      if (app.key === 'aether' || app.key === 'settings') {
        openSettingsAt('HUB');
        return;
      }
      if (app.key === 'calendar') {
        setScreen('widgets');
        return;
      }
      const label = app.customLabel?.trim() || app.label;
      showToast(`Opened ${label} · ${app.packageName}`);
    },
    [recordSearchQuery, clearNotificationDot, openSettingsAt, showToast],
  );

  const launchAppByKey = useCallback(
    (key: string | null | undefined) => {
      if (!key) return false;
      const app = state.apps.find((a) => a.key === key);
      if (!app) return false;
      launchApp(app);
      return true;
    },
    [state.apps, launchApp],
  );

  const togglePinHome = useCallback(
    (appKey: string) => {
      setState((prev) => {
        const maxRank = prev.apps.reduce((m, a) => (a.isPinnedHome ? Math.max(m, a.homeRank) : m), -1);
        return {
          ...prev,
          apps: prev.apps.map((a) => {
            if (a.key !== appKey) return a;
            if (a.isPinnedHome) return { ...a, isPinnedHome: false, homeRank: -1 };
            return { ...a, isPinnedHome: true, isHidden: false, homeRank: maxRank + 1 };
          }),
        };
      });
    },
    [],
  );

  const togglePinDrawer = useCallback((appKey: string) => {
    setState((prev) => {
      const maxRank = prev.apps.reduce((m, a) => (a.isPinnedDrawer ? Math.max(m, a.drawerRank) : m), -1);
      return {
        ...prev,
        apps: prev.apps.map((a) => {
          if (a.key !== appKey) return a;
          if (a.isPinnedDrawer) return { ...a, isPinnedDrawer: false, drawerRank: -1 };
          return { ...a, isPinnedDrawer: true, drawerRank: maxRank + 1 };
        }),
      };
    });
  }, []);

  const toggleHidden = useCallback((appKey: string) => {
    setState((prev) => ({
      ...prev,
      apps: prev.apps.map((a) =>
        a.key === appKey ? { ...a, isHidden: !a.isHidden, isPinnedHome: !a.isHidden ? false : a.isPinnedHome } : a,
      ),
    }));
  }, []);

  const setAppCustomLabel = useCallback((appKey: string, label: string | null) => {
    const trimmed = label?.trim() || null;
    setState((prev) => ({
      ...prev,
      apps: prev.apps.map((a) => {
        if (a.key !== appKey) return a;
        const effective = trimmed ?? a.label;
        return { ...a, customLabel: trimmed, normalizedLabel: normalizeText(effective) };
      }),
    }));
  }, []);

  const persistFavoriteOrder = useCallback((orderedKeys: string[]) => {
    const rankMap = new Map(orderedKeys.map((k, i) => [k, i]));
    setState((prev) => ({
      ...prev,
      apps: prev.apps.map((a) => {
        const r = rankMap.get(a.key);
        return r !== undefined ? { ...a, homeRank: r, isPinnedHome: true } : a;
      }),
    }));
  }, []);

  const createFolder = useCallback((title: string, initialAppKey?: string): FolderInfo => {
    const newFolder: FolderInfo = {
      id: Date.now(),
      title: title.trim() || 'Folder',
      homeRank: state.folders.length,
      itemKeys: initialAppKey ? [initialAppKey] : [],
    };
    setState((prev) => ({
      ...prev,
      folders: [...prev.folders, newFolder],
    }));
    return newFolder;
  }, [state.folders.length]);

  const renameFolder = useCallback((folderId: number, newTitle: string) => {
    const trimmed = newTitle.trim();
    if (!trimmed) return;
    setState((prev) => ({
      ...prev,
      folders: prev.folders.map((f) => (f.id === folderId ? { ...f, title: trimmed } : f)),
    }));
  }, []);

  const deleteFolder = useCallback((folderId: number) => {
    setState((prev) => ({
      ...prev,
      folders: prev.folders.filter((f) => f.id !== folderId),
    }));
  }, []);

  const addAppToFolder = useCallback((folderId: number, appKey: string) => {
    setState((prev) => ({
      ...prev,
      folders: prev.folders.map((f) =>
        f.id === folderId && !f.itemKeys.includes(appKey)
          ? { ...f, itemKeys: [...f.itemKeys, appKey] }
          : f,
      ),
    }));
  }, []);

  const removeAppFromFolder = useCallback((folderId: number, appKey: string) => {
    setState((prev) => ({
      ...prev,
      folders: prev.folders.map((f) =>
        f.id === folderId ? { ...f, itemKeys: f.itemKeys.filter((k) => k !== appKey) } : f,
      ),
    }));
  }, []);

  const reorderFolderApps = useCallback((folderId: number, orderedKeys: string[]) => {
    setState((prev) => ({
      ...prev,
      folders: prev.folders.map((f) => (f.id === folderId ? { ...f, itemKeys: orderedKeys } : f)),
    }));
  }, []);

  const setGestureBinding = useCallback(
    (trigger: GestureTrigger, actionType: GestureActionType, actionTarget: string | null = null) => {
      setState((prev) => {
        const exists = prev.gestures.some((g) => g.trigger === trigger);
        const nextGestures = exists
          ? prev.gestures.map((g) =>
              g.trigger === trigger ? { trigger, actionType, actionTarget } : g,
            )
          : [...prev.gestures, { trigger, actionType, actionTarget }];
        return { ...prev, gestures: nextGestures };
      });
    },
    [],
  );

  const resetGestures = useCallback(() => {
    setState((prev) => ({ ...prev, gestures: DEFAULT_GESTURES }));
    showToast('Gestures reset to defaults');
  }, [showToast]);

  const executeGesture = useCallback(
    (trigger: GestureTrigger, fallback: GestureActionType) => {
      const binding = state.gestures.find((g) => g.trigger === trigger);
      const action = binding?.actionType ?? fallback;
      if (action === 'NONE') return;
      switch (action) {
        case 'OPEN_APP_DRAWER':
          setScreen('drawer');
          break;
        case 'EXPAND_NOTIFICATIONS':
          showToast('Notification shade action triggered');
          break;
        case 'OPEN_QUICK_SETTINGS':
          showToast('Quick Settings action triggered');
          break;
        case 'OPEN_SEARCH':
          setScreen('search');
          break;
        case 'OPEN_WIDGETS':
          setScreen('widgets');
          break;
        case 'OPEN_SETTINGS':
        case 'LOCK_SCREEN':
          openSettingsAt('HUB');
          break;
        case 'LAUNCH_APP':
          if (!launchAppByKey(binding?.actionTarget)) setScreen('drawer');
          break;
      }
    },
    [state.gestures, showToast, openSettingsAt, launchAppByKey],
  );

  const addHomeWidget = useCallback(
    (type: HomeWidgetType): HomeWidgetInstance => {
      const defaultConfig: HomeWidgetConfig =
        type === 'CLOCK'
          ? {
              showDate: true,
              clockStyle: state.prefs.homeClockStyle,
              use24Hour: state.prefs.homeClockUse24Hour,
              clockScale: 0.72,
            }
          : type === 'WEATHER'
            ? { tempUnit: state.prefs.weatherTempUnit }
            : type === 'FOCUS_TIMER'
              ? { timerPresetMinutes: 25 }
              : {};
      const widget: HomeWidgetInstance = {
        id: `hw_${type.toLowerCase()}_${Date.now()}`,
        type,
        size: type === 'CALENDAR' ? 'EXPANDED' : 'REGULAR',
        span: 'FULL',
        order: state.prefs.homeWidgets.length,
        config: defaultConfig,
      };
      setState((prev) => ({
        ...prev,
        prefs: {
          ...prev.prefs,
          homeWidgets: [...prev.prefs.homeWidgets, widget],
        },
      }));
      showToast('Widget added to Home');
      return widget;
    },
    [state.prefs.homeClockStyle, state.prefs.homeClockUse24Hour, state.prefs.weatherTempUnit, state.prefs.homeWidgets.length, showToast],
  );

  const removeHomeWidget = useCallback(
    (id: string) => {
      setState((prev) => ({
        ...prev,
        prefs: {
          ...prev.prefs,
          homeWidgets: prev.prefs.homeWidgets
            .filter((w) => w.id !== id)
            .map((w, i) => ({ ...w, order: i })),
        },
      }));
      showToast('Widget removed');
    },
    [showToast],
  );

  const updateHomeWidget = useCallback(
    (
      id: string,
      patch: { size?: HomeWidgetSize; span?: 'HALF' | 'FULL'; config?: Partial<HomeWidgetConfig> },
    ) => {
      setState((prev) => ({
        ...prev,
        prefs: {
          ...prev.prefs,
          homeWidgets: prev.prefs.homeWidgets.map((w) =>
            w.id === id
              ? {
                  ...w,
                  size: patch.size ?? w.size,
                  span: patch.span ?? w.span,
                  config: patch.config ? { ...w.config, ...patch.config } : w.config,
                }
              : w,
          ),
        },
      }));
    },
    [],
  );

  const moveHomeWidget = useCallback((id: string, delta: number) => {
    setState((prev) => ({
      ...prev,
      prefs: {
        ...prev.prefs,
        homeWidgets: reorderWidgets(prev.prefs.homeWidgets, id, delta),
      },
    }));
  }, []);

  const refreshWeatherForLocation = useCallback(
    async (loc: WeatherLocation, force = false) => {
      if (
        !force &&
        isWeatherCacheFresh(state.weatherSnapshot, loc, Date.now())
      ) {
        return;
      }
      setWeatherLoading(true);
      setWeatherError(null);
      try {
        const snapshot = await fetchLiveWeather(loc);
        setState((prev) => ({ ...prev, weatherSnapshot: snapshot }));
      } catch (err) {
        setWeatherError(
          err instanceof Error ? err.message : 'Unable to fetch weather right now.',
        );
      } finally {
        setWeatherLoading(false);
      }
    },
    [state.weatherSnapshot],
  );

  const refreshWeather = useCallback(
    async (force = false) => {
      if (!state.prefs.weatherLocation) return;
      await refreshWeatherForLocation(state.prefs.weatherLocation, force);
    },
    [state.prefs.weatherLocation, refreshWeatherForLocation],
  );

  const setManualWeatherLocation = useCallback(
    async (location: WeatherLocation) => {
      setState((prev) => ({
        ...prev,
        prefs: { ...prev.prefs, weatherLocation: location },
      }));
      await refreshWeatherForLocation(location, true);
    },
    [refreshWeatherForLocation],
  );

  const requestGpsWeatherLocation = useCallback(() => {
    if (typeof navigator === 'undefined' || !('geolocation' in navigator)) {
      setWeatherPermissionState('unsupported');
      setWeatherError('Location access is not supported in this browser. Select a city manually.');
      return;
    }
    setWeatherLoading(true);
    setWeatherError(null);
    navigator.geolocation.getCurrentPosition(
      (pos) => {
        setWeatherPermissionState('granted');
        const loc: WeatherLocation = {
          name: 'Current Location',
          latitude: Number(pos.coords.latitude.toFixed(3)),
          longitude: Number(pos.coords.longitude.toFixed(3)),
          source: 'GPS',
        };
        setState((prev) => ({
          ...prev,
          prefs: { ...prev.prefs, weatherLocation: loc },
        }));
        fetchLiveWeather(loc)
          .then((snapshot) => {
            setState((prev) => ({ ...prev, weatherSnapshot: snapshot }));
          })
          .catch((err) => {
            setWeatherError(
              err instanceof Error ? err.message : 'Unable to fetch weather for your location.',
            );
          })
          .finally(() => setWeatherLoading(false));
      },
      (err) => {
        setWeatherLoading(false);
        setWeatherPermissionState(err.code === err.PERMISSION_DENIED ? 'denied' : 'idle');
        setWeatherError(
          err.code === err.PERMISSION_DENIED
            ? 'Location permission denied. Choose a city manually below.'
            : 'Could not determine your location. Choose a city manually below.',
        );
      },
      { enableHighAccuracy: false, timeout: 10_000, maximumAge: 600_000 },
    );
  }, []);

  const clearWeatherLocation = useCallback(() => {
    setState((prev) => ({
      ...prev,
      weatherSnapshot: null,
      prefs: { ...prev.prefs, weatherLocation: null },
    }));
    setWeatherError(null);
  }, []);

  // Lifecycle-aware weather refresh ONLY when tab is visible and cache is stale (zero polling loop)
  useEffect(() => {
    const syncIfStale = () => {
      if (document.visibilityState !== 'visible') return;
      if (!state.prefs.weatherLocation) return;
      if (!isWeatherCacheFresh(state.weatherSnapshot, state.prefs.weatherLocation, Date.now())) {
        refreshWeatherForLocation(state.prefs.weatherLocation, false).catch(() => {});
      }
    };
    syncIfStale();
    document.addEventListener('visibilitychange', syncIfStale);
    return () => document.removeEventListener('visibilitychange', syncIfStale);
    // eslint-disable-next-line react-hooks/exhaustive-deps
  }, [state.prefs.weatherLocation?.latitude, state.prefs.weatherLocation?.longitude]);

  const addQuickAction = useCallback(
    (item: Omit<QuickActionItem, 'id'>) => {
      const nextItem: QuickActionItem = { ...item, id: `qa_${Date.now()}` };
      setState((prev) => ({
        ...prev,
        prefs: {
          ...prev.prefs,
          quickActions: [...prev.prefs.quickActions, nextItem].slice(0, 8),
        },
      }));
      showToast(`Added "${item.label}" action`);
    },
    [showToast],
  );

  const removeQuickAction = useCallback((id: string) => {
    setState((prev) => ({
      ...prev,
      prefs: {
        ...prev.prefs,
        quickActions: prev.prefs.quickActions.filter((a) => a.id !== id),
      },
    }));
  }, []);

  const moveQuickAction = useCallback((id: string, delta: number) => {
    setState((prev) => {
      const list = [...prev.prefs.quickActions];
      const idx = list.findIndex((a) => a.id === id);
      if (idx < 0) return prev;
      const target = idx + delta;
      if (target < 0 || target >= list.length) return prev;
      const [moved] = list.splice(idx, 1);
      list.splice(target, 0, moved);
      return { ...prev, prefs: { ...prev.prefs, quickActions: list } };
    });
  }, []);

  const executeQuickAction = useCallback(
    (item: QuickActionItem) => {
      switch (item.kind) {
        case 'OPEN_SEARCH':
          setScreen('search');
          break;
        case 'OPEN_DRAWER':
          setScreen('drawer');
          break;
        case 'OPEN_WIDGETS':
          setScreen('widgets');
          break;
        case 'OPEN_SETTINGS':
          openSettingsAt('HUB');
          break;
        case 'OPEN_SETTINGS_PAGE':
          openSettingsAt((item.target as SettingsPage) || 'HUB');
          break;
        case 'OPEN_APP':
          if (!launchAppByKey(item.target)) showToast('Selected app not found');
          break;
        case 'OPEN_FOLDER':
          setScreen('home');
          showToast(`Open "${item.label}" on Home`);
          break;
      }
    },
    [openSettingsAt, launchAppByKey, showToast],
  );

  const addWallpaperToLibrary = useCallback((item: WallpaperLibraryItem) => {
    setState((prev) => ({
      ...prev,
      wallpaperLibrary: [item, ...prev.wallpaperLibrary],
    }));
  }, []);

  const deleteLibraryWallpaper = useCallback((id: string) => {
    setState((prev) => {
      const nextLib = prev.wallpaperLibrary.filter((w) => w.id !== id);
      const p = { ...prev.prefs };
      if (p.activeWallpaperLibraryId === id) {
        p.activeWallpaperLibraryId = null;
        p.wallpaperId = WallpaperPresets.DEFAULT;
      }
      if (p.drawerActiveWallpaperLibraryId === id) {
        p.drawerActiveWallpaperLibraryId = null;
        p.drawerWallpaperId = WallpaperPresets.MIDNIGHT_IRIS;
      }
      p.recentWallpaperIds = p.recentWallpaperIds.filter((x) => x !== id);
      return { ...prev, wallpaperLibrary: nextLib, prefs: p };
    });
  }, []);

  const applyWallpaperPreview = useCallback(
    (params: {
      applyTarget: WallpaperApplyTarget;
      scaleMode: WallpaperScaleMode;
      zoom: number;
      offsetX: number;
      offsetY: number;
      scrimAlpha: number;
      scrimTone: WallpaperScrimTone;
      blurDp: number;
      opacity: number;
      gradientVignetteEnabled: boolean;
      textShadowEnabled: boolean;
    }) => {
      if (!wallpaperPreview) return;
      const { wallpaperId, libraryItem, accentHex, secondaryHex } = wallpaperPreview;
      const libId = libraryItem?.id ?? null;
      const recentId = libId ?? wallpaperId;

      setState((prev) => {
        const nextPrefs: LauncherPreferences = {
          ...prev.prefs,
          gradientVignetteEnabled: params.gradientVignetteEnabled,
          textShadowEnabled: params.textShadowEnabled,
          recentWallpaperIds: [recentId, ...prev.prefs.recentWallpaperIds.filter((x) => x !== recentId)].slice(0, 8),
        };

        if (accentHex) {
          nextPrefs.extractedAccentHex = accentHex;
          nextPrefs.extractedSecondaryHex = secondaryHex ?? accentHex;
        }

        const applyHome = params.applyTarget === 'HOME' || params.applyTarget === 'BOTH';
        const applyDrawer = params.applyTarget === 'DRAWER' || params.applyTarget === 'BOTH';

        if (applyHome) {
          nextPrefs.wallpaperId = libId ? WallpaperPresets.GALLERY : wallpaperId;
          nextPrefs.activeWallpaperLibraryId = libId;
          nextPrefs.wallpaperScaleMode = params.scaleMode;
          nextPrefs.wallpaperZoom = params.zoom;
          nextPrefs.wallpaperOffsetX = params.offsetX;
          nextPrefs.wallpaperOffsetY = params.offsetY;
          nextPrefs.scrimAlpha = params.scrimAlpha;
          nextPrefs.scrimTone = params.scrimTone;
          nextPrefs.wallpaperBlurDp = params.blurDp;
          nextPrefs.wallpaperOpacity = params.opacity;
          nextPrefs.customWallpaperVersion = Date.now();
        }
        if (applyDrawer) {
          nextPrefs.drawerSameAsHome = false;
          nextPrefs.drawerWallpaperId = libId ? WallpaperPresets.GALLERY : wallpaperId;
          nextPrefs.drawerActiveWallpaperLibraryId = libId;
          nextPrefs.drawerWallpaperScaleMode = params.scaleMode;
          nextPrefs.drawerWallpaperZoom = params.zoom;
          nextPrefs.drawerWallpaperOffsetX = params.offsetX;
          nextPrefs.drawerWallpaperOffsetY = params.offsetY;
          nextPrefs.drawerScrimAlpha = params.scrimAlpha;
          nextPrefs.drawerScrimTone = params.scrimTone;
          nextPrefs.drawerWallpaperBlurDp = params.blurDp;
          nextPrefs.drawerWallpaperOpacity = params.opacity;
          nextPrefs.drawerCustomWallpaperVersion = Date.now();
        }

        return { ...prev, prefs: nextPrefs };
      });
      setWallpaperPreview(null);
      showToast(`Wallpaper applied to ${params.applyTarget.toLowerCase()}`);
    },
    [wallpaperPreview, showToast],
  );

  const resetWallpaperToDefault = useCallback(
    (target: WallpaperTarget) => {
      if (target === 'HOME') {
        updatePrefs({
          wallpaperId: WallpaperPresets.DEFAULT,
          activeWallpaperLibraryId: null,
          wallpaperScaleMode: 'CROP',
          wallpaperZoom: 1,
          wallpaperOffsetX: 0,
          wallpaperOffsetY: 0,
          scrimAlpha: 0.15,
          scrimTone: 'AUTO',
          wallpaperBlurDp: 0,
          wallpaperOpacity: 1,
        });
      } else {
        updatePrefs({
          drawerSameAsHome: true,
          drawerWallpaperId: WallpaperPresets.MIDNIGHT_IRIS,
          drawerActiveWallpaperLibraryId: null,
          drawerWallpaperScaleMode: 'CROP',
          drawerWallpaperZoom: 1,
          drawerWallpaperOffsetX: 0,
          drawerWallpaperOffsetY: 0,
          drawerScrimAlpha: 0.42,
          drawerScrimTone: 'AUTO',
          drawerWallpaperBlurDp: 0,
          drawerWallpaperOpacity: 1,
        });
      }
      showToast(`${target === 'HOME' ? 'Home' : 'Drawer'} wallpaper reset`);
    },
    [updatePrefs, showToast],
  );

  const getWallpaperDataUrl = useCallback(
    (target: WallpaperTarget): string | null => {
      const libId =
        target === 'HOME'
          ? state.prefs.activeWallpaperLibraryId
          : state.prefs.drawerSameAsHome
            ? state.prefs.activeWallpaperLibraryId
            : state.prefs.drawerActiveWallpaperLibraryId;
      if (!libId) return null;
      return state.wallpaperLibrary.find((item) => item.id === libId)?.dataUrl ?? null;
    },
    [state.prefs.activeWallpaperLibraryId, state.prefs.drawerSameAsHome, state.prefs.drawerActiveWallpaperLibraryId, state.wallpaperLibrary],
  );

  const downloadGoogleFont = useCallback(
    async (spec: DownloadableFontSpec) => {
      const cssUrl = `https://fonts.googleapis.com/css2?family=${spec.googleCssName}&display=swap`;
      injectGoogleFontStylesheet(spec.id, cssUrl);
      const record: ManagedFontRecord = {
        id: spec.id,
        displayName: spec.displayName,
        category: spec.category,
        source: 'DOWNLOADED',
        sourceLabel: spec.source,
        fontFamilyCss: spec.displayName,
        downloadUrl: cssUrl,
        sizeBytes: spec.approxSizeKb * 1024,
        isVariable: spec.isVariable,
        addedAtMs: Date.now(),
      };
      setState((prev) => {
        const exists = prev.managedFonts.some((f) => f.id === spec.id);
        return {
          ...prev,
          managedFonts: exists ? prev.managedFonts : [record, ...prev.managedFonts],
          prefs: {
            ...prev.prefs,
            fontFamily: 'CUSTOM',
            activeManagedFontId: spec.id,
            customFontName: spec.displayName,
            customFontVersion: Date.now(),
          },
        };
      });
      showToast(`Installed & applied ${spec.displayName}`);
    },
    [showToast],
  );

  const applyIconPack = useCallback(
    async (packId: string | null, label?: string) => {
      if (packId && !packId.startsWith('app.aether.pack.')) {
        await IconPackManager.loadPack(packId);
      }
      updatePrefs({ iconPackPackage: packId });
      setActiveIconPackVersion((v) => v + 1);
      showToast(label ? `Applied ${label} icon pack` : packId ? `Applied ${packId} icon pack` : 'Restored default icons');
    },
    [updatePrefs, showToast],
  );

  const importIconPackZip = useCallback(
    async (file: File) => {
      const entry = await IconPackManager.importZipPack(file);
      updatePrefs({ iconPackPackage: entry.id });
      setActiveIconPackVersion((v) => v + 1);
      showToast(`Imported & applied ${entry.name} (${entry.iconCount} icons)`);
    },
    [updatePrefs, showToast],
  );

  const deleteImportedIconPack = useCallback(
    async (id: string) => {
      await IconPackManager.deleteImportedPack(id);
      if (state.prefs.iconPackPackage === id) {
        updatePrefs({ iconPackPackage: IconPackManager.DEFAULT_PACK_ID });
      }
      setActiveIconPackVersion((v) => v + 1);
      showToast('Removed imported icon pack');
    },
    [state.prefs.iconPackPackage, updatePrefs, showToast],
  );

  const restoreDefaultIcons = useCallback(() => {
    updatePrefs({
      iconPackPackage: IconPackManager.DEFAULT_PACK_ID,
      iconPackMode: 'SYSTEM_ADAPTIVE',
      iconMaskShape: 'SQUIRCLE',
      iconAutoRecolorAccent: false,
      iconLabelScale: 1.0,
      iconOverrides: {},
    });
    setActiveIconPackVersion((v) => v + 1);
    showToast('Restored default Lucide icons');
  }, [updatePrefs, showToast]);

  const importCustomFontFile = useCallback(
    async (file: File) => {
      const record = await FontManager.importLocalFontFile(file);
      setState((prev) => ({
        ...prev,
        managedFonts: [record, ...prev.managedFonts],
        prefs: {
          ...prev.prefs,
          fontFamily: 'CUSTOM',
          activeManagedFontId: record.id,
          customFontName: record.displayName,
          customFontVersion: Date.now(),
        },
      }));
      showToast(`Imported & applied ${record.displayName}`);
    },
    [showToast],
  );

  const renameManagedFont = useCallback((id: string, newName: string) => {
    const trimmed = newName.trim();
    if (!trimmed) return;
    setState((prev) => ({
      ...prev,
      managedFonts: prev.managedFonts.map((f) => (f.id === id ? { ...f, displayName: trimmed } : f)),
      prefs:
        prev.prefs.activeManagedFontId === id
          ? { ...prev.prefs, customFontName: trimmed }
          : prev.prefs,
    }));
  }, []);

  const deleteManagedFont = useCallback(
    (id: string) => {
      if (state.prefs.activeManagedFontId === id) {
        showToast('Switch to another font before deleting the active font.');
        return;
      }
      FontManager.removeImportedFont(id).catch(() => {});
      setState((prev) => ({
        ...prev,
        managedFonts: prev.managedFonts.filter((f) => f.id !== id),
      }));
      showToast('Font removed');
    },
    [state.prefs.activeManagedFontId, showToast],
  );

  const applyManagedFont = useCallback(
    (record: ManagedFontRecord) => {
      FontManager.applyRecord(record).catch(() => {});
      updatePrefs({
        fontFamily: 'CUSTOM',
        activeManagedFontId: record.id,
        customFontName: record.displayName,
        customFontVersion: Date.now(),
      });
      showToast(`Applied ${record.displayName}`);
    },
    [updatePrefs, showToast],
  );

  const restoreDefaultFont = useCallback(() => {
    updatePrefs({
      fontFamily: FontManager.DEFAULT_FONT_ID,
      fontApplyScope: 'ALL',
      fontWeight: 'MEDIUM',
      fontLetterSpacingEm: 0,
      fontLineHeight: 1.45,
      fontScale: 1.0,
      activeManagedFontId: null,
    });
    showToast('Restored default Inter typography');
  }, [updatePrefs, showToast]);

  const exportBackupJson = useCallback((): string => {
    const backup: AetherBackup = {
      schemaVersion: CURRENT_BACKUP_SCHEMA_VERSION,
      appVersion: APP_VERSION,
      exportedAtIso: new Date().toISOString(),
      preferences: state.prefs,
      appCustomizations: state.apps
        .filter((a) => a.customLabel || a.isPinnedHome || a.isPinnedDrawer || a.isHidden)
        .map((a) => ({
          key: a.key,
          customLabel: a.customLabel,
          isPinnedHome: a.isPinnedHome,
          homeRank: a.homeRank,
          isPinnedDrawer: a.isPinnedDrawer,
          drawerRank: a.drawerRank,
          isHidden: a.isHidden,
        })),
      folders: state.folders.map((f) => ({
        title: f.title,
        homeRank: f.homeRank,
        itemKeys: f.itemKeys,
      })),
      gestures: state.gestures,
    };
    return encodeBackup(backup);
  }, [state.prefs, state.apps, state.folders, state.gestures]);

  const restoreBackup = useCallback(
    (backup: AetherBackup) => {
      setState((prev) => {
        const customMap = new Map(backup.appCustomizations.map((c) => [c.key, c]));
        const nextApps = prev.apps.map((app) => {
          const c = customMap.get(app.key);
          if (!c) return app;
          const label = c.customLabel?.trim() || null;
          return {
            ...app,
            customLabel: label,
            normalizedLabel: normalizeText(label ?? app.label),
            isPinnedHome: c.isPinnedHome,
            homeRank: c.homeRank,
            isPinnedDrawer: c.isPinnedDrawer,
            drawerRank: c.drawerRank,
            isHidden: c.isHidden,
          };
        });
        const nextFolders: FolderInfo[] = backup.folders.map((f, idx) => ({
          id: Date.now() + idx,
          title: f.title,
          homeRank: f.homeRank,
          itemKeys: f.itemKeys,
        }));
        return {
          ...prev,
          prefs: { ...DEFAULT_PREFERENCES, ...backup.preferences },
          apps: nextApps,
          folders: nextFolders,
          gestures: backup.gestures.length > 0 ? backup.gestures : prev.gestures,
        };
      });
      showToast('Backup restored successfully');
    },
    [showToast],
  );

  const resetAllToDefaults = useCallback(() => {
    setState({
      prefs: { ...DEFAULT_PREFERENCES, onboardingCompleted: true },
      apps: INITIAL_APPS,
      folders: INITIAL_FOLDERS,
      gestures: DEFAULT_GESTURES,
      usageStats: {},
      wallpaperLibrary: [],
      managedFonts: [],
      weatherSnapshot: null,
    });
    setNotificationCounts(INITIAL_NOTIFICATION_COUNTS);
    setWeatherError(null);
    showToast('Launcher reset to defaults');
  }, [showToast]);

  const activeProfile = useMemo(
    () =>
      DEFAULT_PROFILES.find((p) => p.id === state.prefs.activeProfileId) ??
      DEFAULT_PROFILES[1],
    [state.prefs.activeProfileId],
  );

  const switchProfile = useCallback(
    (id: ProfileId) => {
      const profile = DEFAULT_PROFILES.find((p) => p.id === id) ?? DEFAULT_PROFILES[0];
      updatePrefs({
        activeProfileId: profile.id,
        focusDistractionFree: profile.distractionFree,
        focusMonochrome: profile.monochrome,
        aetherNowMode: profile.aetherNowMode,
      });
      showToast(`Switched to ${profile.name} profile`);
    },
    [updatePrefs, showToast],
  );

  const cycleHomeMode = useCallback(() => {
    const next = cycleHomeDisplayMode(state.prefs.homeDisplayMode);
    updatePrefs({ homeDisplayMode: next });
  }, [state.prefs.homeDisplayMode, updatePrefs]);

  const cycleAetherNow = useCallback(() => {
    const order: AetherNowState[] = ['MORNING', 'WORKING', 'TRAVEL', 'MEDIA', 'BATTERY', 'IDLE', 'AUTO'];
    const idx = order.indexOf(state.prefs.aetherNowMode);
    const next = order[(idx + 1) % order.length];
    updatePrefs({ aetherNowMode: next });
  }, [state.prefs.aetherNowMode, updatePrefs]);

  const startFocusTimer = useCallback(
    (minutes?: number) => {
      const m = minutes ?? state.prefs.focusDurationMinutes ?? 45;
      updatePrefs({ focusDurationMinutes: m, focusDistractionFree: true });
      setFocusRemainingSeconds(m * 60);
      setFocusTimerActive(true);
      showToast(`Focus started · ${m}m`);
    },
    [state.prefs.focusDurationMinutes, updatePrefs, showToast],
  );

  const toggleFocusTimer = useCallback(() => {
    setFocusTimerActive((prev) => !prev);
  }, []);

  const resetFocusTimer = useCallback(() => {
    setFocusTimerActive(false);
    setFocusRemainingSeconds((state.prefs.focusDurationMinutes || 45) * 60);
  }, [state.prefs.focusDurationMinutes]);

  const toggleMediaPlaying = useCallback(() => {
    setMediaPlaying((prev) => !prev);
  }, []);

  const openAppContext = useCallback((app: AppEntry) => {
    setAppContextTarget(app);
  }, []);

  const closeAppContext = useCallback(() => {
    setAppContextTarget(null);
  }, []);

  const value: LauncherContextValue = {
    screen,
    setScreen,
    settingsPage,
    setSettingsPage,
    openSettingsAt,
    prefs: state.prefs,
    updatePrefs,
    isDarkTheme,
    activeAccentHex,
    activeSecondaryHex,
    apps: state.apps,
    favorites,
    folders: state.folders,
    gestures: state.gestures,
    usageStats: state.usageStats,
    notificationCounts,
    searchIndex,
    wallpaperLibrary: state.wallpaperLibrary,
    managedFonts: state.managedFonts,
    wallpaperPreview,
    setWallpaperPreview,
    toastMessage,
    showToast,
    launchApp,
    launchAppByKey,
    togglePinHome,
    togglePinDrawer,
    toggleHidden,
    setAppCustomLabel,
    persistFavoriteOrder,
    clearNotificationDot,
    createFolder,
    renameFolder,
    deleteFolder,
    addAppToFolder,
    removeAppFromFolder,
    reorderFolderApps,
    recordSearchQuery,
    removeSearchQuery,
    clearSearchHistory,
    runSearch,
    addHomeWidget,
    removeHomeWidget,
    updateHomeWidget,
    moveHomeWidget,
    weatherSnapshot: state.weatherSnapshot,
    weatherLoading,
    weatherError,
    weatherPermissionState,
    refreshWeather,
    requestGpsWeatherLocation,
    setManualWeatherLocation,
    clearWeatherLocation,
    addQuickAction,
    removeQuickAction,
    moveQuickAction,
    executeQuickAction,
    setGestureBinding,
    resetGestures,
    executeGesture,
    addWallpaperToLibrary,
    deleteLibraryWallpaper,
    applyWallpaperPreview,
    resetWallpaperToDefault,
    getWallpaperDataUrl,
    activeIconPackVersion,
    applyIconPack,
    importIconPackZip,
    deleteImportedIconPack,
    restoreDefaultIcons,
    downloadGoogleFont,
    importCustomFontFile,
    renameManagedFont,
    deleteManagedFont,
    applyManagedFont,
    restoreDefaultFont,
    exportBackupJson,
    restoreBackup,
    resetAllToDefaults,
    batteryPercent,
    batteryCharging,
    profiles: DEFAULT_PROFILES,
    activeProfile,
    switchProfile,
    cycleHomeMode,
    cycleAetherNow,
    focusTimerActive,
    focusRemainingSeconds,
    startFocusTimer,
    toggleFocusTimer,
    resetFocusTimer,
    mediaPlaying,
    toggleMediaPlaying,
    appContextTarget,
    openAppContext,
    closeAppContext,
    openFolderId,
    setOpenFolderId,
  };

  return <LauncherContext.Provider value={value}>{children}</LauncherContext.Provider>;
}

export function useLauncher(): LauncherContextValue {
  const ctx = useContext(LauncherContext);
  if (!ctx) throw new Error('useLauncher must be used within LauncherProvider');
  return ctx;
}
