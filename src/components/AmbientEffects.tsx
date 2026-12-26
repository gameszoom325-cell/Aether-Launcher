import React from 'react';

interface AmbientEffectsProps {
  starParticlesEnabled: boolean;
  twinkleEnabled: boolean;
  glowEffectsEnabled: boolean;
  ambientBackgroundEffectsEnabled: boolean;
  reduceAnimations: boolean;
  isDarkBackdrop: boolean;
}

/**
 * Restrained atmospheric overlay — zero neon blobs, floating dots, or twinkling animations.
 * Preserves preference props for compatibility while rendering only subtle tonal depth.
 */
export const AmbientEffectsOverlay: React.FC<AmbientEffectsProps> = ({
  glowEffectsEnabled,
  ambientBackgroundEffectsEnabled,
  isDarkBackdrop,
}) => {
  if (!glowEffectsEnabled && !ambientBackgroundEffectsEnabled) {
    return null;
  }

  return (
    <div className="absolute inset-0 pointer-events-none overflow-hidden" aria-hidden="true">
      {ambientBackgroundEffectsEnabled && (
        <div
          className="absolute inset-0"
          style={{
            background: isDarkBackdrop
              ? 'linear-gradient(180deg, rgba(255, 255, 255, 0.022) 0%, transparent 32%)'
              : 'linear-gradient(180deg, rgba(0, 0, 0, 0.018) 0%, transparent 28%)',
          }}
        />
      )}
    </div>
  );
};
