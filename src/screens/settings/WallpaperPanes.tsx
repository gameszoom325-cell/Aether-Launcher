import React, { useRef, useState } from 'react';
import { ArrowLeft, Upload } from 'lucide-react';
import { useLauncher, type WallpaperPreviewSession } from '../../state/launcherStore';
import {
  type WallpaperLibraryItem,
  WallpaperPresets,
} from '../../models/types';
import { SliderRow } from '../../components/UiPrimitives';
import { processWallpaperFile } from '../../state/colorExtract';

type SurfaceTab = 'HOME' | 'DRAWER' | 'LOCK';

const OLED_PRESETS = [
  { id: WallpaperPresets.SOLID, label: 'Pure', hex: '#08090B' },
  { id: WallpaperPresets.MIDNIGHT_IRIS, label: 'Slate', hex: '#101214' },
  { id: WallpaperPresets.ELECTRIC_HORIZON, label: 'Matte', hex: '#16191D' },
  { id: WallpaperPresets.OBSIDIAN_RIDGE, label: 'Dusk', hex: '#12233D' },
];

export const WallpaperCustomizerPane: React.FC<{ onBack: () => void }> = ({ onBack }) => {
  const {
    prefs,
    updatePrefs,
    addWallpaperToLibrary,
    getWallpaperDataUrl,
    showToast,
  } = useLauncher();

  const [tab, setTab] = useState<SurfaceTab>('HOME');
  const fileRef = useRef<HTMLInputElement>(null);

  const activeDataUrl = getWallpaperDataUrl(tab === 'DRAWER' ? 'DRAWER' : 'HOME');
  const activeBg =
    OLED_PRESETS.find(
      (p) => p.id === (tab === 'DRAWER' ? prefs.drawerWallpaperId : prefs.wallpaperId),
    )?.hex ?? '#08090B';

  const handleUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    e.target.value = '';
    if (!file) return;
    try {
      const processed = await processWallpaperFile(file);
      const item: WallpaperLibraryItem = {
        id: `wp_${Date.now()}`,
        displayName: file.name.replace(/\.[^.]+$/, '').slice(0, 24) || 'Wallpaper',
        dataUrl: processed.dataUrl,
        thumbnailUrl: processed.thumbnailUrl,
        formatLabel: processed.formatLabel,
        widthPx: processed.widthPx,
        heightPx: processed.heightPx,
        sizeBytes: file.size,
        accentHex: processed.accentHex,
        secondaryHex: processed.secondaryHex,
        addedAtMs: Date.now(),
        lastAppliedAtMs: Date.now(),
      };
      addWallpaperToLibrary(item);
      if (tab === 'DRAWER') {
        updatePrefs({
          drawerSameAsHome: false,
          drawerWallpaperId: WallpaperPresets.GALLERY,
          drawerActiveWallpaperLibraryId: item.id,
        });
      } else {
        updatePrefs({
          wallpaperId: WallpaperPresets.GALLERY,
          activeWallpaperLibraryId: item.id,
        });
      }
      showToast(`Applied ${item.displayName}`);
    } catch {
      showToast('Could not process image file.');
    }
  };

  return (
    <div
      className="flex-1 flex flex-col overflow-hidden aether-step-fade"
      style={{ backgroundColor: 'var(--aether-bg)', color: 'var(--aether-on-surface)' }}
    >
      <div className="flex-1 overflow-y-auto aether-no-scrollbar px-6 pt-4 pb-10">
        {/* Header */}
        <header className="flex items-center justify-between mb-5">
          <button
            type="button"
            onClick={onBack}
            className="flex items-center gap-2 text-[14px] cursor-pointer hover:opacity-80"
          >
            <ArrowLeft size={17} strokeWidth={1.75} />
            <span className="font-medium">Wallpaper</span>
          </button>

          <button
            type="button"
            onClick={() => fileRef.current?.click()}
            className="flex items-center gap-1.5 text-[11px] font-aether-mono cursor-pointer hover:opacity-80"
            style={{ color: 'var(--aether-accent)' }}
          >
            <Upload size={11} />
            <span>Import</span>
          </button>
          <input
            ref={fileRef}
            type="file"
            accept="image/*"
            className="hidden"
            onChange={handleUpload}
          />
        </header>

        {/* Underline Tabs */}
        <div
          className="flex items-center gap-6 border-b mb-5"
          style={{ borderColor: 'var(--aether-border)' }}
        >
          {(
            [
              ['HOME', 'Home'],
              ['DRAWER', 'Drawer'],
              ['LOCK', 'Lockscreen'],
            ] as Array<[SurfaceTab, string]>
          ).map(([id, label]) => {
            const active = tab === id;
            return (
              <button
                key={id}
                type="button"
                onClick={() => setTab(id)}
                className="pb-2.5 text-[12px] font-medium -mb-px cursor-pointer"
                style={{
                  color: active ? 'var(--aether-on-surface)' : 'var(--aether-on-surface-variant)',
                  borderBottom: active ? '1.5px solid var(--aether-accent)' : '1.5px solid transparent',
                }}
              >
                {label}
              </button>
            );
          })}
        </div>

        {/* 300px Live Preview Frame */}
        <section
          className="relative w-full h-[300px] rounded-xl border overflow-hidden mb-6"
          style={{
            borderColor: 'var(--aether-border)',
            backgroundColor: activeBg,
          }}
        >
          {activeDataUrl ? (
            <img
              src={activeDataUrl}
              alt="Wallpaper preview"
              className="absolute inset-0 w-full h-full object-cover"
              style={{
                transform: `scale(${prefs.wallpaperZoom})`,
                filter:
                  tab === 'DRAWER' && prefs.drawerWallpaperBlurDp > 0
                    ? `blur(${prefs.drawerWallpaperBlurDp}px)`
                    : undefined,
              }}
            />
          ) : (
            <svg
              viewBox="0 0 360 300"
              className="absolute inset-0 w-full h-full"
              preserveAspectRatio="xMidYMid slice"
            >
              <circle cx="260" cy="84" r="38" fill="#1D2126" opacity="0.6" />
              <path
                d="M0 230 Q100 175 190 218 T360 198 L360 300 L0 300 Z"
                fill="#16191D"
              />
              <path
                d="M0 260 Q140 220 260 250 T360 235 L360 300 L0 300 Z"
                fill="#101214"
              />
            </svg>
          )}

          {/* OLED Dimming Overlay */}
          <div
            className="absolute inset-0 pointer-events-none"
            style={{
              backgroundColor: '#08090B',
              opacity: tab === 'DRAWER' ? prefs.drawerScrimAlpha : prefs.scrimAlpha,
            }}
          />

          {/* Preview Clock Overlay */}
          <div className="relative z-10 h-full flex flex-col justify-between p-5">
            <span className="text-[10px] font-aether-mono text-[#9CA3AF]">
              {tab} PREVIEW
            </span>
            <div>
              <div className="font-aether-clock text-[44px] leading-none text-[#F5F7FA] tracking-[-0.03em]">
                09:41
              </div>
              <div className="text-[12px] text-[#9CA3AF] mt-1">
                {new Date().toLocaleDateString(undefined, {
                  weekday: 'long',
                  day: 'numeric',
                  month: 'long',
                })}
              </div>
            </div>
          </div>
        </section>

        {/* OLED Surface Presets */}
        <section className="mb-6">
          <div
            className="text-[11px] font-aether-mono uppercase tracking-[0.06em] mb-3"
            style={{ color: 'var(--aether-on-surface-disabled)' }}
          >
            OLED Surface Presets
          </div>
          <div className="grid grid-cols-4 gap-2">
            {OLED_PRESETS.map((p) => {
              const currentId = tab === 'DRAWER' ? prefs.drawerWallpaperId : prefs.wallpaperId;
              const active = currentId === p.id;
              return (
                <button
                  key={p.id}
                  type="button"
                  onClick={() => {
                    if (tab === 'DRAWER') {
                      updatePrefs({
                        drawerSameAsHome: false,
                        drawerWallpaperId: p.id,
                        drawerActiveWallpaperLibraryId: null,
                      });
                    } else {
                      updatePrefs({
                        wallpaperId: p.id,
                        activeWallpaperLibraryId: null,
                      });
                    }
                  }}
                  className="flex flex-col items-center gap-1.5 cursor-pointer"
                >
                  <span
                    className="w-full h-12 rounded-lg border transition-colors"
                    style={{
                      backgroundColor: p.hex,
                      borderColor: active
                        ? 'var(--aether-accent)'
                        : 'var(--aether-border-bright)',
                    }}
                  />
                  <span
                    className="text-[11px] font-aether-mono"
                    style={{
                      color: active
                        ? 'var(--aether-accent)'
                        : 'var(--aether-on-surface-variant)',
                    }}
                  >
                    {p.label}
                  </span>
                </button>
              );
            })}
          </div>
        </section>

        {/* 2px Reference Sliders */}
        <section
          className="border-t pt-4"
          style={{ borderColor: 'var(--aether-border)' }}
        >
          <SliderRow
            label="OLED Dimming"
            valueText={`${Math.round((tab === 'DRAWER' ? prefs.drawerScrimAlpha : prefs.scrimAlpha) * 100)}%`}
            value={tab === 'DRAWER' ? prefs.drawerScrimAlpha : prefs.scrimAlpha}
            min={0}
            max={0.85}
            step={0.05}
            onChange={(v) =>
              tab === 'DRAWER'
                ? updatePrefs({ drawerScrimAlpha: Number(v.toFixed(2)) })
                : updatePrefs({ scrimAlpha: Number(v.toFixed(2)) })
            }
          />
          <SliderRow
            label="Drawer Blur"
            valueText={`${Math.round(prefs.drawerWallpaperBlurDp)}px`}
            value={prefs.drawerWallpaperBlurDp}
            min={0}
            max={24}
            step={1}
            onChange={(v) => updatePrefs({ drawerWallpaperBlurDp: v })}
          />
          <SliderRow
            label="Crop & Zoom"
            valueText={`${prefs.wallpaperZoom.toFixed(2)}×`}
            value={prefs.wallpaperZoom}
            min={1}
            max={1.8}
            step={0.05}
            onChange={(v) => updatePrefs({ wallpaperZoom: Number(v.toFixed(2)) })}
          />
        </section>
      </div>
    </div>
  );
};

export const FullScreenWallpaperPreview: React.FC<{ session: WallpaperPreviewSession }> = ({
  session,
}) => {
  const { setWallpaperPreview, applyWallpaperPreview } = useLauncher();
  return (
    <div className="fixed inset-0 z-50 bg-[#08090B] flex flex-col justify-between p-6">
      <div className="flex items-center justify-between">
        <span className="text-[12px] font-aether-mono text-[#9CA3AF]">
          {session.displayName || 'Wallpaper Preview'}
        </span>
        <button
          type="button"
          onClick={() => setWallpaperPreview(null)}
          className="text-[12px] font-aether-mono text-[#F5F7FA] cursor-pointer"
        >
          Cancel
        </button>
      </div>
      <div className="flex-1 flex items-center justify-center my-6">
        {session.dataUrl ? (
          <img
            src={session.dataUrl}
            alt="Preview"
            className="max-h-full max-w-full rounded-xl border border-[#22252A] object-cover"
          />
        ) : (
          <div className="w-64 h-96 rounded-xl border border-[#22252A] bg-[#101214]" />
        )}
      </div>
      <button
        type="button"
        onClick={() =>
          applyWallpaperPreview({
            applyTarget: session.target,
            scaleMode: 'CROP',
            zoom: 1,
            offsetX: 0,
            offsetY: 0,
            scrimAlpha: 0.25,
            scrimTone: 'DARK',
            blurDp: 0,
            opacity: 1,
            gradientVignetteEnabled: false,
            textShadowEnabled: false,
          })
        }
        className="w-full h-12 rounded-full bg-[#2563EB] text-white text-[14px] font-medium cursor-pointer"
      >
        Apply Wallpaper
      </button>
    </div>
  );
};
