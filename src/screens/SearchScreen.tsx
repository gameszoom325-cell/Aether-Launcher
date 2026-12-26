import React, { useMemo, useState } from 'react';
import {
  ArrowLeft,
  ArrowUpRight,
  Calculator,
  Clock,
  Globe,
  MoreHorizontal,
  Search,
  SlidersHorizontal,
  Terminal,
  Trash2,
  X,
} from 'lucide-react';
import { useLauncher } from '../state/launcherStore';
import { AppIconGlyph } from '../components/AppIcon';
import { BUILTIN_SETTING_SHORTCUTS, getDisplayLabel } from '../models/types';
import { evaluateQuickCalc } from '../domain/quickCalc';
import { getHighlightSegments } from '../domain/searchHighlight';
import { parseQuickCommand } from '../domain/aetherFeatures';

type SearchTab = 'ALL' | 'APPS' | 'SETTINGS' | 'ACTIONS';

export const SearchScreen: React.FC = () => {
  const {
    prefs,
    runSearch,
    launchApp,
    openAppContext,
    openSettingsAt,
    setScreen,
    removeSearchQuery,
    clearSearchHistory,
    switchProfile,
    startFocusTimer,
    updatePrefs,
    showToast,
  } = useLauncher();

  const [query, setQuery] = useState('');
  const [tab, setTab] = useState<SearchTab>('ALL');

  const quickCommand = useMemo(() => parseQuickCommand(query), [query]);
  const calcResult = useMemo(() => evaluateQuickCalc(query), [query]);

  const appMatches = useMemo(() => {
    if (!query.trim()) return [];
    return runSearch(query, false, 16).filter(
      (m): m is Extract<typeof m, { kind: 'app' }> => m.kind === 'app',
    );
  }, [query, runSearch]);

  const settingMatches = useMemo(() => {
    const q = query.trim().toLowerCase();
    if (!q) return BUILTIN_SETTING_SHORTCUTS.slice(0, 5);
    return BUILTIN_SETTING_SHORTCUTS.filter(
      (s) =>
        s.title.toLowerCase().includes(q) ||
        s.subtitle.toLowerCase().includes(q) ||
        s.searchKey.includes(q),
    );
  }, [query]);

  const runCommand = () => {
    if (!quickCommand) return;
    switch (quickCommand.kind) {
      case 'focus': {
        const mins = parseInt(quickCommand.payload || '45', 10);
        startFocusTimer(Number.isFinite(mins) ? mins : 45);
        setScreen('home');
        break;
      }
      case 'profile':
        switchProfile((quickCommand.payload as 'home' | 'work' | 'sleep' | 'travel') || 'work');
        setScreen('home');
        break;
      case 'vault':
        setScreen('vault');
        break;
      case 'oled':
        updatePrefs({ themePolarity: quickCommand.payload === 'off' ? 'LIGHT' : 'DARK' });
        showToast(quickCommand.payload === 'off' ? 'Light theme active' : 'OLED True Black active');
        break;
      case 'widgets':
        setScreen('widgets');
        break;
      case 'drawer':
        setScreen('drawer');
        break;
      case 'settings':
        openSettingsAt('HUB');
        break;
    }
  };

  const quickPrompts = ['focus 45', 'work', 'sleep', 'vault', 'widgets', '128 * 4'];

  return (
    <div
      className={`w-full h-full flex flex-col overflow-hidden aether-step-fade ${
        prefs.focusMonochrome ? 'aether-monochrome' : ''
      }`}
      style={{ backgroundColor: 'var(--aether-bg)', color: 'var(--aether-on-surface)' }}
    >
      <div className="w-full max-w-[430px] mx-auto h-full flex flex-col px-6 pt-4 pb-6">
        {/* Header */}
        <header className="flex items-center justify-between mb-4 shrink-0">
          <button
            type="button"
            onClick={() => setScreen('home')}
            className="flex items-center gap-2 text-[13px] cursor-pointer hover:opacity-80"
            style={{ color: 'var(--aether-on-surface-variant)' }}
          >
            <ArrowLeft size={16} strokeWidth={1.75} />
            <span>Home</span>
          </button>
          <span
            className="text-[11px] font-aether-mono"
            style={{ color: 'var(--aether-on-surface-disabled)' }}
          >
            Universal Search
          </span>
        </header>

        {/* Borderless Bottom-Lined Input */}
        <div
          className="flex items-center gap-2.5 border-b py-3 shrink-0"
          style={{ borderColor: query ? 'var(--aether-accent)' : 'var(--aether-border)' }}
        >
          <Search
            size={17}
            strokeWidth={1.75}
            style={{ color: query ? 'var(--aether-accent)' : 'var(--aether-on-surface-variant)' }}
          />
          <input
            type="text"
            autoFocus
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            onKeyDown={(e) => {
              if (e.key === 'Enter') {
                if (quickCommand) runCommand();
                else if (appMatches[0]) launchApp(appMatches[0].app, query);
              }
            }}
            placeholder="Apps, commands, math, settings…"
            className="flex-1 bg-transparent outline-none text-[17px] tracking-[-0.01em] placeholder:opacity-45"
            style={{ color: 'var(--aether-on-surface)' }}
          />
          {query && (
            <button
              type="button"
              onClick={() => setQuery('')}
              aria-label="Clear search"
              className="w-7 h-7 flex items-center justify-center cursor-pointer hover:opacity-80"
              style={{ color: 'var(--aether-on-surface-variant)' }}
            >
              <X size={15} />
            </button>
          )}
        </div>

        {/* Underline Domain Tabs */}
        <div
          className="flex items-center gap-5 border-b mt-2 mb-4 shrink-0"
          style={{ borderColor: 'var(--aether-border)' }}
        >
          {(
            [
              ['ALL', 'All'],
              ['APPS', 'Apps'],
              ['SETTINGS', 'Settings'],
              ['ACTIONS', 'Actions'],
            ] as Array<[SearchTab, string]>
          ).map(([id, label]) => {
            const active = tab === id;
            return (
              <button
                key={id}
                type="button"
                onClick={() => setTab(id)}
                className="py-2.5 text-[12px] font-medium -mb-px cursor-pointer transition-colors"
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

        {/* Scrollable Results */}
        <div className="flex-1 overflow-y-auto aether-no-scrollbar space-y-5 pb-4">
          {/* Quick Command Card */}
          {quickCommand && (tab === 'ALL' || tab === 'ACTIONS') && (
            <button
              type="button"
              onClick={runCommand}
              className="w-full text-left border-l-2 pl-3.5 py-2 flex items-center justify-between gap-3 cursor-pointer hover:opacity-90 aether-fade-up"
              style={{ borderColor: 'var(--aether-accent)' }}
            >
              <div className="min-w-0">
                <div className="flex items-center gap-2 text-[14px] font-medium">
                  <Terminal size={14} style={{ color: 'var(--aether-accent)' }} />
                  <span className="truncate">{quickCommand.label}</span>
                </div>
                <div
                  className="text-[12px] mt-0.5 truncate"
                  style={{ color: 'var(--aether-on-surface-variant)' }}
                >
                  {quickCommand.subtitle}
                </div>
              </div>
              <ArrowUpRight size={15} style={{ color: 'var(--aether-accent)' }} />
            </button>
          )}

          {/* Inline Calculator */}
          {calcResult !== null && (tab === 'ALL' || tab === 'ACTIONS') && (
            <div
              className="border-y py-3.5 flex items-center justify-between gap-3 aether-fade-up"
              style={{ borderColor: 'var(--aether-border)' }}
            >
              <div className="flex items-center gap-3">
                <Calculator size={17} style={{ color: 'var(--aether-accent)' }} />
                <div>
                  <div
                    className="text-[11px] font-aether-mono"
                    style={{ color: 'var(--aether-on-surface-variant)' }}
                  >
                    {query.trim()}
                  </div>
                  <div
                    className="text-[22px] font-aether-mono font-medium"
                    style={{ color: 'var(--aether-on-surface)' }}
                  >
                    = {calcResult}
                  </div>
                </div>
              </div>
              <button
                type="button"
                onClick={() => {
                  navigator.clipboard?.writeText(calcResult).catch(() => {});
                  showToast(`Copied ${calcResult}`);
                }}
                className="text-[11px] font-aether-mono cursor-pointer hover:opacity-80"
                style={{ color: 'var(--aether-accent)' }}
              >
                Copy
              </button>
            </div>
          )}

          {/* Empty State: Recent Queries + Quick Command Hints */}
          {!query.trim() && (
            <>
              <div>
                <div
                  className="text-[11px] font-aether-mono uppercase tracking-[0.06em] mb-2.5"
                  style={{ color: 'var(--aether-on-surface-disabled)' }}
                >
                  Quick Commands
                </div>
                <div className="flex flex-wrap gap-2">
                  {quickPrompts.map((p) => (
                    <button
                      key={p}
                      type="button"
                      onClick={() => setQuery(p)}
                      className="px-2.5 py-1 rounded-md border text-[11px] font-aether-mono cursor-pointer hover:border-[var(--aether-accent)]"
                      style={{
                        backgroundColor: 'var(--aether-surface)',
                        borderColor: 'var(--aether-border)',
                        color: 'var(--aether-on-surface-variant)',
                      }}
                    >
                      {p}
                    </button>
                  ))}
                </div>
              </div>

              {prefs.recentSearchQueries.length > 0 && (
                <div>
                  <div className="flex items-center justify-between mb-2">
                    <span
                      className="text-[11px] font-aether-mono uppercase tracking-[0.06em]"
                      style={{ color: 'var(--aether-on-surface-disabled)' }}
                    >
                      Recent
                    </span>
                    <button
                      type="button"
                      onClick={clearSearchHistory}
                      className="flex items-center gap-1 text-[11px] font-aether-mono cursor-pointer hover:opacity-80"
                      style={{ color: 'var(--aether-on-surface-variant)' }}
                    >
                      <Trash2 size={11} />
                      <span>Clear</span>
                    </button>
                  </div>
                  <ul className="divide-y divide-[var(--aether-border)] border-y" style={{ borderColor: 'var(--aether-border)' }}>
                    {prefs.recentSearchQueries.map((rq) => (
                      <li
                        key={rq}
                        className="flex items-center justify-between min-h-[44px]"
                        style={{ borderColor: 'var(--aether-border)' }}
                      >
                        <button
                          type="button"
                          onClick={() => setQuery(rq)}
                          className="flex-1 flex items-center gap-2.5 text-left text-[13.5px] cursor-pointer"
                          style={{ color: 'var(--aether-on-surface)' }}
                        >
                          <Clock size={13} style={{ color: 'var(--aether-on-surface-disabled)' }} />
                          <span>{rq}</span>
                        </button>
                        <button
                          type="button"
                          aria-label={`Remove ${rq}`}
                          onClick={() => removeSearchQuery(rq)}
                          className="w-7 h-7 flex items-center justify-center opacity-45 hover:opacity-100 cursor-pointer"
                        >
                          <X size={13} />
                        </button>
                      </li>
                    ))}
                  </ul>
                </div>
              )}
            </>
          )}

          {/* App Matches */}
          {query.trim() && (tab === 'ALL' || tab === 'APPS') && appMatches.length > 0 && (
            <section>
              <div
                className="text-[11px] font-aether-mono uppercase tracking-[0.06em] mb-2"
                style={{ color: 'var(--aether-on-surface-disabled)' }}
              >
                Apps ({appMatches.length})
              </div>
              <ul className="divide-y divide-[var(--aether-border)] border-y" style={{ borderColor: 'var(--aether-border)' }}>
                {appMatches.map(({ app, matchIndices }) => {
                  const label = getDisplayLabel(app);
                  const segments = getHighlightSegments(label, query, matchIndices);
                  return (
                    <li
                      key={app.key}
                      className="flex items-center justify-between min-h-[52px]"
                      style={{ borderColor: 'var(--aether-border)' }}
                    >
                      <button
                        type="button"
                        onClick={() => launchApp(app, query)}
                        className="flex-1 flex items-center gap-3.5 text-left py-2 aether-app-row cursor-pointer min-w-0"
                      >
                        <AppIconGlyph
                          app={app}
                          sizePx={19}
                          iconPackPackage={prefs.iconPackPackage}
                          overrideDrawable={prefs.iconOverrides[app.key]}
                          color="var(--aether-on-surface-variant)"
                        />
                        <span className="text-[15px] truncate">
                          {segments.map((seg, i) => (
                            <span
                              key={i}
                              style={{
                                color: seg.matched
                                  ? 'var(--aether-accent)'
                                  : 'var(--aether-on-surface)',
                                fontWeight: seg.matched ? 600 : 400,
                              }}
                            >
                              {seg.text}
                            </span>
                          ))}
                        </span>
                      </button>
                      <button
                        type="button"
                        onClick={() => openAppContext(app)}
                        className="w-8 h-8 flex items-center justify-center opacity-40 hover:opacity-100 cursor-pointer"
                        aria-label={`Options for ${label}`}
                      >
                        <MoreHorizontal size={14} />
                      </button>
                    </li>
                  );
                })}
              </ul>
            </section>
          )}

          {/* Setting Shortcuts */}
          {(tab === 'ALL' || tab === 'SETTINGS') && settingMatches.length > 0 && (
            <section>
              <div
                className="text-[11px] font-aether-mono uppercase tracking-[0.06em] mb-2"
                style={{ color: 'var(--aether-on-surface-disabled)' }}
              >
                System Shortcuts
              </div>
              <ul className="divide-y divide-[var(--aether-border)] border-y" style={{ borderColor: 'var(--aether-border)' }}>
                {settingMatches.map((item) => (
                  <li key={item.id} style={{ borderColor: 'var(--aether-border)' }}>
                    <button
                      type="button"
                      onClick={() =>
                        item.routeKey === 'widgets'
                          ? setScreen('widgets')
                          : openSettingsAt(item.settingsPage ?? 'HUB')
                      }
                      className="w-full flex items-center justify-between min-h-[50px] text-left cursor-pointer hover:opacity-80"
                    >
                      <div className="flex items-center gap-3 min-w-0">
                        <SlidersHorizontal
                          size={15}
                          style={{ color: 'var(--aether-on-surface-variant)' }}
                          className="shrink-0"
                        />
                        <div className="min-w-0">
                          <div className="text-[14px] truncate">{item.title}</div>
                          <div
                            className="text-[11px] truncate"
                            style={{ color: 'var(--aether-on-surface-variant)' }}
                          >
                            {item.subtitle}
                          </div>
                        </div>
                      </div>
                      <ArrowUpRight
                        size={14}
                        style={{ color: 'var(--aether-on-surface-disabled)' }}
                      />
                    </button>
                  </li>
                ))}
              </ul>
            </section>
          )}

          {/* Web Search Fallback */}
          {query.trim() && (
            <button
              type="button"
              onClick={() => {
                const q = query.trim();
                navigator.clipboard?.writeText(q).catch(() => {});
                showToast(`Copied "${q}" for web search`);
              }}
              className="w-full flex items-center justify-between py-3 border-t text-[13px] cursor-pointer hover:opacity-85"
              style={{
                borderColor: 'var(--aether-border)',
                color: 'var(--aether-on-surface-variant)',
              }}
            >
              <span className="flex items-center gap-2.5 truncate">
                <Globe size={14} style={{ color: 'var(--aether-accent)' }} />
                <span>Copy query “{query.trim()}” for web search</span>
              </span>
              <ArrowUpRight size={14} />
            </button>
          )}
        </div>
      </div>
    </div>
  );
};
