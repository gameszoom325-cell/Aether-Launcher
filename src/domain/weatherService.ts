import { type WeatherLocation, type WeatherSnapshot } from '../models/types';

export const WEATHER_CACHE_TTL_MS = 30 * 60 * 1000; // 30 minutes

export type WeatherIconKind =
  | 'sun'
  | 'moon'
  | 'cloud-sun'
  | 'cloud'
  | 'fog'
  | 'drizzle'
  | 'rain'
  | 'snow'
  | 'storm';

export interface WeatherConditionInfo {
  label: string;
  icon: WeatherIconKind;
}

/**
 * Maps WMO weather interpretation codes (Open-Meteo standard) to human labels & icon keys.
 */
export function wmoCodeToCondition(code: number, isDay = true): WeatherConditionInfo {
  if (code === 0) return { label: isDay ? 'Clear sky' : 'Clear night', icon: isDay ? 'sun' : 'moon' };
  if (code === 1 || code === 2) {
    return { label: code === 1 ? 'Mainly clear' : 'Partly cloudy', icon: isDay ? 'cloud-sun' : 'cloud' };
  }
  if (code === 3) return { label: 'Overcast', icon: 'cloud' };
  if (code === 45 || code === 48) return { label: 'Fog', icon: 'fog' };
  if (code >= 51 && code <= 57) return { label: 'Drizzle', icon: 'drizzle' };
  if ((code >= 61 && code <= 67) || (code >= 80 && code <= 82)) {
    return { label: code >= 65 || code === 82 ? 'Heavy rain' : 'Rain', icon: 'rain' };
  }
  if ((code >= 71 && code <= 77) || code === 85 || code === 86) {
    return { label: 'Snow', icon: 'snow' };
  }
  if (code >= 95 && code <= 99) return { label: 'Thunderstorm', icon: 'storm' };
  return { label: 'Conditions unavailable', icon: 'cloud' };
}

export function celsiusToFahrenheit(c: number): number {
  return (c * 9) / 5 + 32;
}

export function formatTemperature(tempC: number, unit: 'C' | 'F'): string {
  const val = unit === 'F' ? celsiusToFahrenheit(tempC) : tempC;
  return `${Math.round(val)}°${unit}`;
}

export function isWeatherCacheFresh(
  snapshot: WeatherSnapshot | null,
  location: WeatherLocation | null,
  nowMs: number,
  ttlMs = WEATHER_CACHE_TTL_MS,
): boolean {
  if (!snapshot || !location) return false;
  const sameCoords =
    Math.abs(snapshot.location.latitude - location.latitude) < 0.01 &&
    Math.abs(snapshot.location.longitude - location.longitude) < 0.01;
  if (!sameCoords) return false;
  return nowMs - snapshot.fetchedAtMs >= 0 && nowMs - snapshot.fetchedAtMs < ttlMs;
}

export function formatUpdatedAgo(fetchedAtMs: number, nowMs: number): string {
  const diffMin = Math.max(0, Math.floor((nowMs - fetchedAtMs) / 60_000));
  if (diffMin < 1) return 'Just now';
  if (diffMin < 60) return `${diffMin}m ago`;
  const diffHrs = Math.floor(diffMin / 60);
  return `${diffHrs}h ago`;
}

/**
 * Fetches live current weather from Open-Meteo (no API key required, zero fabricated data).
 */
export async function fetchLiveWeather(
  location: WeatherLocation,
  signal?: AbortSignal,
): Promise<WeatherSnapshot> {
  const url =
    `https://api.open-meteo.com/v1/forecast` +
    `?latitude=${encodeURIComponent(location.latitude.toFixed(4))}` +
    `&longitude=${encodeURIComponent(location.longitude.toFixed(4))}` +
    `&current=temperature_2m,relative_humidity_2m,apparent_temperature,is_day,weather_code,wind_speed_10m` +
    `&timezone=auto`;

  const res = await fetch(url, { signal });
  if (!res.ok) {
    throw new Error(`Weather service returned ${res.status}`);
  }
  const data = (await res.json()) as {
    current?: {
      temperature_2m?: number;
      apparent_temperature?: number;
      relative_humidity_2m?: number;
      wind_speed_10m?: number;
      weather_code?: number;
      is_day?: number;
    };
  };
  if (!data.current || typeof data.current.temperature_2m !== 'number') {
    throw new Error('Weather response missing current temperature');
  }
  return {
    location,
    temperatureC: data.current.temperature_2m,
    apparentTemperatureC:
      typeof data.current.apparent_temperature === 'number'
        ? data.current.apparent_temperature
        : null,
    humidityPercent:
      typeof data.current.relative_humidity_2m === 'number'
        ? Math.round(data.current.relative_humidity_2m)
        : null,
    windKmh:
      typeof data.current.wind_speed_10m === 'number'
        ? Math.round(data.current.wind_speed_10m)
        : null,
    weatherCode:
      typeof data.current.weather_code === 'number' ? data.current.weather_code : -1,
    isDay: data.current.is_day !== 0,
    fetchedAtMs: Date.now(),
  };
}

/**
 * Searches real cities via Open-Meteo Geocoding API for manual weather location selection.
 */
export async function searchWeatherLocations(
  query: string,
  signal?: AbortSignal,
): Promise<WeatherLocation[]> {
  const trimmed = query.trim();
  if (trimmed.length < 2) return [];
  const url =
    `https://geocoding-api.open-meteo.com/v1/search` +
    `?name=${encodeURIComponent(trimmed)}&count=6&language=en&format=json`;
  const res = await fetch(url, { signal });
  if (!res.ok) {
    throw new Error(`Location lookup returned ${res.status}`);
  }
  const data = (await res.json()) as {
    results?: Array<{
      name?: string;
      admin1?: string;
      country?: string;
      latitude?: number;
      longitude?: number;
    }>;
  };
  if (!Array.isArray(data.results)) return [];
  return data.results
    .filter(
      (r): r is { name: string; admin1?: string; country?: string; latitude: number; longitude: number } =>
        typeof r.name === 'string' && typeof r.latitude === 'number' && typeof r.longitude === 'number',
    )
    .map((r) => ({
      name: r.name,
      region: r.admin1,
      country: r.country,
      latitude: r.latitude,
      longitude: r.longitude,
      source: 'MANUAL' as const,
    }));
}
