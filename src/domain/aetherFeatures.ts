export type HomeDisplayMode = 'HYBRID' | 'ICON' | 'TYPOGRAPHY';

export type AetherNowState =
  | 'AUTO'
  | 'MORNING'
  | 'WORKING'
  | 'TRAVEL'
  | 'MEDIA'
  | 'BATTERY'
  | 'IDLE';

export type ProfileId = 'home' | 'work' | 'sleep' | 'travel';

export interface LauncherProfile {
  id: ProfileId;
  name: string;
  triggerLabel: string;
  summary: string;
  appKeys: string[];
  monochrome: boolean;
  distractionFree: boolean;
  aetherNowMode: AetherNowState;
}

export const DEFAULT_PROFILES: LauncherProfile[] = [
  {
    id: 'home',
    name: 'Home',
    triggerLabel: 'Home Wi-Fi',
    summary: 'Normal apps · Trigger: Home Wi-Fi',
    appKeys: ['messages', 'music', 'camera', 'chrome'],
    monochrome: false,
    distractionFree: false,
    aetherNowMode: 'MORNING',
  },
  {
    id: 'work',
    name: 'Work',
    triggerLabel: '09:00–17:00',
    summary: 'Calendar, mail, documents · 09:00–17:00',
    appKeys: ['calendar', 'gmail', 'files', 'notes'],
    monochrome: false,
    distractionFree: true,
    aetherNowMode: 'WORKING',
  },
  {
    id: 'sleep',
    name: 'Sleep',
    triggerLabel: '22:30 Schedule',
    summary: 'Minimal monochrome · 22:30',
    appKeys: ['clock', 'phone'],
    monochrome: true,
    distractionFree: true,
    aetherNowMode: 'IDLE',
  },
  {
    id: 'travel',
    name: 'Travel',
    triggerLabel: 'Transit / Car BT',
    summary: 'Maps, music, camera · Transit',
    appKeys: ['maps', 'music', 'camera'],
    monochrome: false,
    distractionFree: false,
    aetherNowMode: 'TRAVEL',
  },
];

export interface AetherNowContent {
  state: Exclude<AetherNowState, 'AUTO'>;
  label: string;
  primaryText: string;
  showMediaControls: boolean;
  hidden: boolean;
}

export function resolveAetherNow(params: {
  mode: AetherNowState;
  weatherText?: string | null;
  batteryPercent: number | null;
  batteryCharging: boolean;
  focusTimerActive: boolean;
  focusRemainingSeconds: number;
  mediaPlaying: boolean;
}): AetherNowContent {
  const effective: Exclude<AetherNowState, 'AUTO'> =
    params.mode === 'AUTO'
      ? params.focusTimerActive
        ? 'WORKING'
        : params.batteryPercent !== null && params.batteryPercent <= 20 && !params.batteryCharging
          ? 'BATTERY'
          : params.mediaPlaying
            ? 'MEDIA'
            : 'MORNING'
      : params.mode;

  switch (effective) {
    case 'IDLE':
      return {
        state: 'IDLE',
        label: 'Idle',
        primaryText: '',
        showMediaControls: false,
        hidden: true,
      };
    case 'WORKING': {
      const mm = String(Math.floor(params.focusRemainingSeconds / 60)).padStart(2, '0');
      const ss = String(params.focusRemainingSeconds % 60).padStart(2, '0');
      return {
        state: 'WORKING',
        label: 'Working',
        primaryText: params.focusTimerActive
          ? `Focus active (${mm}:${ss})`
          : 'Focus session ready',
        showMediaControls: false,
        hidden: false,
      };
    }
    case 'TRAVEL':
      return {
        state: 'TRAVEL',
        label: 'Travel',
        primaryText: `Travel profile active${params.batteryPercent !== null ? ` · ${params.batteryPercent}%` : ''}`,
        showMediaControls: false,
        hidden: false,
      };
    case 'MEDIA':
      return {
        state: 'MEDIA',
        label: 'Media',
        primaryText: params.mediaPlaying ? 'Playback active' : 'No active media',
        showMediaControls: true,
        hidden: false,
      };
    case 'BATTERY':
      return {
        state: 'BATTERY',
        label: 'Battery',
        primaryText:
          params.batteryPercent === null
            ? 'Battery status unavailable'
            : params.batteryCharging
              ? `Charging · ${params.batteryPercent}%`
              : `${params.batteryPercent}% battery remaining`,
        showMediaControls: false,
        hidden: false,
      };
    case 'MORNING':
    default: {
      return {
        state: 'MORNING',
        label: 'Now',
        primaryText: params.weatherText ? `${params.weatherText}` : 'Calm day · No alerts',
        showMediaControls: false,
        hidden: false,
      };
    }
  }
}

export function parseQuickCommand(rawQuery: string): {
  kind: 'profile' | 'focus' | 'vault' | 'oled' | 'drawer' | 'widgets' | 'settings';
  label: string;
  subtitle: string;
  payload?: string;
} | null {
  const q = rawQuery.trim().toLowerCase();
  if (!q) return null;
  if (/^focus\s+(\d+)$/.test(q)) {
    const mins = q.match(/^focus\s+(\d+)$/)![1];
    return {
      kind: 'focus',
      label: `Start ${mins}-minute Focus session`,
      subtitle: 'Switch to distraction-free mode and start countdown',
      payload: mins,
    };
  }
  if (q === 'work' || q === 'profile work') {
    return { kind: 'profile', label: 'Switch profile to Work', subtitle: 'Calendar, mail, documents', payload: 'work' };
  }
  if (q === 'home profile' || q === 'profile home') {
    return { kind: 'profile', label: 'Switch profile to Home', subtitle: 'Default favorites and alerts', payload: 'home' };
  }
  if (q === 'sleep' || q === 'sleep mode' || q === 'profile sleep') {
    return { kind: 'profile', label: 'Switch profile to Sleep', subtitle: 'Minimal monochrome screen', payload: 'sleep' };
  }
  if (q === 'travel' || q === 'profile travel') {
    return { kind: 'profile', label: 'Switch profile to Travel', subtitle: 'Maps, music, camera', payload: 'travel' };
  }
  if (q === 'vault' || q === 'hidden' || q === 'hidden apps') {
    return { kind: 'vault', label: 'Open Hidden Vault', subtitle: 'Protected hidden applications' };
  }
  if (q === 'oled on' || q === 'dark on' || q === 'oled') {
    return { kind: 'oled', label: 'Enable OLED True Black', subtitle: 'Pure #08090B surface polarity', payload: 'on' };
  }
  if (q === 'light' || q === 'light mode' || q === 'oled off') {
    return { kind: 'oled', label: 'Switch to Light theme', subtitle: 'Clean #F5F7FA daylight polarity', payload: 'off' };
  }
  if (q === 'widgets' || q === 'widget canvas') {
    return { kind: 'widgets', label: 'Open Widget Canvas', subtitle: 'Snap, resize, and manage widgets' };
  }
  if (q === 'drawer' || q === 'all apps') {
    return { kind: 'drawer', label: 'Open App Drawer', subtitle: 'Alphabetical list & A–Z rail' };
  }
  if (q === 'settings') {
    return { kind: 'settings', label: 'Open Aether System Settings', subtitle: 'Typography, icons, wallpaper & focus' };
  }
  return null;
}

export function cycleHomeDisplayMode(current: HomeDisplayMode): HomeDisplayMode {
  if (current === 'HYBRID') return 'ICON';
  if (current === 'ICON') return 'TYPOGRAPHY';
  return 'HYBRID';
}

export function homeDisplayModeLabel(mode: HomeDisplayMode): string {
  switch (mode) {
    case 'HYBRID':
      return 'Hybrid';
    case 'ICON':
      return 'Icon';
    case 'TYPOGRAPHY':
      return 'Typography';
  }
}
