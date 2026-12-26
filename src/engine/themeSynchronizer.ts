import {
  FONT_WEIGHTS,
  type LauncherPreferences,
  type ManagedFontRecord,
} from '../models/types';
import { FontManager } from './fontManager';
import { clampTypographyMetrics } from './svgSanitizer';

export interface ThemeSyncInput {
  isDarkTheme: boolean;
  activeAccentHex: string;
  activeSecondaryHex: string;
  prefs: LauncherPreferences;
  managedFonts: ManagedFontRecord[];
}

/**
 * ThemeSynchronizer:
 * Single source of truth pushing polarity, accent color, font family, weight,
 * letter-spacing, line-height, and scale directly to CSS custom properties on <html>.
 * Zero restart required.
 */
export const ThemeSynchronizer = {
  sync({ isDarkTheme, activeAccentHex, activeSecondaryHex, prefs, managedFonts }: ThemeSyncInput) {
    if (typeof document === 'undefined') return;
    const root = document.documentElement;

    if (isDarkTheme) {
      root.classList.add('dark');
      root.style.colorScheme = 'dark';
    } else {
      root.classList.remove('dark');
      root.style.colorScheme = 'light';
    }

    root.style.setProperty('--aether-accent', activeAccentHex);
    root.style.setProperty('--aether-accent-secondary', activeSecondaryHex);
    root.style.setProperty(
      '--aether-icon-accent',
      prefs.iconAutoRecolorAccent ? activeAccentHex : isDarkTheme ? '#E4E4E7' : '#18181B',
    );

    let chosenFontCss = FontManager.getBundledFontCss(prefs.fontFamily);
    if (prefs.fontFamily === 'CUSTOM' && prefs.activeManagedFontId) {
      const managed = managedFonts.find((f) => f.id === prefs.activeManagedFontId);
      if (managed) {
        chosenFontCss = `"${managed.fontFamilyCss}", system-ui, sans-serif`;
      }
    }

    root.style.setProperty('--aether-font-display', chosenFontCss);
    root.style.setProperty(
      '--aether-font-body',
      prefs.fontApplyScope === 'CLOCK_ONLY'
        ? '"Inter", system-ui, sans-serif'
        : chosenFontCss,
    );

    const clockFontCss =
      prefs.clockFontFamily === 'GEO'
        ? '"Space Grotesk", system-ui, sans-serif'
        : prefs.clockFontFamily === 'MONO'
          ? '"Source Code Pro", "JetBrains Mono", ui-monospace, monospace'
          : prefs.clockFontFamily === 'LIGHT'
            ? '"Plus Jakarta Sans", system-ui, sans-serif'
            : chosenFontCss;
    root.style.setProperty('--aether-font-clock', clockFontCss);

    const wObj = FONT_WEIGHTS.find((w) => w.id === prefs.fontWeight) ?? FONT_WEIGHTS[0];
    root.style.setProperty('--aether-font-weight', String(wObj.value));

    const metrics = clampTypographyMetrics({
      letterSpacingEm: prefs.fontLetterSpacingEm,
      lineHeight: prefs.fontLineHeight,
      fontScale: prefs.fontScale,
    });
    root.style.setProperty('--aether-letter-spacing', `${metrics.letterSpacingEm}em`);
    root.style.setProperty('--aether-line-height', String(metrics.lineHeight));
    root.style.setProperty('--aether-font-scale', String(metrics.fontScale));
  },
};
