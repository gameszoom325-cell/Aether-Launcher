import React, { useMemo, useRef, useState } from 'react';
import { ChevronDown, Lock, MoreHorizontal, Search } from 'lucide-react';
import { useLauncher } from '../state/launcherStore';
import { AppIconGlyph } from '../components/AppIcon';
import { FloatingLetterIndicator } from '../components/UiPrimitives';
import { getDisplayLabel } from '../models/types';

export const AppDrawerScreen: React.FC = () => {
  const {
    apps,
    prefs,
    usageStats,
    notificationCounts,
    updatePrefs,
    launchApp,
    openAppContext,
    setScreen,
    runSearch,
  } = useLauncher();

  const [query, setQuery] = useState('');
  const [activeLetter, setActiveLetter] = useState<string | null>(null);
  const [tickVisible, setTickVisible] = useState(false);
  const sectionRefs = useRef<Record<string, HTMLDivElement | null>>({});
  const tickTimer = useRef<number | null>(null);

  const visibleApps = useMemo(
    () =>
      apps
        .filter((a) => !a.isHidden)
        .sort((a, b) => getDisplayLabel(a).localeCompare(getDisplayLabel(b))),
    [apps],
  );

  const recentApps = useMemo(() => {
    const scored = [...visibleApps].sort((a, b) => {
      const sa = usageStats[a.key]?.lastLaunchedMs ?? a.lastUpdatedMs ?? 0;
      const sb = usageStats[b.key]?.lastLaunchedMs ?? b.lastUpdatedMs ?? 0;
      return sb - sa;
    });
    return scored.slice(0, 4);
  }, [visibleApps, usageStats]);

  const filteredApps = useMemo(() => {
    if (!query.trim()) return visibleApps;
    return runSearch(query, false, 40)
      .filter((m): m is Extract<typeof m, { kind: 'app' }> => m.kind === 'app')
      .map((m) => m.app);
  }, [query, visibleApps, runSearch]);

  const grouped = useMemo(() => {
    const map = new Map<string, typeof visibleApps>();
    for (const app of filteredApps) {
      const ch = getDisplayLabel(app).slice(0, 1).toUpperCase();
      const letter = /[A-Z]/.test(ch) ? ch : '#';
      const list = map.get(letter) ?? [];
      list.push(app);
      map.set(letter, list);
    }
    return Array.from(map.entries()).sort(([a], [b]) => a.localeCompare(b));
  }, [filteredApps]);

  const letters = useMemo(() => grouped.map(([l]) => l), [grouped]);

  const jumpToLetter = (letter: string) => {
    setActiveLetter(letter);
    setTickVisible(true);
    if (tickTimer.current) window.clearTimeout(tickTimer.current);
    tickTimer.current = window.setTimeout(() => {
      setActiveLetter(null);
      setTickVisible(false);
    }, 650);
    const el = sectionRefs.current[letter];
    if (el) el.scrollIntoView({ behavior: 'smooth', block: 'start' });
  };

  const rightHanded = prefs.drawerRightHanded;

  return (
    <div
      className={`relative w-full h-full flex flex-col overflow-hidden aether-drawer-expand ${
        prefs.focusMonochrome ? 'aether-monochrome' : ''
      }`}
      style={{ backgroundColor: 'var(--aether-bg)', color: 'var(--aether-on-surface)' }}
    >
      <div className="w-full max-w-[430px] mx-auto h-full flex flex-col relative">
        {/* Top Navigation Strip (Reference Exact) */}
        <header className="px-5 pt-3 pb-2 flex items-center justify-between shrink-0">
          <button
            type="button"
            onClick={() => setScreen('home')}
            className="flex items-center gap-1.5 text-[12px] cursor-pointer hover:opacity-80"
            style={{ color: 'var(--aether-on-surface-variant)' }}
          >
            <ChevronDown size={15} strokeWidth={1.75} />
            <span>Home</span>
          </button>

          <div
            className="flex items-center gap-4 text-[11px] font-aether-mono"
            style={{ color: 'var(--aether-on-surface-variant)' }}
          >
            <button
              type="button"
              onClick={() => updatePrefs({ drawerRightHanded: !rightHanded })}
              className="cursor-pointer hover:opacity-100 transition-opacity"
              style={{ color: 'var(--aether-on-surface-variant)' }}
            >
              {rightHanded ? 'Right-hand' : 'Left-hand'}
            </button>
            <button
              type="button"
              onClick={() => setScreen('vault')}
              className="flex items-center gap-1 cursor-pointer hover:opacity-100 transition-opacity"
              style={{ color: 'var(--aether-on-surface-variant)' }}
            >
              <Lock size={11} />
              <span>Vault</span>
            </button>
          </div>
        </header>

        {/* Borderless Bottom-Lined Search Field */}
        <div className="px-5 pb-3 shrink-0">
          <div
            className="flex items-center gap-2.5 border-b py-2.5"
            style={{ borderColor: query ? 'var(--aether-accent)' : 'var(--aether-border)' }}
          >
            <Search
              size={15}
              strokeWidth={1.75}
              style={{ color: 'var(--aether-on-surface-variant)' }}
            />
            <input
              type="text"
              value={query}
              onChange={(e) => setQuery(e.target.value)}
              placeholder="Search apps, shortcuts, settings…"
              className="flex-1 bg-transparent outline-none text-[15px] placeholder:opacity-50"
              style={{ color: 'var(--aether-on-surface)' }}
            />
            {query && (
              <button
                type="button"
                onClick={() => setQuery('')}
                className="text-[11px] font-aether-mono cursor-pointer"
                style={{ color: 'var(--aether-on-surface-variant)' }}
              >
                Clear
              </button>
            )}
          </div>
        </div>

        {/* Main Scroll Area + Handedness A–Z Scrubber Rail */}
        <div
          className={`flex-1 flex min-h-0 overflow-hidden ${
            rightHanded ? 'flex-row' : 'flex-row-reverse'
          }`}
        >
          <div className="flex-1 overflow-y-auto aether-no-scrollbar px-5 pb-8">
            {/* Recent & Suggested Row */}
            {!query.trim() && prefs.drawerShowRecentSection && (
              <section className="pb-5">
                <div className="flex items-center justify-between mb-3">
                  <span
                    className="text-[11px] font-aether-mono uppercase tracking-[0.06em]"
                    style={{ color: 'var(--aether-on-surface-disabled)' }}
                  >
                    Recent &amp; Suggested
                  </span>
                  <span
                    className="text-[10px] font-aether-mono transition-opacity duration-200"
                    style={{
                      color: 'var(--aether-accent)',
                      opacity: tickVisible ? 1 : 0,
                    }}
                  >
                    Haptic tick
                  </span>
                </div>
                <div className="grid grid-cols-4 gap-3">
                  {recentApps.map((app) => (
                    <button
                      key={app.key}
                      type="button"
                      onClick={() => launchApp(app)}
                      className="flex flex-col items-center gap-1.5 py-2 rounded-lg aether-app-row cursor-pointer hover:bg-black/[0.03] dark:hover:bg-white/[0.03]"
                    >
                      <AppIconGlyph
                        app={app}
                        sizePx={20}
                        iconPackPackage={prefs.iconPackPackage}
                        overrideDrawable={prefs.iconOverrides[app.key]}
                        color="var(--aether-on-surface)"
                      />
                      <span
                        className="text-[11px] truncate max-w-full px-1"
                        style={{ color: 'var(--aether-on-surface-variant)' }}
                      >
                        {getDisplayLabel(app)}
                      </span>
                    </button>
                  ))}
                </div>
              </section>
            )}

            {/* Alphabetical List */}
            {grouped.length === 0 ? (
              <div
                className="py-16 text-center text-[13px]"
                style={{ color: 'var(--aether-on-surface-variant)' }}
              >
                No apps match “{query}”
              </div>
            ) : (
              grouped.map(([letter, list]) => (
                <div
                  key={letter}
                  ref={(el) => {
                    sectionRefs.current[letter] = el;
                  }}
                  className="mb-4"
                >
                  <div
                    className="text-[11px] font-aether-mono py-1.5 sticky top-0 z-10"
                    style={{
                      color: 'var(--aether-on-surface-disabled)',
                      backgroundColor: 'var(--aether-bg)',
                    }}
                  >
                    {letter}
                  </div>
                  <ul>
                    {list.map((app) => {
                      const label = getDisplayLabel(app);
                      const unread = notificationCounts[app.packageName] ?? 0;
                      return (
                        <li
                          key={app.key}
                          className="flex items-center justify-between min-h-[52px]"
                        >
                          <button
                            type="button"
                            onClick={() => launchApp(app)}
                            onContextMenu={(e) => {
                              e.preventDefault();
                              openAppContext(app);
                            }}
                            className="flex-1 flex items-center gap-3.5 text-left py-2 aether-app-row cursor-pointer min-w-0"
                          >
                            <span className="w-6 flex items-center justify-center shrink-0">
                              <AppIconGlyph
                                app={app}
                                sizePx={19}
                                iconPackPackage={prefs.iconPackPackage}
                                overrideDrawable={prefs.iconOverrides[app.key]}
                                color={
                                  prefs.iconAutoRecolorAccent
                                    ? 'var(--aether-accent)'
                                    : 'var(--aether-on-surface-variant)'
                                }
                              />
                            </span>
                            <span
                              className="text-[16px] font-normal truncate"
                              style={{ color: 'var(--aether-on-surface)' }}
                            >
                              {label}
                            </span>
                            {prefs.notificationDotsEnabled && unread > 0 && (
                              <span
                                className="w-1.5 h-1.5 rounded-full shrink-0"
                                style={{ backgroundColor: 'var(--aether-accent)' }}
                              />
                            )}
                          </button>

                          <button
                            type="button"
                            aria-label={`Options for ${label}`}
                            onClick={() => openAppContext(app)}
                            className="w-8 h-8 flex items-center justify-center opacity-35 hover:opacity-100 cursor-pointer shrink-0"
                            style={{ color: 'var(--aether-on-surface-variant)' }}
                          >
                            <MoreHorizontal size={14} />
                          </button>
                        </li>
                      );
                    })}
                  </ul>
                </div>
              ))
            )}
          </div>

          {/* Minimal A–Z Scrubber Rail */}
          <nav
            aria-label="Alphabetical index"
            className="w-8 shrink-0 flex flex-col items-center justify-center gap-1 py-4 select-none"
          >
            {letters.map((l) => (
              <button
                key={l}
                type="button"
                data-active={activeLetter === l ? 'true' : 'false'}
                onClick={() => jumpToLetter(l)}
                className="aether-alpha-item text-[10px] font-aether-mono leading-none py-0.5 px-1.5 cursor-pointer"
                style={{
                  color:
                    activeLetter === l
                      ? 'var(--aether-accent)'
                      : 'var(--aether-on-surface-disabled)',
                }}
              >
                {l}
              </button>
            ))}
          </nav>
        </div>

        <FloatingLetterIndicator letter={activeLetter} glowEnabled={false} />
      </div>
    </div>
  );
};
