import React from 'react';
import { useLauncher } from '../../state/launcherStore';
import { WallpaperLayer } from '../../components/WallpaperLayer';
import { ClockDisplay } from '../../components/ClockDisplay';
import { folderShapeRadius } from '../../components/AppIcon';
import {
  AetherSwitch,
  HairlineDivider,
  SectionHeader,
  SegmentedControl,
  SettingsRow,
  SliderRow,
  TopBar,
} from '../../components/UiPrimitives';
import {
  type DrawerLayoutMode,
  type DrawerSortMode,
  type FolderIconPreviewMode,
  type FolderStyle,
  type HomeClockStyle,
  type HomeDateFormat,
  type HomeLayoutMode,
  type HomeWidgetPosition,
} from '../../models/types';

export const HomeDrawerPane: React.FC<{ onBack: () => void }> = ({ onBack }) => {
  const { prefs, updatePrefs, isDarkTheme, getWallpaperDataUrl, clearSearchHistory } = useLauncher();

  const clockStyles: HomeClockStyle[] = ['INLINE', 'STACKED', 'MINIMAL', 'LARGE'];
  const dateFormats: HomeDateFormat[] = ['SHORT_UPPER', 'FULL', 'NUMERIC', 'HIDDEN'];
  const widgetPositions: HomeWidgetPosition[] = ['HIDDEN', 'ABOVE_APPS', 'BOTTOM'];
  const homeLayouts: HomeLayoutMode[] = ['LIST', 'GRID'];
  const drawerLayouts: DrawerLayoutMode[] = ['LIST', 'GRID'];
  const drawerSorts: DrawerSortMode[] = ['ALPHABETICAL', 'RECENTLY_UPDATED', 'REVERSE_ALPHA'];
  const folderStyles: FolderStyle[] = ['SQUIRCLE', 'PILL', 'MINIMAL'];
  const previewModes: FolderIconPreviewMode[] = ['GRID_2X2', 'STACK', 'LETTER'];

  const homeDataUrl = getWallpaperDataUrl('HOME');

  return (
    <div className="flex flex-col h-full">
      <TopBar title="Home & Drawer" onBack={onBack} />
      <div className="flex-1 overflow-y-auto aether-scroll px-5 pb-10 space-y-4">
        {/* Live Preview */}
        <div className="relative h-[164px] aether-card overflow-hidden shrink-0">
          <WallpaperLayer
            wallpaperId={prefs.wallpaperId}
            customDataUrl={homeDataUrl}
            scrimAlpha={prefs.scrimAlpha}
            blurDp={prefs.wallpaperBlurDp}
            opacity={prefs.wallpaperOpacity}
            gradientVignetteEnabled={prefs.gradientVignetteEnabled}
            isDarkTheme={isDarkTheme}
          />
          <div className="relative z-10 h-full flex flex-col justify-between p-4">
            <ClockDisplay
              now={new Date(2026, 11, 26, 14, 41)}
              styleOption={prefs.homeClockStyle}
              clockScale={Math.max(0.45, Math.min(0.86, prefs.homeClockScale * 0.62))}
              dateFormat={prefs.homeDateFormat}
              use24Hour={prefs.homeClockUse24Hour}
              primaryColor={isDarkTheme ? '#F2F2F4' : '#111113'}
              secondaryColor={isDarkTheme ? '#90909A' : '#60606A'}
              accentColor={isDarkTheme ? '#90909A' : '#60606A'}
              animationsEnabled={false}
              textShadowEnabled={false}
              isDarkBackdrop={isDarkTheme}
            />
            <div className="flex items-center gap-2.5">
              {Array.from({ length: Math.min(prefs.homeGridColumns, 4) }).map((_, idx) => (
                <div
                  key={idx}
                  style={{
                    width: Math.round(prefs.homeIconSizeDp * 0.6),
                    height: Math.round(prefs.homeIconSizeDp * 0.6),
                    borderRadius: folderShapeRadius(prefs.folderStyle, Math.round(prefs.homeIconSizeDp * 0.6)),
                    backgroundColor: isDarkTheme ? 'rgba(255,255,255,0.08)' : 'rgba(0,0,0,0.07)',
                    border: isDarkTheme ? '1px solid rgba(255,255,255,0.1)' : '1px solid rgba(0,0,0,0.08)',
                  }}
                />
              ))}
              {prefs.homeShowLabels && (
                <span className="font-aether-mono text-[11px]" style={{ color: isDarkTheme ? '#90909A' : '#60606A' }}>
                  {prefs.homeGridColumns} cols · {prefs.homeIconSizeDp}dp
                </span>
              )}
            </div>
          </div>
        </div>

        {/* HOME */}
        <SectionHeader title="Home Screen" />
        <div className="space-y-3">
          <div>
            <div className="text-sm font-medium mb-2 px-1" style={{ color: 'var(--aether-on-surface)' }}>
              Clock style
            </div>
            <SegmentedControl
              options={['Inline', 'Stacked', 'Minimal', 'Large']}
              selectedIndex={Math.max(0, clockStyles.indexOf(prefs.homeClockStyle))}
              onSelect={(i) => updatePrefs({ homeClockStyle: clockStyles[i] })}
            />
          </div>

          <SettingsRow
            title="24-hour clock format"
            subtitle={prefs.homeClockUse24Hour ? 'Showing 14:41' : 'Showing 02:41 PM'}
            trailingContent={
              <AetherSwitch
                checked={prefs.homeClockUse24Hour}
                onCheckedChange={(v) => updatePrefs({ homeClockUse24Hour: v })}
              />
            }
          />

          <SliderRow
            label="Clock size"
            valueText={`${Math.round(prefs.homeClockScale * 100)}%`}
            value={prefs.homeClockScale}
            min={0.75}
            max={1.4}
            step={0.05}
            onChange={(v) => updatePrefs({ homeClockScale: v })}
          />

          <div>
            <div className="text-sm font-medium mb-2 px-1" style={{ color: 'var(--aether-on-surface)' }}>
              Date display
            </div>
            <SegmentedControl
              options={['Short', 'Full', 'Numeric', 'Hidden']}
              selectedIndex={dateFormats.indexOf(prefs.homeDateFormat)}
              onSelect={(i) => updatePrefs({ homeDateFormat: dateFormats[i] })}
            />
          </div>

          <div>
            <div className="text-sm font-medium mb-2 px-1" style={{ color: 'var(--aether-on-surface)' }}>
              Home widget strip position
            </div>
            <SegmentedControl
              options={['Hidden', 'Above', 'Bottom']}
              selectedIndex={widgetPositions.indexOf(prefs.homeWidgetPosition)}
              onSelect={(i) => updatePrefs({ homeWidgetPosition: widgetPositions[i] })}
            />
          </div>

          <div>
            <div className="text-sm font-medium mb-2 px-1" style={{ color: 'var(--aether-on-surface)' }}>
              Home layout
            </div>
            <SegmentedControl
              options={['List', 'Grid']}
              selectedIndex={homeLayouts.indexOf(prefs.homeLayoutMode)}
              onSelect={(i) => updatePrefs({ homeLayoutMode: homeLayouts[i] })}
            />
          </div>

          {prefs.homeLayoutMode === 'GRID' && (
            <div>
              <div className="text-sm font-medium mb-2 px-1" style={{ color: 'var(--aether-on-surface)' }}>
                Home grid columns
              </div>
              <SegmentedControl
                options={['3', '4', '5']}
                selectedIndex={Math.max(0, Math.min(2, prefs.homeGridColumns - 3))}
                onSelect={(i) => updatePrefs({ homeGridColumns: i + 3 })}
              />
            </div>
          )}

          <SliderRow
            label="Home icon size"
            valueText={`${prefs.homeIconSizeDp} dp`}
            value={prefs.homeIconSizeDp}
            min={32}
            max={56}
            onChange={(v) => updatePrefs({ homeIconSizeDp: Math.round(v) })}
          />
          <SliderRow
            label="Home spacing"
            valueText={`${prefs.homeRowSpacingDp} dp`}
            value={prefs.homeRowSpacingDp}
            min={0}
            max={12}
            onChange={(v) => updatePrefs({ homeRowSpacingDp: Math.round(v) })}
          />
        </div>

        <HairlineDivider />
        <SettingsRow
          title="Show icons on Home"
          subtitle="Disable for an ultra-minimal text-only Home."
          trailingContent={
            <AetherSwitch
              checked={prefs.showIconsOnHome}
              onCheckedChange={(v) => updatePrefs({ showIconsOnHome: v })}
            />
          }
        />
        <HairlineDivider />
        <SettingsRow
          title="Show labels on Home"
          subtitle="Hide names for a clean icon-only layout."
          trailingContent={
            <AetherSwitch
              checked={prefs.homeShowLabels}
              onCheckedChange={(v) => updatePrefs({ homeShowLabels: v })}
            />
          }
        />

        <HairlineDivider />
        {/* DRAWER */}
        <SectionHeader title="App Drawer" />
        <div className="space-y-3">
          <div>
            <div className="text-sm font-medium mb-2 px-1" style={{ color: 'var(--aether-on-surface)' }}>
              Drawer layout
            </div>
            <SegmentedControl
              options={['List', 'Grid']}
              selectedIndex={drawerLayouts.indexOf(prefs.drawerLayoutMode)}
              onSelect={(i) => updatePrefs({ drawerLayoutMode: drawerLayouts[i] })}
            />
          </div>

          {prefs.drawerLayoutMode === 'GRID' && (
            <div>
              <div className="text-sm font-medium mb-2 px-1" style={{ color: 'var(--aether-on-surface)' }}>
                Drawer grid columns
              </div>
              <SegmentedControl
                options={['3', '4', '5']}
                selectedIndex={Math.max(0, Math.min(2, prefs.drawerGridColumns - 3))}
                onSelect={(i) => updatePrefs({ drawerGridColumns: i + 3 })}
              />
            </div>
          )}

          <div>
            <div className="text-sm font-medium mb-2 px-1" style={{ color: 'var(--aether-on-surface)' }}>
              App sorting
            </div>
            <SegmentedControl
              options={['A–Z', 'Recent', 'Z–A']}
              selectedIndex={drawerSorts.indexOf(prefs.drawerSortMode)}
              onSelect={(i) => updatePrefs({ drawerSortMode: drawerSorts[i] })}
            />
          </div>

          <SliderRow
            label="Drawer icon size"
            valueText={`${prefs.drawerIconSizeDp} dp`}
            value={prefs.drawerIconSizeDp}
            min={32}
            max={56}
            onChange={(v) => updatePrefs({ drawerIconSizeDp: Math.round(v) })}
          />
        </div>

        <HairlineDivider />
        <SettingsRow
          title="Show labels in Drawer"
          trailingContent={
            <AetherSwitch
              checked={prefs.drawerShowLabels}
              onCheckedChange={(v) => updatePrefs({ drawerShowLabels: v })}
            />
          }
        />
        <HairlineDivider />
        <SettingsRow
          title="Show Recent section"
          subtitle="Recent or recently updated apps at the top."
          trailingContent={
            <AetherSwitch
              checked={prefs.drawerShowRecentSection}
              onCheckedChange={(v) => updatePrefs({ drawerShowRecentSection: v })}
            />
          }
        />
        <HairlineDivider />
        <SettingsRow
          title="Show Favorites section"
          subtitle="Apps starred in the drawer appear first."
          trailingContent={
            <AetherSwitch
              checked={prefs.drawerShowFavoritesSection}
              onCheckedChange={(v) => updatePrefs({ drawerShowFavoritesSection: v })}
            />
          }
        />

        <HairlineDivider />
        {/* FOLDERS & SEARCH */}
        <SectionHeader title="Folders & Search" />
        <div className="space-y-3">
          <div>
            <div className="text-sm font-medium mb-2 px-1" style={{ color: 'var(--aether-on-surface)' }}>
              Folder appearance
            </div>
            <SegmentedControl
              options={['Squircle', 'Pill', 'Minimal']}
              selectedIndex={folderStyles.indexOf(prefs.folderStyle)}
              onSelect={(i) => updatePrefs({ folderStyle: folderStyles[i] })}
            />
          </div>

          <div>
            <div className="text-sm font-medium mb-2 px-1" style={{ color: 'var(--aether-on-surface)' }}>
              Folder icon preview
            </div>
            <SegmentedControl
              options={['2×2 Grid', 'Stack', 'Letter']}
              selectedIndex={previewModes.indexOf(prefs.folderIconPreviewMode)}
              onSelect={(i) => updatePrefs({ folderIconPreviewMode: previewModes[i] })}
            />
          </div>
        </div>

        <HairlineDivider />
        <SettingsRow
          title="Clear recent search history"
          subtitle={`${prefs.recentSearchQueries.length} saved local queries`}
          disabled={prefs.recentSearchQueries.length === 0}
          onClick={clearSearchHistory}
        />
      </div>
    </div>
  );
};
