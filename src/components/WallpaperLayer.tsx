import React from 'react';
import {
  type WallpaperScaleMode,
  type WallpaperScrimTone,
  WallpaperPresets,
} from '../models/types';

export interface WallpaperLayerProps {
  wallpaperId: string;
  customDataUrl?: string | null;
  scaleMode?: WallpaperScaleMode;
  zoom?: number;
  offsetX?: number;
  offsetY?: number;
  scrimAlpha?: number;
  scrimTone?: WallpaperScrimTone;
  gradientVignetteEnabled?: boolean;
  blurDp?: number;
  opacity?: number;
  isDarkTheme: boolean;
}

export function resolveIsDarkBackdrop(
  scrimTone: WallpaperScrimTone,
  isDarkTheme: boolean,
): boolean {
  if (scrimTone === 'DARK') return true;
  if (scrimTone === 'LIGHT') return false;
  return isDarkTheme;
}

/**
 * Calm neutral architectural backdrop layer.
 * Uses deep matte tones, optional subtle vertical gradient, and ~1.5% fine grain.
 */
export const WallpaperLayer: React.FC<WallpaperLayerProps> = ({
  wallpaperId,
  customDataUrl,
  scaleMode = 'CROP',
  zoom = 1,
  offsetX = 0,
  offsetY = 0,
  scrimAlpha = 0.15,
  scrimTone = 'AUTO',
  gradientVignetteEnabled = true,
  blurDp = 0,
  opacity = 1,
  isDarkTheme,
}) => {
  const useDarkScrim = resolveIsDarkBackdrop(scrimTone, isDarkTheme);
  const baseBg = isDarkTheme ? '#0A0A0B' : '#F4F4F5';
  const scrimRgb = useDarkScrim ? '10, 10, 11' : '244, 244, 245';

  const safeZoom = Math.max(1, Math.min(3, zoom));
  const safeOx = Math.max(-1, Math.min(1, offsetX));
  const safeOy = Math.max(-1, Math.min(1, offsetY));
  const safeBlur = Math.max(0, Math.min(24, blurDp));
  const safeOpacity = Math.max(0.25, Math.min(1, opacity));
  const safeScrim = Math.max(0, Math.min(1, scrimAlpha));

  const translateX = safeOx * ((safeZoom - 1) * 50 + (scaleMode !== 'CROP' ? 20 : 0));
  const translateY = safeOy * ((safeZoom - 1) * 50 + (scaleMode !== 'CROP' ? 25 : 0));

  const transformStyle: React.CSSProperties = {
    transform: `translate3d(${translateX}%, ${translateY}%, 0) scale(${safeZoom})`,
    filter: safeBlur > 0.5 ? `blur(${safeBlur}px)` : undefined,
    opacity: safeOpacity,
  };

  const objectFitClass =
    scaleMode === 'FIT'
      ? 'object-contain'
      : scaleMode === 'FILL_WIDTH'
        ? 'object-cover object-center'
        : 'object-cover';

  const edgeAlpha = Math.max(0, Math.min(0.6, 0.14 + safeScrim * 0.3));

  return (
    <div
      className="absolute inset-0 overflow-hidden pointer-events-none select-none"
      style={{ backgroundColor: baseBg }}
      aria-hidden="true"
    >
      <div className="absolute inset-0 transition-transform duration-150" style={transformStyle}>
        {wallpaperId === WallpaperPresets.SOLID ? (
          <div className="w-full h-full" style={{ backgroundColor: baseBg }} />
        ) : wallpaperId === WallpaperPresets.MIDNIGHT_IRIS ? (
          <MatteSlatePreset isDarkTheme={isDarkTheme} />
        ) : wallpaperId === WallpaperPresets.ELECTRIC_HORIZON ? (
          <GraphiteHorizonPreset isDarkTheme={isDarkTheme} />
        ) : wallpaperId === WallpaperPresets.OBSIDIAN_RIDGE ? (
          <img
            src="/assets/wallpapers/wallpaper_obsidian_ridge.jpg"
            alt=""
            className={`w-full h-full grayscale contrast-[1.04] brightness-[0.72] ${objectFitClass}`}
            draggable={false}
          />
        ) : wallpaperId === WallpaperPresets.GALLERY && customDataUrl ? (
          <img
            src={customDataUrl}
            alt=""
            className={`w-full h-full ${objectFitClass}`}
            draggable={false}
          />
        ) : (
          <ObsidianMattePreset isDarkTheme={isDarkTheme} />
        )}
      </div>

      {/* Subtle 1.5% matte grain for tactile surface finish */}
      <div
        className="absolute inset-0 aether-grain pointer-events-none"
        style={{ opacity: isDarkTheme ? 0.028 : 0.018 }}
      />

      {/* Readability scrim & subtle vertical falloff */}
      {wallpaperId !== WallpaperPresets.SOLID &&
        (safeScrim > 0.005 || gradientVignetteEnabled) && (
          <>
            {safeScrim > 0.005 && (
              <div
                className="absolute inset-0"
                style={{ backgroundColor: `rgba(${scrimRgb}, ${safeScrim})` }}
              />
            )}
            {gradientVignetteEnabled && (
              <div
                className="absolute inset-0"
                style={{
                  background: `linear-gradient(180deg, rgba(${scrimRgb}, ${edgeAlpha}) 0%, rgba(${scrimRgb}, 0) 28%, rgba(${scrimRgb}, 0) 70%, rgba(${scrimRgb}, ${Math.min(0.68, edgeAlpha * 1.1)}) 100%)`,
                }}
              />
            )}
          </>
        )}
    </div>
  );
};

const ObsidianMattePreset: React.FC<{ isDarkTheme: boolean }> = ({ isDarkTheme }) => (
  <div
    className="relative w-full h-full"
    style={{
      background: isDarkTheme
        ? 'linear-gradient(180deg, #0D0D0F 0%, #0A0A0B 52%, #080809 100%)'
        : 'linear-gradient(180deg, #FAFAFA 0%, #F4F4F5 55%, #EEEEF0 100%)',
    }}
  />
);

const MatteSlatePreset: React.FC<{ isDarkTheme: boolean }> = ({ isDarkTheme }) => (
  <div
    className="relative w-full h-full"
    style={{
      background: isDarkTheme
        ? 'linear-gradient(180deg, #121215 0%, #0D0D10 55%, #09090B 100%)'
        : 'linear-gradient(180deg, #F5F5F7 0%, #ECECEF 60%, #E6E6EA 100%)',
    }}
  />
);

const GraphiteHorizonPreset: React.FC<{ isDarkTheme: boolean }> = ({ isDarkTheme }) => (
  <div
    className="relative w-full h-full"
    style={{
      background: isDarkTheme
        ? 'linear-gradient(180deg, #09090A 0%, #0E0E10 68%, #161619 100%)'
        : 'linear-gradient(180deg, #F7F7F8 0%, #F0F0F2 68%, #E7E7EB 100%)',
    }}
  />
);
