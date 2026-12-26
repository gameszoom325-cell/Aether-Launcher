/**
 * LocalDatabase: Lightweight IndexedDB persistence for cached icon packs,
 * imported .zip packs, and custom font binaries (.ttf/.otf/.woff2).
 * Falls back cleanly to an in-memory Map when IndexedDB is unavailable.
 */

export interface StoredIconPackBundle {
  id: string;
  name: string;
  author: string;
  repoUrl?: string;
  license: string;
  style: 'stroke' | 'fill' | 'duotone' | 'custom';
  iconCount: number;
  totalUpstreamIcons?: number;
  description: string;
  source: 'bundled' | 'imported';
  sizeBytes: number;
  cachedAtMs: number;
  icons: Record<string, string>;
  pngIcons?: Record<string, string>;
}

export interface StoredFontAsset {
  id: string;
  displayName: string;
  fontFamilyCss: string;
  format: 'ttf' | 'otf' | 'woff2' | 'woff';
  dataUrl: string;
  sizeBytes: number;
  isVariable: boolean;
  addedAtMs: number;
}

const DB_NAME = 'aether_assets_db_v1';
const DB_VERSION = 1;
const STORE_PACKS = 'icon_packs';
const STORE_FONTS = 'custom_fonts';

const memoryPacks = new Map<string, StoredIconPackBundle>();
const memoryFonts = new Map<string, StoredFontAsset>();

function hasIndexedDb(): boolean {
  return typeof indexedDB !== 'undefined' && indexedDB !== null;
}

let dbPromise: Promise<IDBDatabase> | null = null;

function openDb(): Promise<IDBDatabase> {
  if (!hasIndexedDb()) {
    return Promise.reject(new Error('IndexedDB unavailable'));
  }
  if (dbPromise) return dbPromise;
  dbPromise = new Promise<IDBDatabase>((resolve, reject) => {
    const req = indexedDB.open(DB_NAME, DB_VERSION);
    req.onupgradeneeded = () => {
      const db = req.result;
      if (!db.objectStoreNames.contains(STORE_PACKS)) {
        db.createObjectStore(STORE_PACKS, { keyPath: 'id' });
      }
      if (!db.objectStoreNames.contains(STORE_FONTS)) {
        db.createObjectStore(STORE_FONTS, { keyPath: 'id' });
      }
    };
    req.onsuccess = () => resolve(req.result);
    req.onerror = () => {
      dbPromise = null;
      reject(req.error ?? new Error('Failed to open IndexedDB'));
    };
  });
  return dbPromise;
}

async function runTx<T>(
  storeName: string,
  mode: IDBTransactionMode,
  op: (store: IDBObjectStore) => IDBRequest<T>,
): Promise<T> {
  const db = await openDb();
  return new Promise<T>((resolve, reject) => {
    const tx = db.transaction(storeName, mode);
    const store = tx.objectStore(storeName);
    const req = op(store);
    req.onsuccess = () => resolve(req.result);
    req.onerror = () => reject(req.error ?? new Error('IndexedDB request failed'));
  });
}

export const LocalDatabase = {
  async putIconPack(bundle: StoredIconPackBundle): Promise<void> {
    memoryPacks.set(bundle.id, bundle);
    if (!hasIndexedDb()) return;
    try {
      await runTx(STORE_PACKS, 'readwrite', (s) => s.put(bundle));
    } catch {
      // In-memory fallback already populated
    }
  },

  async getIconPack(id: string): Promise<StoredIconPackBundle | null> {
    if (memoryPacks.has(id)) return memoryPacks.get(id)!;
    if (!hasIndexedDb()) return null;
    try {
      const res = await runTx<StoredIconPackBundle | undefined>(STORE_PACKS, 'readonly', (s) =>
        s.get(id),
      );
      return res ?? null;
    } catch {
      return null;
    }
  },

  async listIconPacks(): Promise<StoredIconPackBundle[]> {
    if (!hasIndexedDb()) return Array.from(memoryPacks.values());
    try {
      const res = await runTx<StoredIconPackBundle[]>(STORE_PACKS, 'readonly', (s) => s.getAll());
      return Array.isArray(res) ? res : [];
    } catch {
      return Array.from(memoryPacks.values());
    }
  },

  async deleteIconPack(id: string): Promise<void> {
    memoryPacks.delete(id);
    if (!hasIndexedDb()) return;
    try {
      await runTx(STORE_PACKS, 'readwrite', (s) => s.delete(id));
    } catch {
      // Ignore
    }
  },

  async clearCachedBundledPacks(): Promise<void> {
    const all = await this.listIconPacks();
    for (const p of all) {
      if (p.source === 'bundled') {
        await this.deleteIconPack(p.id);
      }
    }
  },

  async putFont(asset: StoredFontAsset): Promise<void> {
    memoryFonts.set(asset.id, asset);
    if (!hasIndexedDb()) return;
    try {
      await runTx(STORE_FONTS, 'readwrite', (s) => s.put(asset));
    } catch {
      // Ignore
    }
  },

  async getFont(id: string): Promise<StoredFontAsset | null> {
    if (memoryFonts.has(id)) return memoryFonts.get(id)!;
    if (!hasIndexedDb()) return null;
    try {
      const res = await runTx<StoredFontAsset | undefined>(STORE_FONTS, 'readonly', (s) =>
        s.get(id),
      );
      return res ?? null;
    } catch {
      return null;
    }
  },

  async listFonts(): Promise<StoredFontAsset[]> {
    if (!hasIndexedDb()) return Array.from(memoryFonts.values());
    try {
      const res = await runTx<StoredFontAsset[]>(STORE_FONTS, 'readonly', (s) => s.getAll());
      return Array.isArray(res) ? res : [];
    } catch {
      return Array.from(memoryFonts.values());
    }
  },

  async deleteFont(id: string): Promise<void> {
    memoryFonts.delete(id);
    if (!hasIndexedDb()) return;
    try {
      await runTx(STORE_FONTS, 'readwrite', (s) => s.delete(id));
    } catch {
      // Ignore
    }
  },
};
