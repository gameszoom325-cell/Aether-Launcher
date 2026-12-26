import React, { useEffect, useState } from 'react';
import {
  Calendar,
  Camera,
  Clock,
  CloudSun,
  Compass,
  FileText,
  Folder,
  FolderOpen,
  Globe,
  HardDrive,
  Headphones,
  Image,
  Languages,
  Lock,
  Mail,
  MapPin,
  MessageSquare,
  Music,
  Phone,
  Play,
  Shield,
  SlidersHorizontal,
  Sparkles,
  Terminal,
  Users,
  type LucideIcon,
} from 'lucide-react';
import {
  type AppEntry,
  BUILTIN_ICON_PACKS,
  type FolderIconPreviewMode,
  type FolderInfo,
  type FolderStyle,
  type IconMaskShape,
  type IconPackMode,
} from '../models/types';
import { IconPackManager } from '../engine/iconPackManager';
import { SvgRenderer } from './SvgRenderer';

export const ICON_MAP: Record<string, LucideIcon> = {
  Sparkles,
  MessageSquare,
  Phone,
  Globe,
  Camera,
  Mail,
  Image,
  FolderOpen,
  Folder,
  Calendar,
  Clock,
  Users,
  HardDrive,
  Compass,
  MapPin,
  Music,
  FileText,
  Headphones,
  Shield,
  SlidersHorizontal,
  Terminal,
  Languages,
  Lock,
  CloudSun,
  Play,
};

export const OVERRIDE_ICON_NAMES = Object.keys(ICON_MAP);

export function maskShapeRadius(shape: IconMaskShape, sizePx: number): string {
  switch (shape) {
    case 'CIRCLE':
      return '9999px';
    case 'SHARP':
      return '4px';
    case 'SQUIRCLE':
    default:
      return `${Math.round(sizePx * 0.28)}px`;
  }
}

export function folderShapeRadius(style: FolderStyle, sizePx: number): string {
  switch (style) {
    case 'PILL':
      return '9999px';
    case 'MINIMAL':
      return '0px';
    case 'SQUIRCLE':
    default:
      return `${Math.round(sizePx * 0.28)}px`;
  }
}

interface AppIconProps {
  app: AppEntry;
  sizePx?: number;
  maskShape: IconMaskShape;
  packMode: IconPackMode;
  iconPackPackage?: string | null;
  overrideDrawable?: string;
  hasNotification?: boolean;
  notificationColor?: string;
  surfaceBg?: string;
  isDarkBackdrop?: boolean;
}

export const AppIconTile: React.FC<AppIconProps> = ({
  app,
  sizePx = 40,
  maskShape,
  packMode,
  iconPackPackage,
  overrideDrawable,
  hasNotification = false,
  notificationColor = 'var(--aether-accent)',
  surfaceBg,
  isDarkBackdrop = true,
}) => {
  const overrideIconName = overrideDrawable?.includes(':')
    ? overrideDrawable.split(':')[1]
    : overrideDrawable;
  const [, setPackTick] = useState(0);
  useEffect(() => {
    if (!iconPackPackage || iconPackPackage.startsWith('app.aether.pack.')) return;
    if (IconPackManager.getCachedSync(iconPackPackage)) return;
    return IconPackManager.subscribe(() => setPackTick((t) => t + 1));
  }, [iconPackPackage]);

  const targetIconKey = overrideIconName || app.iconName;
  const IconComp = ICON_MAP[targetIconKey] ?? Sparkles;

  const legacyPack = iconPackPackage
    ? BUILTIN_ICON_PACKS.find((p) => p.packageName === iconPackPackage)
    : undefined;

  const resolvedAsset =
    iconPackPackage && !legacyPack
      ? IconPackManager.getResolvedIconSync(iconPackPackage, targetIconKey, true)
      : null;

  const isMono = packMode === 'AETHER_MONOCHROME';

  const tintColor = isMono
    ? isDarkBackdrop
      ? '#E4E4E7'
      : '#18181B'
    : resolvedAsset
      ? 'var(--aether-icon-accent, var(--aether-accent))'
      : legacyPack?.accentHex ?? 'var(--aether-icon-accent, var(--aether-accent))';

  const containerBg = surfaceBg
    ? surfaceBg
    : isDarkBackdrop
      ? 'rgba(255, 255, 255, 0.05)'
      : 'rgba(0, 0, 0, 0.04)';

  const borderColor = isDarkBackdrop
    ? 'rgba(255, 255, 255, 0.085)'
    : 'rgba(0, 0, 0, 0.08)';

  const iconSize = Math.round(sizePx * 0.46);

  return (
    <div
      className="relative shrink-0 flex items-center justify-center transition-colors duration-150"
      style={{
        width: sizePx,
        height: sizePx,
        borderRadius: maskShapeRadius(maskShape, sizePx),
        backgroundColor: containerBg,
        border: `1px solid ${borderColor}`,
      }}
    >
      {resolvedAsset ? (
        <SvgRenderer
          svgMarkup={resolvedAsset.kind === 'svg' ? resolvedAsset.data : undefined}
          pngFallbackUrl={resolvedAsset.kind === 'png' ? resolvedAsset.data : undefined}
          sizePx={iconSize}
          color={tintColor}
        />
      ) : (
        <IconComp size={iconSize} strokeWidth={1.7} color={tintColor} />
      )}
      {hasNotification && (
        <span
          aria-label="Unread notification"
          className="absolute -top-0.5 -right-0.5 rounded-full"
          style={{
            width: 7,
            height: 7,
            backgroundColor: notificationColor,
          }}
        />
      )}
    </div>
  );
};

export const AppIconGlyph: React.FC<{
  app: AppEntry;
  sizePx?: number;
  iconPackPackage?: string | null;
  overrideDrawable?: string;
  color?: string;
  strokeWidth?: number;
}> = ({
  app,
  sizePx = 20,
  iconPackPackage,
  overrideDrawable,
  color = 'var(--aether-on-surface-variant)',
  strokeWidth = 1.65,
}) => {
  const overrideIconName = overrideDrawable?.includes(':')
    ? overrideDrawable.split(':')[1]
    : overrideDrawable;
  const [, setPackTick] = useState(0);
  useEffect(() => {
    if (!iconPackPackage || iconPackPackage.startsWith('app.aether.pack.')) return;
    if (IconPackManager.getCachedSync(iconPackPackage)) return;
    return IconPackManager.subscribe(() => setPackTick((t) => t + 1));
  }, [iconPackPackage]);

  const targetIconKey = overrideIconName || app.iconName;
  const IconComp = ICON_MAP[targetIconKey] ?? Sparkles;
  const legacyPack = iconPackPackage
    ? BUILTIN_ICON_PACKS.find((p) => p.packageName === iconPackPackage)
    : undefined;
  const resolvedAsset =
    iconPackPackage && !legacyPack
      ? IconPackManager.getResolvedIconSync(iconPackPackage, targetIconKey, true)
      : null;

  if (resolvedAsset) {
    return (
      <SvgRenderer
        svgMarkup={resolvedAsset.kind === 'svg' ? resolvedAsset.data : undefined}
        pngFallbackUrl={resolvedAsset.kind === 'png' ? resolvedAsset.data : undefined}
        sizePx={sizePx}
        color={color}
      />
    );
  }
  return <IconComp size={sizePx} strokeWidth={strokeWidth} color={color} />;
};

interface FolderPreviewIconProps {
  folder: FolderInfo;
  allApps: AppEntry[];
  previewMode: FolderIconPreviewMode;
  folderStyle: FolderStyle;
  sizePx: number;
  isDarkBackdrop: boolean;
}

export const FolderPreviewIcon: React.FC<FolderPreviewIconProps> = ({
  folder,
  allApps,
  previewMode,
  folderStyle,
  sizePx,
  isDarkBackdrop,
}) => {
  const folderApps = folder.itemKeys
    .map((k) => allApps.find((a) => a.key === k))
    .filter((a): a is AppEntry => Boolean(a));

  const bg =
    folderStyle === 'MINIMAL'
      ? 'transparent'
      : isDarkBackdrop
        ? 'rgba(255, 255, 255, 0.05)'
        : 'rgba(0, 0, 0, 0.04)';

  const border =
    folderStyle === 'MINIMAL'
      ? 'none'
      : isDarkBackdrop
        ? '1px solid rgba(255, 255, 255, 0.085)'
        : '1px solid rgba(0, 0, 0, 0.08)';

  const iconColor = isDarkBackdrop ? '#D4D4D8' : '#27272A';
  const radius = folderShapeRadius(folderStyle, sizePx);

  if (previewMode === 'LETTER' || folderApps.length === 0) {
    return (
      <div
        className="shrink-0 flex items-center justify-center font-semibold"
        style={{
          width: sizePx,
          height: sizePx,
          borderRadius: radius,
          backgroundColor: bg,
          border,
          color: iconColor,
          fontSize: Math.round(sizePx * 0.4),
        }}
      >
        {folder.title.slice(0, 1).toUpperCase()}
      </div>
    );
  }

  if (previewMode === 'STACK') {
    const first = folderApps[0];
    const second = folderApps[1];
    const FirstIcon = ICON_MAP[first.iconName] ?? Folder;
    const SecondIcon = second ? ICON_MAP[second.iconName] ?? Folder : null;
    return (
      <div
        className="shrink-0 relative flex items-center justify-center"
        style={{
          width: sizePx,
          height: sizePx,
          borderRadius: radius,
          backgroundColor: bg,
          border,
        }}
      >
        {SecondIcon && (
          <SecondIcon
            size={Math.round(sizePx * 0.34)}
            color={iconColor}
            strokeWidth={1.6}
            style={{
              position: 'absolute',
              transform: 'translate(4px, -4px)',
              opacity: 0.45,
            }}
          />
        )}
        <FirstIcon
          size={Math.round(sizePx * 0.4)}
          color={iconColor}
          strokeWidth={1.75}
          style={{ position: 'relative', transform: 'translate(-2px, 2px)' }}
        />
      </div>
    );
  }

  const miniApps = folderApps.slice(0, 4);
  return (
    <div
      className="shrink-0 grid grid-cols-2 gap-0.5 p-1.5 items-center justify-items-center"
      style={{
        width: sizePx,
        height: sizePx,
        borderRadius: radius,
        backgroundColor: bg,
        border,
      }}
    >
      {miniApps.map((app) => {
        const Ic = ICON_MAP[app.iconName] ?? Sparkles;
        return (
          <Ic
            key={app.key}
            size={Math.max(9, Math.round(sizePx * 0.24))}
            color={iconColor}
            strokeWidth={1.85}
          />
        );
      })}
    </div>
  );
};
