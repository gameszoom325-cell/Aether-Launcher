/**
 * Vibrancy-weighted HSV dominant color extractor for uploaded wallpapers.
 * Also creates a downscaled 360px JPEG thumbnail for the My Wallpapers library.
 */
export interface ExtractedWallpaperInfo {
  dataUrl: string;
  thumbnailUrl: string;
  widthPx: number;
  heightPx: number;
  accentHex: string;
  secondaryHex: string;
  formatLabel: string;
}

export async function processWallpaperFile(file: File): Promise<ExtractedWallpaperInfo> {
  const rawDataUrl = await readFileAsDataUrl(file);
  const img = await loadImage(rawDataUrl);

  const widthPx = img.naturalWidth || img.width;
  const heightPx = img.naturalHeight || img.height;

  // Compress full wallpaper slightly to fit comfortably in localStorage if very large
  const maxFullSide = 1440;
  const fullScale = Math.min(1, maxFullSide / Math.max(widthPx, heightPx));
  const fullCanvas = document.createElement('canvas');
  fullCanvas.width = Math.max(1, Math.round(widthPx * fullScale));
  fullCanvas.height = Math.max(1, Math.round(heightPx * fullScale));
  const fullCtx = fullCanvas.getContext('2d');
  if (fullCtx) {
    fullCtx.drawImage(img, 0, 0, fullCanvas.width, fullCanvas.height);
  }
  const dataUrl = fullCanvas.toDataURL('image/jpeg', 0.84);

  // Create 360px cached thumbnail
  const thumbMax = 360;
  const thumbScale = Math.min(1, thumbMax / Math.max(widthPx, heightPx));
  const thumbCanvas = document.createElement('canvas');
  thumbCanvas.width = Math.max(1, Math.round(widthPx * thumbScale));
  thumbCanvas.height = Math.max(1, Math.round(heightPx * thumbScale));
  const thumbCtx = thumbCanvas.getContext('2d');
  if (thumbCtx) {
    thumbCtx.drawImage(img, 0, 0, thumbCanvas.width, thumbCanvas.height);
  }
  const thumbnailUrl = thumbCanvas.toDataURL('image/jpeg', 0.78);

  // Extract vibrancy-weighted HSV dominant hues from a 48x48 sample
  const { accentHex, secondaryHex } = extractDominantColors(img);

  const mime = file.type.toLowerCase();
  const formatLabel = mime.includes('png')
    ? 'PNG'
    : mime.includes('webp')
      ? 'WebP'
      : 'JPEG';

  return {
    dataUrl,
    thumbnailUrl,
    widthPx,
    heightPx,
    accentHex,
    secondaryHex,
    formatLabel,
  };
}

function readFileAsDataUrl(file: File): Promise<string> {
  return new Promise((resolve, reject) => {
    const reader = new FileReader();
    reader.onload = () => resolve(String(reader.result));
    reader.onerror = () => reject(reader.error ?? new Error('Failed to read image'));
    reader.readAsDataURL(file);
  });
}

function loadImage(src: string): Promise<HTMLImageElement> {
  return new Promise((resolve, reject) => {
    const img = new Image();
    img.onload = () => resolve(img);
    img.onerror = () => reject(new Error('Failed to decode image'));
    img.src = src;
  });
}

function extractDominantColors(img: HTMLImageElement): { accentHex: string; secondaryHex: string } {
  const sampleSize = 48;
  const canvas = document.createElement('canvas');
  canvas.width = sampleSize;
  canvas.height = sampleSize;
  const ctx = canvas.getContext('2d');
  if (!ctx) return { accentHex: '#4F9EFF', secondaryHex: '#22D3EE' };

  ctx.drawImage(img, 0, 0, sampleSize, sampleSize);
  const { data } = ctx.getImageData(0, 0, sampleSize, sampleSize);

  const buckets = new Float32Array(24);
  const rSum = new Float32Array(24);
  const gSum = new Float32Array(24);
  const bSum = new Float32Array(24);

  for (let i = 0; i < data.length; i += 4) {
    const r = data[i] / 255;
    const g = data[i + 1] / 255;
    const b = data[i + 2] / 255;
    const { h, s, v } = rgbToHsv(r, g, b);
    if (v < 0.14 || v > 0.96 || s < 0.12) continue;
    const weight = s * s * (0.4 + v * 0.6);
    const idx = Math.min(23, Math.floor((h / 360) * 24));
    buckets[idx] += weight;
    rSum[idx] += r * 255 * weight;
    gSum[idx] += g * 255 * weight;
    bSum[idx] += b * 255 * weight;
  }

  let bestIdx = -1;
  let bestWeight = 0;
  for (let i = 0; i < 24; i++) {
    if (buckets[i] > bestWeight) {
      bestWeight = buckets[i];
      bestIdx = i;
    }
  }

  if (bestIdx < 0) return { accentHex: '#4F9EFF', secondaryHex: '#22D3EE' };

  let secondIdx = -1;
  let secondWeight = 0;
  for (let i = 0; i < 24; i++) {
    const dist = Math.min(Math.abs(i - bestIdx), 24 - Math.abs(i - bestIdx));
    if (dist < 3) continue;
    if (buckets[i] > secondWeight) {
      secondWeight = buckets[i];
      secondIdx = i;
    }
  }

  const accentHex = rgbToHex(
    rSum[bestIdx] / bestWeight,
    gSum[bestIdx] / bestWeight,
    bSum[bestIdx] / bestWeight,
  );
  const secondaryHex =
    secondIdx >= 0 && secondWeight > 0
      ? rgbToHex(
          rSum[secondIdx] / secondWeight,
          gSum[secondIdx] / secondWeight,
          bSum[secondIdx] / secondWeight,
        )
      : accentHex;

  return { accentHex, secondaryHex };
}

function rgbToHsv(r: number, g: number, b: number): { h: number; s: number; v: number } {
  const max = Math.max(r, g, b);
  const min = Math.min(r, g, b);
  const d = max - min;
  let h = 0;
  if (d !== 0) {
    if (max === r) h = ((g - b) / d + (g < b ? 6 : 0)) * 60;
    else if (max === g) h = ((b - r) / d + 2) * 60;
    else h = ((r - g) / d + 4) * 60;
  }
  const s = max === 0 ? 0 : d / max;
  return { h, s, v: max };
}

function rgbToHex(r: number, g: number, b: number): string {
  const toHex = (n: number) =>
    Math.max(0, Math.min(255, Math.round(n)))
      .toString(16)
      .padStart(2, '0');
  return `#${toHex(r)}${toHex(g)}${toHex(b)}`.toUpperCase();
}

export function ensureContrastHex(hex: string, darkTheme: boolean): string {
  const clean = hex.replace('#', '');
  if (clean.length !== 6) return hex;
  const r = parseInt(clean.slice(0, 2), 16) / 255;
  const g = parseInt(clean.slice(2, 4), 16) / 255;
  const b = parseInt(clean.slice(4, 6), 16) / 255;
  const lum = 0.2126 * r + 0.7152 * g + 0.0722 * b;
  if (darkTheme && lum < 0.32) {
    return rgbToHex((r + (1 - r) * 0.42) * 255, (g + (1 - g) * 0.42) * 255, (b + (1 - b) * 0.42) * 255);
  }
  if (!darkTheme && lum > 0.48) {
    return rgbToHex(r * 0.62 * 255, g * 0.62 * 255, b * 0.62 * 255);
  }
  return hex;
}
