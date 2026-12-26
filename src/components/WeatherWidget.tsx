import React, { useState } from 'react';
import {
  Cloud,
  CloudDrizzle,
  CloudFog,
  CloudLightning,
  CloudRain,
  CloudSnow,
  CloudSun,
  MapPin,
  Moon,
  RefreshCw,
  Search,
  Sun,
  X,
} from 'lucide-react';
import { useLauncher } from '../state/launcherStore';
import {
  formatTemperature,
  formatUpdatedAgo,
  searchWeatherLocations,
  type WeatherIconKind,
  wmoCodeToCondition,
} from '../domain/weatherService';
import { type HomeWidgetSize, type WeatherLocation } from '../models/types';
import { BottomSheetCard } from './UiPrimitives';

export const WeatherConditionIcon: React.FC<{
  kind: WeatherIconKind;
  size?: number;
  color?: string;
}> = ({ kind, size = 22, color = 'var(--aether-on-surface)' }) => {
  const props = { size, strokeWidth: 1.6, color };
  switch (kind) {
    case 'sun':
      return <Sun {...props} />;
    case 'moon':
      return <Moon {...props} />;
    case 'cloud-sun':
      return <CloudSun {...props} />;
    case 'fog':
      return <CloudFog {...props} />;
    case 'drizzle':
      return <CloudDrizzle {...props} />;
    case 'rain':
      return <CloudRain {...props} />;
    case 'snow':
      return <CloudSnow {...props} />;
    case 'storm':
      return <CloudLightning {...props} />;
    case 'cloud':
    default:
      return <Cloud {...props} />;
  }
};

export const WeatherLocationPicker: React.FC<{
  onSelect: (loc: WeatherLocation) => void;
  onClose?: () => void;
}> = ({ onSelect, onClose }) => {
  const { requestGpsWeatherLocation, weatherPermissionState, weatherLoading, weatherError } =
    useLauncher();
  const [query, setQuery] = useState('');
  const [results, setResults] = useState<WeatherLocation[]>([]);
  const [searching, setSearching] = useState(false);
  const [searchError, setSearchError] = useState<string | null>(null);

  const handleSearch = async (e: React.FormEvent) => {
    e.preventDefault();
    const trimmed = query.trim();
    if (trimmed.length < 2) {
      setSearchError('Enter at least 2 characters to search a city.');
      return;
    }
    setSearching(true);
    setSearchError(null);
    try {
      const matches = await searchWeatherLocations(trimmed);
      setResults(matches);
      if (matches.length === 0) {
        setSearchError(`No cities found matching "${trimmed}".`);
      }
    } catch {
      setSearchError('Could not reach location service. Check your connection.');
    } finally {
      setSearching(false);
    }
  };

  return (
    <div className="space-y-3">
      <div className="flex items-center justify-between gap-2">
        <span className="text-xs" style={{ color: 'var(--aether-on-surface-variant)' }}>
          Use device location or choose a city
        </span>
        {onClose && (
          <button
            type="button"
            onClick={onClose}
            aria-label="Close location picker"
            className="w-7 h-7 rounded-lg flex items-center justify-center hover:bg-black/5 dark:hover:bg-white/10 cursor-pointer"
            style={{ color: 'var(--aether-on-surface-variant)' }}
          >
            <X size={15} />
          </button>
        )}
      </div>

      <button
        type="button"
        onClick={requestGpsWeatherLocation}
        disabled={weatherLoading || weatherPermissionState === 'unsupported'}
        className="w-full h-10 rounded-[10px] text-xs font-medium flex items-center justify-center gap-2 cursor-pointer transition-opacity hover:opacity-90 disabled:opacity-40"
        style={{
          backgroundColor: 'var(--aether-accent)',
          color: 'var(--aether-on-primary)',
        }}
      >
        <MapPin size={14} strokeWidth={1.75} />
        {weatherPermissionState === 'denied'
          ? 'Location denied — retry GPS'
          : weatherPermissionState === 'unsupported'
            ? 'GPS unavailable in this browser'
            : 'Use current location'}
      </button>

      <form onSubmit={handleSearch} className="flex items-center gap-2">
        <div
          className="flex-1 flex items-center gap-2 h-10 px-3 rounded-[10px] border"
          style={{
            backgroundColor: 'var(--aether-surface-container)',
            borderColor: 'var(--aether-border)',
          }}
        >
          <Search size={14} style={{ color: 'var(--aether-on-surface-variant)' }} className="shrink-0" />
          <input
            type="text"
            value={query}
            onChange={(e) => setQuery(e.target.value)}
            placeholder="Search city (e.g. Tokyo, London)…"
            aria-label="Search city for weather"
            className="flex-1 bg-transparent outline-none text-xs min-w-0"
            style={{ color: 'var(--aether-on-surface)' }}
          />
        </div>
        <button
          type="submit"
          disabled={searching}
          className="h-10 px-4 rounded-[10px] text-xs font-medium border cursor-pointer shrink-0 disabled:opacity-50"
          style={{
            backgroundColor: 'var(--aether-surface-container-high)',
            borderColor: 'var(--aether-border)',
            color: 'var(--aether-on-surface)',
          }}
        >
          {searching ? '…' : 'Find'}
        </button>
      </form>

      {(searchError || weatherError) && (
        <p className="text-xs leading-snug" style={{ color: 'var(--aether-warning)' }}>
          {searchError || weatherError}
        </p>
      )}

      {results.length > 0 && (
        <div className="space-y-1 max-h-44 overflow-y-auto aether-scroll">
          {results.map((loc) => (
            <button
              key={`${loc.name}-${loc.latitude}-${loc.longitude}`}
              type="button"
              onClick={() => onSelect(loc)}
              className="w-full px-3 py-2 rounded-lg flex items-center justify-between text-left hover:bg-black/5 dark:hover:bg-white/5 cursor-pointer"
            >
              <div className="min-w-0">
                <div className="text-xs font-medium truncate" style={{ color: 'var(--aether-on-surface)' }}>
                  {loc.name}
                </div>
                <div className="text-[11px] truncate" style={{ color: 'var(--aether-on-surface-variant)' }}>
                  {[loc.region, loc.country].filter(Boolean).join(', ')}
                </div>
              </div>
              <MapPin size={13} style={{ color: 'var(--aether-on-surface-variant)' }} className="shrink-0" />
            </button>
          ))}
        </div>
      )}
    </div>
  );
};

export const LiveWeatherCard: React.FC<{
  size?: HomeWidgetSize;
  unit?: 'C' | 'F';
  onToggleUnit?: () => void;
  surfaceBg?: string;
  primaryInk?: string;
  secondaryInk?: string;
  compactMode?: boolean;
}> = ({
  size = 'REGULAR',
  unit,
  onToggleUnit,
  surfaceBg = 'var(--aether-surface-container)',
  primaryInk = 'var(--aether-on-surface)',
  secondaryInk = 'var(--aether-on-surface-variant)',
  compactMode = false,
}) => {
  const {
    prefs,
    updatePrefs,
    weatherSnapshot,
    weatherLoading,
    weatherError,
    refreshWeather,
    setManualWeatherLocation,
  } = useLauncher();

  const [pickingLocation, setPickingLocation] = useState(false);
  const activeUnit = unit ?? prefs.weatherTempUnit;
  const condition = weatherSnapshot
    ? wmoCodeToCondition(weatherSnapshot.weatherCode, weatherSnapshot.isDay)
    : null;

  const handleToggleUnit = () => {
    if (onToggleUnit) onToggleUnit();
    else updatePrefs({ weatherTempUnit: activeUnit === 'C' ? 'F' : 'C' });
  };

  if (!prefs.weatherLocation) {
    return (
      <div
        className="w-full aether-card p-4"
        style={{ backgroundColor: surfaceBg }}
      >
        <div className="flex items-center justify-between gap-3">
          <div className="flex items-center gap-3 min-w-0">
            <Cloud size={20} strokeWidth={1.6} color={secondaryInk} className="shrink-0" />
            <div className="min-w-0">
              <div className="text-[13.5px] font-medium truncate" style={{ color: primaryInk }}>
                Weather
              </div>
              <div className="text-[11.5px] truncate" style={{ color: secondaryInk }}>
                Choose a city or enable GPS
              </div>
            </div>
          </div>
          <button
            type="button"
            onClick={() => setPickingLocation(true)}
            className="h-8 px-3 rounded-lg text-xs font-medium shrink-0 cursor-pointer hover:opacity-90"
            style={{
              backgroundColor: 'var(--aether-accent)',
              color: 'var(--aether-on-primary)',
            }}
          >
            Set location
          </button>
        </div>

        {pickingLocation && (
          <BottomSheetCard
            title="Weather Location"
            subtitleMono="Open-Meteo live conditions"
            onClose={() => setPickingLocation(false)}
          >
            <WeatherLocationPicker
              onSelect={(loc) => {
                setPickingLocation(false);
                setManualWeatherLocation(loc).catch(() => {});
              }}
            />
          </BottomSheetCard>
        )}
      </div>
    );
  }

  return (
    <div
      className="w-full aether-card transition-colors"
      style={{
        backgroundColor: surfaceBg,
        padding: compactMode || size === 'COMPACT' ? '12px 14px' : '16px',
      }}
    >
      <div className="flex items-start justify-between gap-3">
        <div className="flex items-center gap-3 min-w-0">
          <div className="shrink-0">
            {condition ? (
              <WeatherConditionIcon
                kind={condition.icon}
                size={size === 'COMPACT' ? 22 : 26}
                color={primaryInk}
              />
            ) : (
              <Cloud size={24} strokeWidth={1.6} color={secondaryInk} />
            )}
          </div>
          <div className="min-w-0">
            <div className="flex items-baseline gap-2">
              <span
                className="font-aether-display font-medium tabular-nums leading-none tracking-[-0.03em]"
                style={{
                  fontSize: size === 'COMPACT' ? 22 : 28,
                  color: primaryInk,
                }}
              >
                {weatherSnapshot
                  ? formatTemperature(weatherSnapshot.temperatureC, activeUnit)
                  : weatherLoading
                    ? '—°'
                    : 'N/A'}
              </span>
              {condition && (
                <span className="text-[12.5px] font-normal truncate" style={{ color: secondaryInk }}>
                  {condition.label}
                </span>
              )}
            </div>

            <div className="flex items-center gap-1.5 mt-1.5">
              <MapPin size={11} strokeWidth={1.75} style={{ color: secondaryInk }} className="shrink-0" />
              <button
                type="button"
                onClick={() => setPickingLocation(true)}
                className="text-xs truncate hover:underline cursor-pointer"
                style={{ color: primaryInk }}
                aria-label="Change weather location"
              >
                {prefs.weatherLocation.name}
              </button>
              {weatherSnapshot && (
                <span className="font-aether-mono text-[10px] shrink-0" style={{ color: secondaryInk }}>
                  · {formatUpdatedAgo(weatherSnapshot.fetchedAtMs, Date.now())}
                </span>
              )}
            </div>
          </div>
        </div>

        <div className="flex items-center gap-1 shrink-0">
          <button
            type="button"
            onClick={handleToggleUnit}
            aria-label={`Switch temperature unit from ${activeUnit}`}
            className="h-7 px-2 rounded-lg font-aether-mono text-[11px] font-medium hover:bg-black/5 dark:hover:bg-white/10 cursor-pointer"
            style={{ color: secondaryInk }}
          >
            °{activeUnit}
          </button>
          <button
            type="button"
            onClick={() => {
              refreshWeather(true).catch(() => {});
            }}
            disabled={weatherLoading}
            aria-label="Refresh weather"
            className="w-7 h-7 rounded-lg flex items-center justify-center hover:bg-black/5 dark:hover:bg-white/10 cursor-pointer disabled:opacity-40"
            style={{ color: secondaryInk }}
          >
            <RefreshCw size={13} strokeWidth={1.75} className={weatherLoading ? 'animate-spin' : ''} />
          </button>
        </div>
      </div>

      {weatherError && (
        <p className="text-[11px] mt-2" style={{ color: 'var(--aether-warning)' }}>
          {weatherError}
        </p>
      )}

      {size === 'EXPANDED' && weatherSnapshot && (
        <div
          className="flex flex-wrap items-center gap-x-5 gap-y-1.5 mt-3.5 pt-3 border-t"
          style={{ borderColor: 'var(--aether-divider)' }}
        >
          {weatherSnapshot.apparentTemperatureC !== null && (
            <div className="text-xs whitespace-nowrap" style={{ color: secondaryInk }}>
              Feels like{' '}
              <span className="font-aether-mono font-medium" style={{ color: primaryInk }}>
                {formatTemperature(weatherSnapshot.apparentTemperatureC, activeUnit)}
              </span>
            </div>
          )}
          {weatherSnapshot.humidityPercent !== null && (
            <div className="text-xs whitespace-nowrap" style={{ color: secondaryInk }}>
              Humidity{' '}
              <span className="font-aether-mono font-medium" style={{ color: primaryInk }}>
                {weatherSnapshot.humidityPercent}%
              </span>
            </div>
          )}
          {weatherSnapshot.windKmh !== null && (
            <div className="text-xs whitespace-nowrap" style={{ color: secondaryInk }}>
              Wind{' '}
              <span className="font-aether-mono font-medium" style={{ color: primaryInk }}>
                {weatherSnapshot.windKmh} km/h
              </span>
            </div>
          )}
        </div>
      )}

      {pickingLocation && (
        <BottomSheetCard
          title="Change Location"
          subtitleMono="Open-Meteo live conditions"
          onClose={() => setPickingLocation(false)}
        >
          <WeatherLocationPicker
            onSelect={(loc) => {
              setPickingLocation(false);
              setManualWeatherLocation(loc).catch(() => {});
            }}
          />
        </BottomSheetCard>
      )}
    </div>
  );
};
