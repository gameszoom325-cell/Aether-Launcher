import React, { useMemo } from 'react';

const ALLOWED_TAGS = new Set([
  'svg',
  'g',
  'path',
  'circle',
  'ellipse',
  'rect',
  'line',
  'polyline',
  'polygon',
  'defs',
  'clippath',
  'mask',
]);

const ATTR_MAP: Record<string, string> = {
  viewbox: 'viewBox',
  'stroke-width': 'strokeWidth',
  'stroke-linecap': 'strokeLinecap',
  'stroke-linejoin': 'strokeLinejoin',
  'stroke-dasharray': 'strokeDasharray',
  'stroke-dashoffset': 'strokeDashoffset',
  'stroke-miterlimit': 'strokeMiterlimit',
  'stroke-opacity': 'strokeOpacity',
  'fill-rule': 'fillRule',
  'clip-rule': 'clipRule',
  'fill-opacity': 'fillOpacity',
  'clip-path': 'clipPath',
  'stop-color': 'stopColor',
  'stop-opacity': 'stopOpacity',
  class: 'className',
};

const BLOCKED_ATTRS = new Set(['xmlns', 'xmlns:xlink', 'style']);

function nodeToReact(node: Element, keyPrefix: string): React.ReactNode {
  const tag = node.tagName.toLowerCase();
  if (!ALLOWED_TAGS.has(tag)) return null;

  const props: Record<string, unknown> = { key: keyPrefix };
  for (let i = 0; i < node.attributes.length; i++) {
    const attr = node.attributes[i];
    const name = attr.name.toLowerCase();
    if (name.startsWith('on') || BLOCKED_ATTRS.has(name)) continue;
    if (name === 'href' || name === 'xlink:href') continue;
    const mapped = ATTR_MAP[name] ?? attr.name;
    props[mapped] = attr.value;
  }

  const children: React.ReactNode[] = [];
  for (let i = 0; i < node.children.length; i++) {
    const child = nodeToReact(node.children[i], `${keyPrefix}-${i}`);
    if (child) children.push(child);
  }

  const reactTag = tag === 'clippath' ? 'clipPath' : tag;
  return React.createElement(reactTag, props, children.length > 0 ? children : undefined);
}

interface SvgRendererProps {
  svgMarkup?: string;
  pngFallbackUrl?: string;
  alt?: string;
  sizePx?: number;
  color?: string;
  className?: string;
}

/**
 * SvgRenderer:
 * Converts sanitized SVG markup directly into a React element tree (zero dangerouslySetInnerHTML),
 * supports automatic currentColor accent recoloring, and falls back gracefully to PNG when SVG is absent.
 */
export const SvgRenderer: React.FC<SvgRendererProps> = React.memo(
  ({ svgMarkup, pngFallbackUrl, alt = '', sizePx = 20, color = 'currentColor', className = '' }) => {
    const rendered = useMemo(() => {
      if (!svgMarkup || typeof DOMParser === 'undefined') return null;
      try {
        const doc = new DOMParser().parseFromString(svgMarkup, 'image/svg+xml');
        const svgEl = doc.documentElement;
        if (!svgEl || svgEl.tagName.toLowerCase() !== 'svg') return null;
        if (svgEl.querySelector('parsererror')) return null;

        const props: Record<string, unknown> = {
          width: sizePx,
          height: sizePx,
          viewBox: svgEl.getAttribute('viewBox') ?? '0 0 24 24',
          fill: svgEl.getAttribute('fill') ?? 'none',
          color,
          className: `shrink-0 ${className}`.trim(),
          'aria-hidden': alt ? undefined : true,
          role: alt ? 'img' : undefined,
          style: { display: 'block', color },
        };

        const stroke = svgEl.getAttribute('stroke');
        if (stroke) props.stroke = stroke;
        const strokeWidth = svgEl.getAttribute('stroke-width');
        if (strokeWidth) props.strokeWidth = strokeWidth;
        const strokeLinecap = svgEl.getAttribute('stroke-linecap');
        if (strokeLinecap) props.strokeLinecap = strokeLinecap;
        const strokeLinejoin = svgEl.getAttribute('stroke-linejoin');
        if (strokeLinejoin) props.strokeLinejoin = strokeLinejoin;

        const children: React.ReactNode[] = [];
        for (let i = 0; i < svgEl.children.length; i++) {
          const child = nodeToReact(svgEl.children[i], `n-${i}`);
          if (child) children.push(child);
        }

        return React.createElement('svg', props, children);
      } catch {
        return null;
      }
    }, [svgMarkup, sizePx, color, className, alt]);

    if (rendered) return <>{rendered}</>;

    if (pngFallbackUrl) {
      return (
        <img
          src={pngFallbackUrl}
          alt={alt}
          width={sizePx}
          height={sizePx}
          loading="lazy"
          decoding="async"
          className={`shrink-0 object-contain ${className}`.trim()}
          style={{ width: sizePx, height: sizePx }}
        />
      );
    }

    return null;
  },
);
SvgRenderer.displayName = 'SvgRenderer';
