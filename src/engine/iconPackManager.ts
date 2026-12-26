import JSZip from 'jszip';
import { AssetCache } from './assetCache';
import { LocalDatabase, type StoredIconPackBundle } from './localDatabase';
import { matchIconFileName, resolveIconAsset, sanitizeSvgMarkup } from './svgSanitizer';

export interface IconPackCatalogEntry {
  id: string;
  name: string;
  author: string;
  repoUrl?: string;
  license: string;
  style: 'stroke' | 'fill' | 'duotone' | 'custom';
  iconCount: number;
  totalUpstreamIcons?: number;
  description: string;
  bundleUrl?: string;
  sizeBytes: number;
  source: 'bundled' | 'imported';
  cached?: boolean;
}

const DEFAULT_PACK_ID = 'lucide';
const inflightLoads = new Map<string, Promise<StoredIconPackBundle | null>>();
let catalogCache: IconPackCatalogEntry[] | null = null;
const listeners = new Set<() => void>();

function emitChange() {
  listeners.forEach((fn) => fn());
}

/**
 * IconPackManager:
 * - Discovers bundled icon packs via lightweight catalog.json + locally imported packs in IndexedDB.
 * - Lazy-loads full SVG bundles strictly on demand (never preloads all packs).
 * - Imports real .zip archives containing .svg (preferred) and/or .png (fallback) icons.
 * - Caches active packs in bounded LRU memory cache + IndexedDB LocalDatabase.
 */
export const IconPackManager = {
  DEFAULT_PACK_ID,

  subscribe(listener: () => void): () => void {
    listeners.add(listener);
    return () => {
      listeners.delete(listener);
    };
  },

  async discoverPacks(forceRefresh = false): Promise<IconPackCatalogEntry[]> {
    if (!catalogCache || forceRefresh) {
      try {
        const res = await fetch('/assets/icon-packs/catalog.json', { cache: 'default' });
        if (res.ok) {
          const raw = (await res.json()) as Array<Omit<IconPackCatalogEntry, 'source'>>;
          catalogCache = raw.map((item) => ({
            ...item,
            source: 'bundled' as const,
          }));
        } else {
          catalogCache = [];
        }
      } catch {
        catalogCache = [];
      }
    }

    const stored = await LocalDatabase.listIconPacks();
    const storedMap = new Map(stored.map((p) => [p.id, p]));

    const bundledEntries: IconPackCatalogEntry[] = (catalogCache ?? []).map((entry) => ({
      ...entry,
      cached: storedMap.has(entry.id) || AssetCache.iconPacks.has(entry.id),
    }));

    const importedEntries: IconPackCatalogEntry[] = stored
      .filter((p) => p.source === 'imported')
      .map((p) => ({
        id: p.id,
        name: p.name,
        author: p.author,
        license: p.license,
        style: p.style,
        iconCount: p.iconCount,
        description: p.description,
        sizeBytes: p.sizeBytes,
        source: 'imported' as const,
        cached: true,
      }));

    return [...importedEntries, ...bundledEntries];
  },

  getCachedSync(packId: string | null | undefined): StoredIconPackBundle | null {
    if (!packId) return null;
    return AssetCache.iconPacks.get(packId) ?? null;
  },

  async loadPack(packId: string): Promise<StoredIconPackBundle | null> {
    if (!packId) return null;

    const mem = AssetCache.iconPacks.get(packId);
    if (mem) return mem;

    if (inflightLoads.has(packId)) {
      return inflightLoads.get(packId)!;
    }

    const promise = (async (): Promise<StoredIconPackBundle | null> => {
      try {
        const dbPack = await LocalDatabase.getIconPack(packId);
        if (dbPack) {
          AssetCache.iconPacks.set(packId, dbPack);
          return dbPack;
        }

        const res = await fetch(`/assets/icon-packs/${encodeURIComponent(packId)}.json`, {
          cache: 'default',
        });
        if (!res.ok) return null;
        const json = (await res.json()) as Omit<
          StoredIconPackBundle,
          'source' | 'sizeBytes' | 'cachedAtMs'
        >;

        const rawText = JSON.stringify(json);
        const bundle: StoredIconPackBundle = {
          ...json,
          source: 'bundled',
          sizeBytes: rawText.length,
          cachedAtMs: Date.now(),
        };

        AssetCache.iconPacks.set(packId, bundle);
        await LocalDatabase.putIconPack(bundle);
        emitChange();
        return bundle;
      } catch {
        return null;
      } finally {
        inflightLoads.delete(packId);
      }
    })();

    inflightLoads.set(packId, promise);
    return promise;
  },

  getResolvedIconSync(
    packId: string | null | undefined,
    iconKey: string,
    recolorMonochrome = true,
  ): { kind: 'svg'; data: string } | { kind: 'png'; data: string } | null {
    if (!packId) return null;
    const bundle = AssetCache.iconPacks.get(packId);
    if (!bundle) return null;

    const asset = resolveIconAsset(bundle.icons, bundle.pngIcons, iconKey);
    if (!asset) return null;
    if (asset.kind === 'png') return asset;

    const cacheKey = `${packId}:${iconKey}:${recolorMonochrome ? 'm' : 'o'}`;
    const cachedSvg = AssetCache.svgStrings.get(cacheKey);
    if (cachedSvg) return { kind: 'svg', data: cachedSvg };

    const sanitized = sanitizeSvgMarkup(asset.data, recolorMonochrome);
    if (!sanitized) return null;
    AssetCache.svgStrings.set(cacheKey, sanitized);
    return { kind: 'svg', data: sanitized };
  },

  async importZipPack(file: File): Promise<IconPackCatalogEntry> {
    if (!file.name.toLowerCase().endsWith('.zip')) {
      throw new Error('Please choose a .zip icon pack archive.');
    }

    const arrayBuffer = await file.arrayBuffer();
    const zip = await JSZip.loadAsync(arrayBuffer);

    const svgIcons: Record<string, string> = {};
    const pngIcons: Record<string, string> = {};

    const entries = Object.values(zip.files).filter((entry) => !entry.dir);
    for (const entry of entries) {
      const matched = matchIconFileName(entry.name);
      if (!matched) continue;

      if (matched.format === 'svg') {
        const rawSvg = await entry.async('string');
        const clean = sanitizeSvgMarkup(rawSvg, true);
        if (clean) {
          svgIcons[matched.key] = clean;
          if (matched.canonicalKey) svgIcons[matched.canonicalKey] = clean;
        }
      } else if (matched.format === 'png') {
        // Store PNG fallback only if SVG for same key isn't already present
        if (!svgIcons[matched.key]) {
          const base64 = await entry.async('base64');
          const dataUrl = `data:image/png;base64,${base64}`;
          pngIcons[matched.key] = dataUrl;
          if (matched.canonicalKey && !svgIcons[matched.canonicalKey]) {
            pngIcons[matched.canonicalKey] = dataUrl;
          }
        }
      }
    }

    const totalKeys = new Set([...Object.keys(svgIcons), ...Object.keys(pngIcons)]);
    if (totalKeys.size === 0) {
      throw new Error('No valid .svg or .png icons were found inside this ZIP archive.');
    }

    const displayName =
      file.name.replace(/\.zip$/i, '').replace(/[_-]+/g, ' ').trim() || 'Imported Pack';
    const id = `zip_${Date.now()}`;

    const bundle: StoredIconPackBundle = {
      id,
      name: displayName,
      author: 'Local ZIP Import',
      license: 'Local',
      style: 'custom',
      iconCount: totalKeys.size,
      description: `Imported locally (${Object.keys(svgIcons).length} SVG, ${Object.keys(pngIcons).length} PNG).`,
      source: 'imported',
      sizeBytes: file.size,
      cachedAtMs: Date.now(),
      icons: svgIcons,
      pngIcons,
    };

    await LocalDatabase.putIconPack(bundle);
    AssetCache.iconPacks.set(id, bundle);
    emitChange();

    return {
      id: bundle.id,
      name: bundle.name,
      author: bundle.author,
      license: bundle.license,
      style: bundle.style,
      iconCount: bundle.iconCount,
      description: bundle.description,
      sizeBytes: bundle.sizeBytes,
      source: 'imported',
      cached: true,
    };
  },

  async deleteImportedPack(id: string): Promise<void> {
    AssetCache.iconPacks.delete(id);
    await LocalDatabase.deleteIconPack(id);
    emitChange();
  },

  async clearCache(): Promise<void> {
    AssetCache.clearAll();
    await LocalDatabase.clearCachedBundledPacks();
    emitChange();
  },

  getCacheStats() {
    return AssetCache.stats();
  },
};
