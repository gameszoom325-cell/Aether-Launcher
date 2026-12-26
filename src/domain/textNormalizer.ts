/**
 * Unicode NFD normalizer used to pre-compute searchable labels off the hot path.
 * Port of core/domain TextNormalizer.kt.
 */
const COMBINING_MARKS = /[\u0300-\u036f]+/g;
const NON_ALNUM_WHITESPACE = /[^\p{L}\p{N}]+/gu;

export function normalizeText(input: string): string {
  if (!input) return '';
  let isAscii = true;
  for (let i = 0; i < input.length; i++) {
    if (input.charCodeAt(i) > 0x7f) {
      isAscii = false;
      break;
    }
  }
  if (isAscii) {
    return input.toLowerCase().trim();
  }
  return input
    .normalize('NFD')
    .replace(COMBINING_MARKS, '')
    .toLowerCase()
    .trim();
}

export function tokenizeText(input: string): string[] {
  if (!input) return [];
  let withCamelSplit = '';
  for (let i = 0; i < input.length; i++) {
    const c = input[i];
    if (
      i > 0 &&
      c >= 'A' &&
      c <= 'Z' &&
      input[i - 1] >= 'a' &&
      input[i - 1] <= 'z'
    ) {
      withCamelSplit += ' ';
    }
    withCamelSplit += c;
  }
  const normalized = normalizeText(withCamelSplit);
  return normalized.split(NON_ALNUM_WHITESPACE).filter((t) => t.length > 0);
}
