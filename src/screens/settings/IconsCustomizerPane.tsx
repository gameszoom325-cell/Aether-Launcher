import React, { useEffect, useMemo, useRef, useState } from 'react';
import {
  ArrowLeft,
  Check,
  ChevronDown,
  ChevronUp,
  RotateCcw,
  Upload,
} from 'lucide-react';
import { useLauncher } from '../../state/launcherStore';
import { type AppEntry, getDisplayLabel } from '../../models/types';
import { AppIconGlyph, ICON_MAP, OVERRIDE_ICON_NAMES } from '../../components/AppIcon';
import {
  IconPackManager,
  type IconPackCatalogEntry,
} from '../../engine/iconPackManager';
import { CANONICAL_ICON_KEYS } from '../../engine/svgSanitizer';
import { SvgRenderer } from '../../components/SvgRenderer';
import { AetherSwitch } from '../../components/UiPrimitives';

export const IconsCustomizerPane: React.FC<{ onBack: () => void }> = ({ onBack }) => {
  const {
    prefs,
    updatePrefs,
    apps,
    showToast,
    activeIconPackVersion,
    applyIconPack,
    importIconPackZip,
    restoreDefaultIcons,
  } = useLauncher();

  const [catalog, setCatalog] = useState<IconPackCatalogEntry[]>([]);
  const [afterMode, setAfterMode] = useState(true);
  const [previewTab, setPreviewTab] = useState<'HOME' | 'DRAWER'>('HOME');
  const [browseOpen, setBrowseOpen] = useState(false);
  const [searchQuery, setSearchQuery] = useState('');
  const [previewPackId, setPreviewPackId] = useState<string>(
    prefs.iconPackPackage || IconPackManager.DEFAULT_PACK_ID,
  );
  const [overrideTarget, setOverrideTarget] = useState<AppEntry | null>(null);
  const zipInputRef = useRef<HTMLInputElement>(null);

  useEffect(() => {
    let cancelled = false;
    IconPackManager.discoverPacks().then((list) => {
      if (!cancelled) setCatalog(list);
    });
    return () => {
      cancelled = true;
    };
  }, [activeIconPackVersion]);

  useEffect(() => {
    if (!previewPackId || previewPackId.startsWith('app.aether.pack.')) return;
    if (IconPackManager.getCachedSync(previewPackId)) return;
    IconPackManager.loadPack(previewPackId).catch(() => {});
  }, [previewPackId]);

  const activePackId = prefs.iconPackPackage || IconPackManager.DEFAULT_PACK_ID;
  const activePackMeta = catalog.find((p) => p.id === activePackId);

  const gridKeys = useMemo(() => {
    const cached = IconPackManager.getCachedSync(previewPackId);
    if (!cached) return CANONICAL_ICON_KEYS.slice(0, 36);
    const available = new Set([
      ...Object.keys(cached.icons),
      ...Object.keys(cached.pngIcons ?? {}),
    ]);
    const prioritized = CANONICAL_ICON_KEYS.filter((k) => available.has(k));
    const extras = Array.from(available).filter(
      (k) => !(CANONICAL_ICON_KEYS as readonly string[]).includes(k),
    );
    return [...prioritized, ...extras].slice(0, 36);
  }, [previewPackId, activeIconPackVersion]);

  const filteredCatalog = useMemo(() => {
    const q = searchQuery.trim().toLowerCase();
    if (!q) return catalog;
    return catalog.filter(
      (p) =>
        p.name.toLowerCase().includes(q) ||
        p.author.toLowerCase().includes(q) ||
        p.style.toLowerCase().includes(q),
    );
  }, [catalog, searchQuery]);

  const previewApps = useMemo(() => {
    const list = previewTab === 'HOME' ? apps.filter((a) => a.isPinnedHome) : apps;
    return list.filter((a) => !a.isHidden).slice(0, 4);
  }, [apps, previewTab]);

  const editableApps = useMemo(
    () =>
      apps
        .filter((a) => !a.isHidden)
        .sort((a, b) => getDisplayLabel(a).localeCompare(getDisplayLabel(b)))
        .slice(0, 12),
    [apps],
  );

  const handleZip = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file) return;
    try {
      await importIconPackZip(file);
    } catch (err) {
      showToast(err instanceof Error ? err.message : 'Unable to import icon pack zip.');
    }
  };

  return (
    <div
      className="flex-1 flex flex-col overflow-hidden aether-step-fade"
      style={{ backgroundColor: 'var(--aether-bg)', color: 'var(--aether-on-surface)' }}
    >
      <div className="flex-1 overflow-y-auto aether-no-scrollbar px-6 pt-4 pb-10">
        {/* Top Bar */}
        <header className="flex items-center justify-between mb-5">
          <button
            type="button"
            onClick={onBack}
            className="flex items-center gap-2 text-[14px] cursor-pointer hover:opacity-80"
          >
            <ArrowLeft size={17} strokeWidth={1.75} />
            <span className="font-medium">Iconography</span>
          </button>

          <button
            type="button"
            onClick={restoreDefaultIcons}
            className="flex items-center gap-1 text-[11px] font-aether-mono cursor-pointer hover:opacity-80"
            style={{ color: 'var(--aether-on-surface-variant)' }}
          >
            <RotateCcw size={11} />
            <span>Restore</span>
          </button>
        </header>

        {/* Before / After Comparison Toggle */}
        <div
          className="flex items-center justify-between border rounded-lg p-1 mb-5"
          style={{
            backgroundColor: 'var(--aether-surface)',
            borderColor: 'var(--aether-border)',
          }}
        >
          <button
            type="button"
            onClick={() => setAfterMode(true)}
            className="flex-1 py-1.5 rounded-md text-[12px] font-medium cursor-pointer transition-colors"
            style={{
              backgroundColor: afterMode ? 'var(--aether-accent-subtle)' : 'transparent',
              color: afterMode ? 'var(--aether-accent)' : 'var(--aether-on-surface-variant)',
            }}
          >
            After · Aether
          </button>
          <button
            type="button"
            onClick={() => setAfterMode(false)}
            className="flex-1 py-1.5 rounded-md text-[12px] font-medium cursor-pointer transition-colors"
            style={{
              backgroundColor: !afterMode ? 'var(--aether-surface-container-high)' : 'transparent',
              color: !afterMode ? 'var(--aether-on-surface)' : 'var(--aether-on-surface-variant)',
            }}
          >
            Before · System
          </button>
        </div>

        {/* Live Preview Panel */}
        <section
          className="rounded-xl border p-4 mb-6"
          style={{
            backgroundColor: 'var(--aether-surface)',
            borderColor: 'var(--aether-border)',
          }}
        >
          <div
            className="flex items-center gap-5 border-b mb-4"
            style={{ borderColor: 'var(--aether-border)' }}
          >
            {(['HOME', 'DRAWER'] as const).map((t) => {
              const active = previewTab === t;
              return (
                <button
                  key={t}
                  type="button"
                  onClick={() => setPreviewTab(t)}
                  className="pb-2 text-[11px] font-aether-mono uppercase -mb-px cursor-pointer"
                  style={{
                    color: active ? 'var(--aether-on-surface)' : 'var(--aether-on-surface-disabled)',
                    borderBottom: active ? '1.5px solid var(--aether-accent)' : '1.5px solid transparent',
                  }}
                >
                  {t}
                </button>
              );
            })}
          </div>

          <div className="grid grid-cols-4 gap-3 py-1">
            {previewApps.map((app) => (
              <div key={app.key} className="flex flex-col items-center gap-2">
                <div
                  className="w-11 h-11 rounded-xl flex items-center justify-center border"
                  style={{
                    backgroundColor: afterMode ? 'var(--aether-bg)' : `${app.accentHex}22`,
                    borderColor: afterMode ? 'var(--aether-border)' : `${app.accentHex}55`,
                  }}
                >
                  <AppIconGlyph
                    app={app}
                    sizePx={20}
                    iconPackPackage={afterMode ? activePackId : null}
                    overrideDrawable={afterMode ? prefs.iconOverrides[app.key] : undefined}
                    color={
                      afterMode
                        ? prefs.iconAutoRecolorAccent
                          ? 'var(--aether-accent)'
                          : 'var(--aether-on-surface)'
                        : app.accentHex
                    }
                  />
                </div>
                <span
                  className="text-[11px] truncate max-w-full"
                  style={{ color: 'var(--aether-on-surface-variant)' }}
                >
                  {getDisplayLabel(app)}
                </span>
              </div>
            ))}
          </div>
        </section>

        {/* Active Pack Strip + Import + Auto Recolor */}
        <section className="mb-6">
          <div className="flex items-center justify-between border-y py-3.5" style={{ borderColor: 'var(--aether-border)' }}>
            <div>
              <div className="text-[14px] font-medium">
                {activePackMeta?.name ?? activePackId}
              </div>
              <div
                className="text-[11px] font-aether-mono"
                style={{ color: 'var(--aether-on-surface-disabled)' }}
              >
                Active pack · {catalog.length} available
              </div>
            </div>

            <button
              type="button"
              onClick={() => zipInputRef.current?.click()}
              className="flex items-center gap-1.5 px-3 py-1.5 rounded-md border text-[11px] font-aether-mono cursor-pointer hover:border-[var(--aether-accent)]"
              style={{ borderColor: 'var(--aether-border)', color: 'var(--aether-accent)' }}
            >
              <Upload size={11} />
              <span>Import ZIP</span>
            </button>
            <input
              ref={zipInputRef}
              type="file"
              accept=".zip"
              className="hidden"
              onChange={handleZip}
            />
          </div>

          <div
            className="flex items-center justify-between border-b py-3.5"
            style={{ borderColor: 'var(--aether-border)' }}
          >
            <div>
              <div className="text-[13.5px]">Recolor Monochrome Icons</div>
              <div
                className="text-[11px]"
                style={{ color: 'var(--aether-on-surface-variant)' }}
              >
                Tint SVG icons with active accent color
              </div>
            </div>
            <AetherSwitch
              checked={prefs.iconAutoRecolorAccent}
              onCheckedChange={(v) => updatePrefs({ iconAutoRecolorAccent: v })}
              ariaLabel="Recolor monochrome icons"
            />
          </div>

          {/* Expandable 10-Pack Browser + 6x6 SVG Grid */}
          <button
            type="button"
            onClick={() => setBrowseOpen((v) => !v)}
            className="w-full py-3 flex items-center justify-between text-[12px] font-aether-mono cursor-pointer"
            style={{ color: 'var(--aether-accent)' }}
          >
            <span>{browseOpen ? 'Hide 10 Icon Packs' : 'Browse 10 Packs & 6×6 Grid'}</span>
            {browseOpen ? <ChevronUp size={14} /> : <ChevronDown size={14} />}
          </button>

          {browseOpen && (
            <div className="space-y-4 pt-2 aether-fade-up">
              <input
                type="text"
                value={searchQuery}
                onChange={(e) => setSearchQuery(e.target.value)}
                placeholder="Search packs (lucide, tabler, phosphor…)"
                className="w-full bg-transparent border-b py-2 text-[13px] outline-none"
                style={{ borderColor: 'var(--aether-border)' }}
              />

              {/* 6x6 Live Preview Grid */}
              <div
                className="rounded-xl border p-3"
                style={{
                  backgroundColor: 'var(--aether-surface)',
                  borderColor: 'var(--aether-border)',
                }}
              >
                <div className="flex items-center justify-between mb-2">
                  <span
                    className="text-[10px] font-aether-mono uppercase"
                    style={{ color: 'var(--aether-on-surface-disabled)' }}
                  >
                    6×6 Preview · {previewPackId}
                  </span>
                  {previewPackId !== activePackId && (
                    <button
                      type="button"
                      onClick={() => applyIconPack(previewPackId)}
                      className="text-[11px] font-aether-mono cursor-pointer"
                      style={{ color: 'var(--aether-accent)' }}
                    >
                      Apply Pack
                    </button>
                  )}
                </div>
                <div className="grid grid-cols-6 gap-2.5">
                  {gridKeys.map((key) => {
                    const resolved = IconPackManager.getResolvedIconSync(previewPackId, key, true);
                    const Fallback = ICON_MAP[key];
                    return (
                      <div
                        key={key}
                        className="aspect-square flex items-center justify-center rounded-md border"
                        style={{
                          borderColor: 'var(--aether-border)',
                          backgroundColor: 'var(--aether-bg)',
                        }}
                      >
                        {resolved ? (
                          <SvgRenderer
                            svgMarkup={resolved.kind === 'svg' ? resolved.data : undefined}
                            pngFallbackUrl={resolved.kind === 'png' ? resolved.data : undefined}
                            sizePx={16}
                            color={
                              prefs.iconAutoRecolorAccent
                                ? 'var(--aether-accent)'
                                : 'var(--aether-on-surface)'
                            }
                          />
                        ) : Fallback ? (
                          <Fallback size={15} strokeWidth={1.65} />
                        ) : null}
                      </div>
                    );
                  })}
                </div>
              </div>

              {/* Pack List */}
              <ul className="divide-y divide-[var(--aether-border)] border-y" style={{ borderColor: 'var(--aether-border)' }}>
                {filteredCatalog.map((pack) => {
                  const selected = pack.id === activePackId;
                  return (
                    <li
                      key={pack.id}
                      className="flex items-center justify-between py-2.5"
                      style={{ borderColor: 'var(--aether-border)' }}
                    >
                      <button
                        type="button"
                        onClick={() => setPreviewPackId(pack.id)}
                        className="flex-1 text-left cursor-pointer"
                      >
                        <div className="text-[13.5px]">{pack.name}</div>
                        <div
                          className="text-[11px] font-aether-mono"
                          style={{ color: 'var(--aether-on-surface-disabled)' }}
                        >
                          {pack.style} · {pack.iconCount} icons
                        </div>
                      </button>
                      <button
                        type="button"
                        onClick={() => {
                          setPreviewPackId(pack.id);
                          applyIconPack(pack.id, pack.name);
                        }}
                        className="px-2.5 py-1 rounded-md border text-[11px] font-aether-mono cursor-pointer flex items-center gap-1"
                        style={{
                          borderColor: selected ? 'var(--aether-accent)' : 'var(--aether-border)',
                          color: selected ? 'var(--aether-accent)' : 'var(--aether-on-surface-variant)',
                        }}
                      >
                        {selected && <Check size={11} />}
                        <span>{selected ? 'Active' : 'Apply'}</span>
                      </button>
                    </li>
                  );
                })}
              </ul>
            </div>
          )}
        </section>

        {/* Per-App Overrides */}
        <section>
          <div
            className="text-[11px] font-aether-mono uppercase tracking-[0.06em] mb-2"
            style={{ color: 'var(--aether-on-surface-disabled)' }}
          >
            Installed Apps · Tap to change icon
          </div>
          <ul className="divide-y divide-[var(--aether-border)] border-y" style={{ borderColor: 'var(--aether-border)' }}>
            {editableApps.map((app) => {
              const hasOverride = Boolean(prefs.iconOverrides[app.key]);
              return (
                <li key={app.key} style={{ borderColor: 'var(--aether-border)' }}>
                  <button
                    type="button"
                    onClick={() => setOverrideTarget(app)}
                    className="w-full flex items-center justify-between min-h-[48px] cursor-pointer hover:opacity-85"
                  >
                    <span className="flex items-center gap-3">
                      <AppIconGlyph
                        app={app}
                        sizePx={18}
                        iconPackPackage={activePackId}
                        overrideDrawable={prefs.iconOverrides[app.key]}
                        color="var(--aether-on-surface)"
                      />
                      <span className="text-[14px]">{getDisplayLabel(app)}</span>
                    </span>
                    <span
                      className="text-[11px] font-aether-mono"
                      style={{
                        color: hasOverride
                          ? 'var(--aether-accent)'
                          : 'var(--aether-on-surface-disabled)',
                      }}
                    >
                      {hasOverride ? 'Custom' : 'Default'}
                    </span>
                  </button>
                </li>
              );
            })}
          </ul>
        </section>
      </div>

      {/* Single-Icon Override Sheet */}
      {overrideTarget && (
        <div
          className="fixed inset-0 z-50 flex items-end justify-center"
          style={{ backgroundColor: 'rgba(8, 9, 11, 0.72)' }}
          onClick={() => setOverrideTarget(null)}
        >
          <div
            className="w-full max-w-[430px] rounded-t-2xl border-t px-6 pt-3 pb-7 aether-sheet-slide max-h-[65vh] flex flex-col"
            style={{
              backgroundColor: 'var(--aether-surface)',
              borderColor: 'var(--aether-border)',
            }}
            onClick={(e) => e.stopPropagation()}
          >
            <div
              className="w-10 h-1 rounded-full mx-auto mb-4"
              style={{ backgroundColor: 'var(--aether-border-bright)' }}
            />
            <div className="flex items-center justify-between mb-4">
              <span className="text-[15px] font-medium">
                Icon for {getDisplayLabel(overrideTarget)}
              </span>
              <button
                type="button"
                onClick={() => {
                  const next = { ...prefs.iconOverrides };
                  delete next[overrideTarget.key];
                  updatePrefs({ iconOverrides: next });
                  setOverrideTarget(null);
                  showToast('Reset icon override');
                }}
                className="text-[11px] font-aether-mono cursor-pointer"
                style={{ color: 'var(--aether-accent)' }}
              >
                Reset
              </button>
            </div>
            <div className="grid grid-cols-6 gap-2.5 overflow-y-auto aether-no-scrollbar">
              {OVERRIDE_ICON_NAMES.map((name) => {
                const Ic = ICON_MAP[name];
                return (
                  <button
                    key={name}
                    type="button"
                    onClick={() => {
                      updatePrefs({
                        iconOverrides: {
                          ...prefs.iconOverrides,
                          [overrideTarget.key]: name,
                        },
                      });
                      setOverrideTarget(null);
                      showToast(`Updated ${getDisplayLabel(overrideTarget)} icon`);
                    }}
                    className="aspect-square flex items-center justify-center rounded-lg border cursor-pointer hover:border-[var(--aether-accent)]"
                    style={{
                      borderColor: 'var(--aether-border)',
                      backgroundColor: 'var(--aether-bg)',
                    }}
                  >
                    <Ic size={18} strokeWidth={1.65} />
                  </button>
                );
              })}
            </div>
          </div>
        </div>
      )}
    </div>
  );
};
