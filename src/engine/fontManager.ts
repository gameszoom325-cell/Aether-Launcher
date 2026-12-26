import { BUNDLED_FONTS, type AppFontFamily, type ManagedFontRecord } from '../models/types';
import { LocalDatabase } from './localDatabase';

const injectedStylesheets = new Set<string>();
const loadedFamilies = new Set<string>();

export function injectGoogleFontStylesheet(id: string, cssUrl: string): void {
  if (typeof document === 'undefined' || injectedStylesheets.has(id)) return;
  const link = document.createElement('link');
  link.rel = 'stylesheet';
  link.href = cssUrl;
  link.dataset.aetherFont = id;
  document.head.appendChild(link);
  injectedStylesheets.add(id);
}

export async function registerFontFaceFromDataUrl(
  familyName: string,
  dataUrl: string,
  isVariable = true,
): Promise<void> {
  if (typeof document === 'undefined' || typeof FontFace === 'undefined') return;
  if (loadedFamilies.has(familyName)) return;

  const face = new FontFace(familyName, `url("${dataUrl}")`, {
    weight: isVariable ? '100 900' : '400 700',
    display: 'swap',
  });
  const loaded = await face.load();
  document.fonts.add(loaded);
  loadedFamilies.add(familyName);
}

/**
 * FontManager:
 * - Resolves bundled fonts (including Inter, Geist, Manrope, DM Sans, Space Grotesk,
 *   Plus Jakarta Sans, General Sans, Satoshi, Cabinet Grotesk, Clash Display).
 * - Handles instant runtime loading & persistence of local .TTF / .OTF / .WOFF2 / variable fonts
 *   via FontFace API + IndexedDB LocalDatabase.
 */
export const FontManager = {
  DEFAULT_FONT_ID: 'INTER' as AppFontFamily,

  getBundledFontCss(fontFamily: AppFontFamily): string {
    return (
      BUNDLED_FONTS.find((f) => f.id === fontFamily)?.cssFamily ??
      '"Inter", "Plus Jakarta Sans", system-ui, sans-serif'
    );
  },

  async hydrateManagedFonts(records: ManagedFontRecord[]): Promise<void> {
    const dbFonts = await LocalDatabase.listFonts();
    const dbMap = new Map(dbFonts.map((f) => [f.id, f]));

    await Promise.all(
      records.map(async (font) => {
        if (font.source === 'DOWNLOADED' && font.downloadUrl) {
          injectGoogleFontStylesheet(font.id, font.downloadUrl);
          return;
        }
        const dataUrl = font.dataUrl ?? dbMap.get(font.id)?.dataUrl;
        if (dataUrl) {
          await registerFontFaceFromDataUrl(font.fontFamilyCss, dataUrl, font.isVariable).catch(
            () => {},
          );
        }
      }),
    );
  },

  async importLocalFontFile(file: File): Promise<ManagedFontRecord> {
    const ext = file.name.split('.').pop()?.toLowerCase() as
      | 'ttf'
      | 'otf'
      | 'woff2'
      | 'woff'
      | undefined;
    if (!ext || !['ttf', 'otf', 'woff2', 'woff'].includes(ext)) {
      throw new Error('Please choose a .TTF, .OTF, .WOFF, or .WOFF2 font file.');
    }

    const dataUrl = await new Promise<string>((resolve, reject) => {
      const reader = new FileReader();
      reader.onload = () => resolve(String(reader.result));
      reader.onerror = () => reject(reader.error ?? new Error('Could not read font file.'));
      reader.readAsDataURL(file);
    });

    const baseName =
      file.name.replace(/\.(ttf|otf|woff2|woff)$/i, '').replace(/[_-]+/g, ' ').trim() ||
      'Custom Font';
    const isVariable = /var|\[.*wght.*\]|vf/i.test(file.name);
    const id = `imp_${Date.now()}`;
    const familyName = `AetherCustom_${id}`;

    await registerFontFaceFromDataUrl(familyName, dataUrl, isVariable);

    await LocalDatabase.putFont({
      id,
      displayName: baseName,
      fontFamilyCss: familyName,
      format: ext,
      dataUrl,
      sizeBytes: file.size,
      isVariable,
      addedAtMs: Date.now(),
    });

    return {
      id,
      displayName: baseName,
      category: 'CUSTOM',
      source: 'IMPORTED',
      sourceLabel: isVariable ? `Variable ${ext.toUpperCase()}` : ext.toUpperCase(),
      fontFamilyCss: familyName,
      // Keep heavy binary in IndexedDB when >120 KB to avoid localStorage quota exhaustion
      dataUrl: file.size <= 120_000 ? dataUrl : undefined,
      sizeBytes: file.size,
      isVariable,
      addedAtMs: Date.now(),
    };
  },

  async removeImportedFont(id: string): Promise<void> {
    await LocalDatabase.deleteFont(id);
  },

  async applyRecord(record: ManagedFontRecord): Promise<void> {
    if (record.source === 'DOWNLOADED' && record.downloadUrl) {
      injectGoogleFontStylesheet(record.id, record.downloadUrl);
      return;
    }
    const dbAsset = await LocalDatabase.getFont(record.id);
    const dataUrl = record.dataUrl ?? dbAsset?.dataUrl;
    if (dataUrl) {
      await registerFontFaceFromDataUrl(record.fontFamilyCss, dataUrl, record.isVariable).catch(
        () => {},
      );
    }
  },
};
