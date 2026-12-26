/**
 * AssetCache: Bounded LRU in-memory cache so only actively used icon packs
 * and sanitized SVG strings stay resident in memory.
 */

export class LruCache<V> {
  private map = new Map<string, V>();
  private readonly maxEntries: number;

  constructor(maxEntries: number) {
    this.maxEntries = Math.max(1, maxEntries);
  }

  get(key: string): V | undefined {
    if (!this.map.has(key)) return undefined;
    const value = this.map.get(key)!;
    // Refresh recency
    this.map.delete(key);
    this.map.set(key, value);
    return value;
  }

  set(key: string, value: V): void {
    if (this.map.has(key)) {
      this.map.delete(key);
    } else if (this.map.size >= this.maxEntries) {
      const oldestKey = this.map.keys().next().value;
      if (oldestKey !== undefined) {
        this.map.delete(oldestKey);
      }
    }
    this.map.set(key, value);
  }

  has(key: string): boolean {
    return this.map.has(key);
  }

  delete(key: string): void {
    this.map.delete(key);
  }

  clear(): void {
    this.map.clear();
  }

  get size(): number {
    return this.map.size;
  }
}

export const AssetCache = {
  // Keep at most 4 full icon packs in RAM at any time
  iconPacks: new LruCache<import('./localDatabase').StoredIconPackBundle>(4),
  // Keep at most 200 sanitized SVG strings in RAM
  svgStrings: new LruCache<string>(200),

  clearAll(): void {
    this.iconPacks.clear();
    this.svgStrings.clear();
  },

  stats() {
    return {
      residentPacks: this.iconPacks.size,
      residentSvgs: this.svgStrings.size,
    };
  },
};
