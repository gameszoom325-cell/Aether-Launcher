import { type AppEntry, type FolderInfo } from '../models/types';
import { normalizeText } from '../domain/textNormalizer';

const now = Date.now();
const day = 86_400_000;

function makeApp(
  key: string,
  packageName: string,
  label: string,
  iconName: string,
  accentHex: string,
  category: string,
  description: string,
  opts: Partial<AppEntry> = {},
): AppEntry {
  return {
    key,
    packageName,
    activityName: `${packageName}.MainActivity`,
    userSerial: 0,
    label,
    normalizedLabel: normalizeText(label),
    customLabel: null,
    isPinnedHome: false,
    homeRank: -1,
    isPinnedDrawer: false,
    drawerRank: -1,
    isHidden: false,
    isWorkProfile: false,
    lastUpdatedMs: now - day * 3,
    iconName,
    accentHex,
    category,
    description,
    ...opts,
  };
}

export const INITIAL_APPS: AppEntry[] = [
  makeApp('aether', 'app.aether.launcher', 'Aether', 'Sparkles', '#4F9EFF', 'System', 'Aether Launcher settings & customization', {
    lastUpdatedMs: now,
  }),
  makeApp('messages', 'com.google.android.apps.messaging', 'Messages', 'MessageSquare', '#22D3EE', 'Communication', 'Text conversations & RCS threads', {
    isPinnedHome: true,
    homeRank: 0,
    isPinnedDrawer: true,
    drawerRank: 0,
    lastUpdatedMs: now - day * 1,
  }),
  makeApp('phone', 'com.google.android.dialer', 'Phone', 'Phone', '#2DD4BF', 'Communication', 'Voice calls, voicemail & speed dial', {
    isPinnedHome: true,
    homeRank: 1,
    isPinnedDrawer: true,
    drawerRank: 1,
    lastUpdatedMs: now - day * 2,
  }),
  makeApp('chrome', 'com.android.chrome', 'Chrome', 'Globe', '#4F9EFF', 'Internet', 'Fast minimal web browser', {
    isPinnedHome: true,
    homeRank: 2,
    isPinnedDrawer: true,
    drawerRank: 2,
    lastUpdatedMs: now - day * 0.5,
  }),
  makeApp('camera', 'com.android.camera2', 'Camera', 'Camera', '#C4B5FD', 'Media', 'Photo & video capture', {
    isPinnedHome: true,
    homeRank: 3,
    lastUpdatedMs: now - day * 4,
  }),
  makeApp('gmail', 'com.google.android.gm', 'Gmail', 'Mail', '#FB7185', 'Communication', 'Email inbox & focused threads', {
    isPinnedHome: true,
    homeRank: 4,
    lastUpdatedMs: now - day * 1.2,
  }),
  makeApp('photos', 'com.google.android.apps.photos', 'Photos', 'Image', '#FBBF24', 'Media', 'Photo library & memories', {
    isPinnedHome: true,
    homeRank: 5,
    lastUpdatedMs: now - day * 5,
  }),
  makeApp('files', 'com.android.documentsui', 'Files', 'FolderOpen', '#8B5CF6', 'Utility', 'Local storage & documents', {
    isPinnedHome: true,
    homeRank: 6,
    lastUpdatedMs: now - day * 6,
  }),
  makeApp('calendar', 'com.google.android.calendar', 'Calendar', 'Calendar', '#4F9EFF', 'Productivity', 'Schedule, events & reminders', {
    lastUpdatedMs: now - day * 2.5,
  }),
  makeApp('clock', 'com.android.deskclock', 'Clock', 'Clock', '#22D3EE', 'Utility', 'Alarms, world clock & stopwatch', {
    lastUpdatedMs: now - day * 8,
  }),
  makeApp('contacts', 'com.android.contacts', 'Contacts', 'Users', '#A5B4D4', 'Communication', 'Address book & favorites', {
    lastUpdatedMs: now - day * 10,
  }),
  makeApp('drive', 'com.google.android.apps.docs', 'Drive', 'HardDrive', '#2DD4BF', 'Productivity', 'Cloud files & shared folders', {
    isWorkProfile: true,
    lastUpdatedMs: now - day * 1.8,
  }),
  makeApp('firefox', 'org.mozilla.firefox', 'Firefox Focus', 'Compass', '#8B5CF6', 'Internet', 'Privacy-first ephemeral browser', {
    lastUpdatedMs: now - day * 2.1,
  }),
  makeApp('maps', 'com.google.android.apps.maps', 'Maps', 'MapPin', '#2DD4BF', 'Navigation', 'Navigation, routes & places', {
    lastUpdatedMs: now - day * 3.5,
  }),
  makeApp('music', 'com.spotify.music', 'Music', 'Music', '#2DD4BF', 'Media', 'Playlists, albums & audio', {
    isPinnedDrawer: true,
    drawerRank: 3,
    lastUpdatedMs: now - day * 0.8,
  }),
  makeApp('notes', 'com.aether.notes', 'Notes', 'FileText', '#FBBF24', 'Productivity', 'Plain-text scratchpad & lists', {
    lastUpdatedMs: now - day * 1.5,
  }),
  makeApp('podcasts', 'com.aether.podcasts', 'Podcasts', 'Headphones', '#C4B5FD', 'Media', 'Subscriptions & offline episodes', {
    lastUpdatedMs: now - day * 7,
  }),
  makeApp('protonmail', 'ch.protonmail.android', 'Proton Mail', 'Shield', '#8B5CF6', 'Communication', 'Encrypted email inbox', {
    isWorkProfile: true,
    lastUpdatedMs: now - day * 3.2,
  }),
  makeApp('settings', 'com.android.settings', 'Settings', 'SlidersHorizontal', '#6366F1', 'System', 'Device & launcher preferences', {
    lastUpdatedMs: now - day * 9,
  }),
  makeApp('terminal', 'com.termux', 'Terminal', 'Terminal', '#22D3EE', 'Developer', 'Shell console & local scripts', {
    lastUpdatedMs: now - day * 0.4,
  }),
  makeApp('translate', 'com.google.android.apps.translate', 'Translate', 'Languages', '#4F9EFF', 'Utility', 'Quick phrase & text translation', {
    lastUpdatedMs: now - day * 12,
  }),
  makeApp('vault', 'com.bitwarden.mobile', 'Vault', 'Lock', '#6366F1', 'Security', 'Encrypted passwords & passkeys', {
    isWorkProfile: true,
    lastUpdatedMs: now - day * 4.5,
  }),
  makeApp('weather', 'com.aether.weather', 'Weather', 'CloudSun', '#22D3EE', 'Utility', 'Offline forecast snapshot', {
    lastUpdatedMs: now - day * 14,
  }),
  makeApp('youtube', 'com.google.android.youtube', 'YouTube', 'Play', '#FB7185', 'Media', 'Video channels & saved clips', {
    lastUpdatedMs: now - day * 1.1,
  }),
];

export const INITIAL_FOLDERS: FolderInfo[] = [
  {
    id: 1,
    title: 'Work',
    homeRank: 0,
    itemKeys: ['drive', 'protonmail', 'vault', 'notes'],
  },
];

export const INITIAL_NOTIFICATION_COUNTS: Record<string, number> = {
  'com.google.android.apps.messaging': 2,
  'com.google.android.gm': 5,
  'ch.protonmail.android': 1,
};
