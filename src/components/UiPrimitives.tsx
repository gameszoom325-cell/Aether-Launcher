import React from 'react';
import { ChevronLeft, ChevronRight, Search, X } from 'lucide-react';

export const HairlineDivider: React.FC<{ className?: string }> = ({ className = '' }) => (
  <div
    className={`w-full h-px ${className}`}
    style={{ backgroundColor: 'var(--aether-divider)' }}
  />
);

export const SectionHeader: React.FC<{
  title: string;
  trailingMono?: string;
  className?: string;
}> = ({ title, trailingMono, className = '' }) => (
  <div className={`flex items-center justify-between py-2 ${className}`}>
    <h3
      className="text-[11px] font-semibold uppercase tracking-[0.08em]"
      style={{ color: 'var(--aether-on-surface-variant)' }}
    >
      {title}
    </h3>
    {trailingMono && (
      <span
        className="font-aether-mono text-[11px]"
        style={{ color: 'var(--aether-on-surface-variant)' }}
      >
        {trailingMono}
      </span>
    )}
  </div>
);

export const TopBar: React.FC<{
  title: string;
  onBack?: () => void;
  trailingMono?: string;
  trailingAction?: React.ReactNode;
}> = ({ title, onBack, trailingMono, trailingAction }) => (
  <header className="flex items-center justify-between gap-3 px-4 py-3 shrink-0 min-h-[56px]">
    <div className="flex items-center gap-2 min-w-0">
      {onBack && (
        <button
          type="button"
          onClick={onBack}
          aria-label="Go back"
          className="w-9 h-9 rounded-[10px] flex items-center justify-center shrink-0 transition-colors hover:bg-black/5 dark:hover:bg-white/10 active:scale-95 cursor-pointer"
          style={{ color: 'var(--aether-on-surface)' }}
        >
          <ChevronLeft size={20} strokeWidth={1.75} />
        </button>
      )}
      <h1
        className="font-aether-display text-lg font-semibold tracking-[-0.02em] truncate"
        style={{ color: 'var(--aether-on-surface)' }}
      >
        {title}
      </h1>
    </div>
    <div className="flex items-center gap-2 shrink-0">
      {trailingMono && (
        <span
          className="font-aether-mono text-[11px] font-medium px-2"
          style={{ color: 'var(--aether-on-surface-variant)' }}
        >
          {trailingMono}
        </span>
      )}
      {trailingAction}
    </div>
  </header>
);

export const SettingsRow: React.FC<{
  title: string;
  subtitle?: string;
  leadingIcon?: React.ReactNode;
  leadingTint?: string;
  trailingContent?: React.ReactNode;
  onClick?: () => void;
  disabled?: boolean;
}> = ({
  title,
  subtitle,
  leadingIcon,
  trailingContent,
  onClick,
  disabled = false,
}) => {
  const interactive = Boolean(onClick) && !disabled;
  return (
    <div
      role={interactive ? 'button' : undefined}
      tabIndex={interactive ? 0 : undefined}
      onClick={interactive ? onClick : undefined}
      onKeyDown={
        interactive
          ? (e) => {
              if (e.key === 'Enter' || e.key === ' ') {
                e.preventDefault();
                onClick?.();
              }
            }
          : undefined
      }
      className={`flex items-center gap-3.5 py-3 px-2 rounded-xl transition-colors ${
        interactive ? 'cursor-pointer hover:bg-black/[0.04] dark:hover:bg-white/[0.045]' : ''
      } ${disabled ? 'opacity-45 pointer-events-none' : ''}`}
    >
      {leadingIcon && (
        <div
          className="w-8 h-8 rounded-[10px] flex items-center justify-center shrink-0 border"
          style={{
            backgroundColor: 'var(--aether-surface-container)',
            borderColor: 'var(--aether-border)',
            color: 'var(--aether-on-surface)',
          }}
        >
          {leadingIcon}
        </div>
      )}
      <div className="flex-1 min-w-0">
        <div
          className="text-[14px] font-medium leading-snug truncate"
          style={{ color: 'var(--aether-on-surface)' }}
        >
          {title}
        </div>
        {subtitle && (
          <div
            className="text-[12px] leading-snug mt-0.5 line-clamp-2"
            style={{ color: 'var(--aether-on-surface-variant)' }}
          >
            {subtitle}
          </div>
        )}
      </div>
      {trailingContent !== undefined ? (
        <div className="shrink-0 flex items-center">{trailingContent}</div>
      ) : interactive ? (
        <ChevronRight
          size={16}
          strokeWidth={1.75}
          className="shrink-0 opacity-60"
          style={{ color: 'var(--aether-on-surface-variant)' }}
        />
      ) : null}
    </div>
  );
};

export const AetherSwitch: React.FC<{
  checked: boolean;
  onCheckedChange: (next: boolean) => void;
  ariaLabel?: string;
}> = ({ checked, onCheckedChange, ariaLabel }) => (
  <button
    type="button"
    role="switch"
    aria-checked={checked}
    aria-label={ariaLabel}
    onClick={(e) => {
      e.stopPropagation();
      onCheckedChange(!checked);
    }}
    className="relative w-10 h-6 rounded-full transition-colors duration-150 shrink-0 cursor-pointer border"
    style={{
      backgroundColor: checked ? 'var(--aether-accent)' : 'var(--aether-surface-container-high)',
      borderColor: checked ? 'transparent' : 'var(--aether-border)',
    }}
  >
    <span
      className="block w-4 h-4 rounded-full transition-transform duration-150"
      style={{
        backgroundColor: checked ? 'var(--aether-on-primary)' : 'var(--aether-on-surface-variant)',
        transform: checked ? 'translateX(19px)' : 'translateX(3px)',
      }}
    />
  </button>
);

export const SegmentedControl: React.FC<{
  options: string[];
  selectedIndex: number;
  onSelect: (idx: number) => void;
}> = ({ options, selectedIndex, onSelect }) => (
  <div
    className="flex items-center p-1 rounded-xl gap-1 border"
    style={{
      backgroundColor: 'var(--aether-surface-container)',
      borderColor: 'var(--aether-border)',
    }}
  >
    {options.map((opt, idx) => {
      const selected = idx === selectedIndex;
      return (
        <button
          key={opt}
          type="button"
          onClick={() => onSelect(idx)}
          className="flex-1 py-1.5 px-2.5 rounded-lg text-[12.5px] font-medium whitespace-nowrap truncate transition-colors duration-150 cursor-pointer"
          style={{
            backgroundColor: selected ? 'var(--aether-accent)' : 'transparent',
            color: selected ? 'var(--aether-on-primary)' : 'var(--aether-on-surface-variant)',
          }}
        >
          {opt}
        </button>
      );
    })}
  </div>
);

export const PrimaryButton: React.FC<{
  text: string;
  onClick: () => void;
  disabled?: boolean;
  className?: string;
}> = ({ text, onClick, disabled = false, className = '' }) => (
  <button
    type="button"
    disabled={disabled}
    onClick={onClick}
    className={`w-full h-11 rounded-[10px] font-medium text-[13.5px] flex items-center justify-center px-5 transition-opacity hover:opacity-90 active:opacity-80 whitespace-nowrap cursor-pointer disabled:opacity-40 disabled:pointer-events-none ${className}`}
    style={{
      backgroundColor: 'var(--aether-accent)',
      color: 'var(--aether-on-primary)',
    }}
  >
    {text}
  </button>
);

export const SecondaryButton: React.FC<{
  text: string;
  onClick: () => void;
  disabled?: boolean;
  className?: string;
}> = ({ text, onClick, disabled = false, className = '' }) => (
  <button
    type="button"
    disabled={disabled}
    onClick={onClick}
    className={`w-full h-11 rounded-[10px] font-medium text-[13.5px] flex items-center justify-center px-5 border transition-colors hover:bg-black/5 dark:hover:bg-white/5 whitespace-nowrap cursor-pointer disabled:opacity-40 disabled:pointer-events-none ${className}`}
    style={{
      backgroundColor: 'var(--aether-surface-container)',
      borderColor: 'var(--aether-border)',
      color: 'var(--aether-on-surface)',
    }}
  >
    {text}
  </button>
);

export const DestructiveButton: React.FC<{
  text: string;
  onClick: () => void;
  className?: string;
}> = ({ text, onClick, className = '' }) => (
  <button
    type="button"
    onClick={onClick}
    className={`w-full h-11 rounded-[10px] font-medium text-[13.5px] flex items-center justify-center px-5 border transition-opacity hover:opacity-90 whitespace-nowrap cursor-pointer ${className}`}
    style={{
      backgroundColor: 'rgba(229, 72, 77, 0.1)',
      borderColor: 'rgba(229, 72, 77, 0.25)',
      color: 'var(--aether-error)',
    }}
  >
    {text}
  </button>
);

export const AetherChip: React.FC<{
  label: string;
  selected?: boolean;
  onClick: () => void;
}> = ({ label, selected = false, onClick }) => (
  <button
    type="button"
    onClick={onClick}
    className="px-3 py-1.5 rounded-lg text-xs font-medium whitespace-nowrap shrink-0 transition-colors cursor-pointer border"
    style={{
      backgroundColor: selected ? 'var(--aether-accent)' : 'var(--aether-surface-container)',
      borderColor: selected ? 'transparent' : 'var(--aether-border)',
      color: selected ? 'var(--aether-on-primary)' : 'var(--aether-on-surface-variant)',
    }}
  >
    {label}
  </button>
);

export const SearchPill: React.FC<{
  placeholder: string;
  query: string;
  onQueryChange: (val: string) => void;
  onClear: () => void;
  onSubmit?: () => void;
  autoFocus?: boolean;
  className?: string;
  inputRef?: React.RefObject<HTMLInputElement | null>;
}> = ({
  placeholder,
  query,
  onQueryChange,
  onClear,
  onSubmit,
  autoFocus = false,
  className = '',
  inputRef,
}) => (
  <form
    onSubmit={(e) => {
      e.preventDefault();
      onSubmit?.();
    }}
    className={`flex items-center gap-2.5 h-11 px-3.5 rounded-xl border transition-colors ${className}`}
    style={{
      backgroundColor: 'var(--aether-surface-container)',
      borderColor: query ? 'var(--aether-outline)' : 'var(--aether-border)',
    }}
  >
    <Search
      size={16}
      strokeWidth={1.75}
      style={{ color: 'var(--aether-on-surface-variant)' }}
      className="shrink-0"
    />
    <input
      ref={inputRef}
      type="text"
      value={query}
      onChange={(e) => onQueryChange(e.target.value)}
      placeholder={placeholder}
      autoFocus={autoFocus}
      className="flex-1 bg-transparent outline-none text-[14px] min-w-0 placeholder:opacity-55"
      style={{ color: 'var(--aether-on-surface)' }}
    />
    {query && (
      <button
        type="button"
        onClick={onClear}
        aria-label="Clear search"
        className="w-6 h-6 rounded-md flex items-center justify-center hover:bg-black/10 dark:hover:bg-white/10 cursor-pointer shrink-0"
        style={{ color: 'var(--aether-on-surface-variant)' }}
      >
        <X size={14} />
      </button>
    )}
  </form>
);

export const EmptyState: React.FC<{
  title: string;
  message: string;
  icon?: React.ReactNode;
  actionLabel?: string;
  onAction?: () => void;
}> = ({ title, message, icon, actionLabel, onAction }) => (
  <div className="flex flex-col items-center justify-center text-center py-14 px-6 gap-2.5">
    {icon && (
      <div
        className="w-10 h-10 rounded-xl border flex items-center justify-center mb-1"
        style={{
          backgroundColor: 'var(--aether-surface-container)',
          borderColor: 'var(--aether-border)',
          color: 'var(--aether-on-surface-variant)',
        }}
      >
        {icon}
      </div>
    )}
    <h3
      className="text-sm font-semibold tracking-[-0.01em]"
      style={{ color: 'var(--aether-on-surface)' }}
    >
      {title}
    </h3>
    <p
      className="text-[13px] max-w-xs leading-relaxed"
      style={{ color: 'var(--aether-on-surface-variant)' }}
    >
      {message}
    </p>
    {actionLabel && onAction && (
      <button
        type="button"
        onClick={onAction}
        className="mt-2 px-4 py-2 rounded-[10px] text-xs font-medium cursor-pointer hover:opacity-90"
        style={{
          backgroundColor: 'var(--aether-accent)',
          color: 'var(--aether-on-primary)',
        }}
      >
        {actionLabel}
      </button>
    )}
  </div>
);

export const BottomSheetCard: React.FC<{
  title: string;
  subtitleMono?: string;
  onClose: () => void;
  headerActions?: React.ReactNode;
  footerHint?: string;
  children: React.ReactNode;
}> = ({ title, subtitleMono, onClose, headerActions, footerHint, children }) => (
  <div
    className="fixed inset-0 z-50 flex items-end sm:items-center justify-center p-4"
    style={{ backgroundColor: 'rgba(0, 0, 0, 0.56)' }}
    onClick={onClose}
  >
    <div
      className="w-full max-w-md rounded-[20px] p-5 border aether-fade-up max-h-[82vh] flex flex-col"
      style={{
        backgroundColor: 'var(--aether-surface)',
        borderColor: 'var(--aether-border)',
        boxShadow: 'var(--aether-shadow)',
      }}
      onClick={(e) => e.stopPropagation()}
    >
      <div className="flex items-start justify-between gap-3 mb-4 pb-3 border-b" style={{ borderColor: 'var(--aether-divider)' }}>
        <div className="min-w-0">
          <h2
            className="font-aether-display text-base font-semibold tracking-[-0.015em] truncate"
            style={{ color: 'var(--aether-on-surface)' }}
          >
            {title}
          </h2>
          {subtitleMono && (
            <div
              className="font-aether-mono text-[11px] truncate mt-0.5"
              style={{ color: 'var(--aether-on-surface-variant)' }}
            >
              {subtitleMono}
            </div>
          )}
        </div>
        <div className="flex items-center gap-1.5 shrink-0">
          {headerActions}
          <button
            type="button"
            onClick={onClose}
            aria-label="Close"
            className="w-8 h-8 rounded-lg flex items-center justify-center cursor-pointer hover:bg-black/5 dark:hover:bg-white/10"
            style={{ color: 'var(--aether-on-surface-variant)' }}
          >
            <X size={16} />
          </button>
        </div>
      </div>
      <div className="overflow-y-auto aether-scroll flex-1">{children}</div>
      {footerHint && (
        <p
          className="text-[11px] text-center mt-3 pt-2 border-t"
          style={{ color: 'var(--aether-on-surface-variant)', borderColor: 'var(--aether-divider)' }}
        >
          {footerHint}
        </p>
      )}
    </div>
  </div>
);

export const DialogModal: React.FC<{
  title: string;
  body?: string;
  confirmText?: string;
  dismissText?: string;
  destructive?: boolean;
  onConfirm?: () => void;
  onDismiss: () => void;
  children?: React.ReactNode;
}> = ({
  title,
  body,
  confirmText = 'Confirm',
  dismissText = 'Cancel',
  destructive = false,
  onConfirm,
  onDismiss,
  children,
}) => (
  <div
    className="fixed inset-0 z-50 flex items-center justify-center p-5"
    style={{ backgroundColor: 'rgba(0, 0, 0, 0.6)' }}
    onClick={onDismiss}
  >
    <div
      className="w-full max-w-sm rounded-[20px] p-6 border aether-scale-in"
      style={{
        backgroundColor: 'var(--aether-surface)',
        borderColor: 'var(--aether-border)',
        boxShadow: 'var(--aether-shadow)',
      }}
      onClick={(e) => e.stopPropagation()}
    >
      <h2
        className="font-aether-display text-lg font-semibold tracking-[-0.02em]"
        style={{ color: 'var(--aether-on-surface)' }}
      >
        {title}
      </h2>
      {body && (
        <p
          className="text-[13.5px] leading-relaxed mt-2 whitespace-pre-line"
          style={{ color: 'var(--aether-on-surface-variant)' }}
        >
          {body}
        </p>
      )}
      {children && <div className="mt-4">{children}</div>}
      {onConfirm && (
        <div className="flex items-center gap-2.5 mt-6">
          <SecondaryButton text={dismissText} onClick={onDismiss} className="flex-1" />
          {destructive ? (
            <DestructiveButton text={confirmText} onClick={onConfirm} className="flex-1" />
          ) : (
            <PrimaryButton text={confirmText} onClick={onConfirm} className="flex-1" />
          )}
        </div>
      )}
    </div>
  </div>
);

export const SliderRow: React.FC<{
  label: string;
  valueText: string;
  value: number;
  min: number;
  max: number;
  step?: number;
  onChange: (value: number) => void;
}> = ({ label, valueText, value, min, max, step = 1, onChange }) => (
  <div className="py-2.5">
    <div className="flex items-center justify-between mb-2">
      <span className="text-[12px]" style={{ color: 'var(--aether-on-surface)' }}>
        {label}
      </span>
      <span
        className="font-aether-mono text-[11px]"
        style={{ color: 'var(--aether-on-surface-variant)' }}
      >
        {valueText}
      </span>
    </div>
    <input
      type="range"
      min={min}
      max={max}
      step={step}
      value={value}
      onChange={(e) => onChange(parseFloat(e.target.value))}
      className="aether-slider w-full"
    />
  </div>
);

export const FloatingLetterIndicator: React.FC<{
  letter: string | null;
  glowEnabled: boolean;
}> = ({ letter }) => {
  if (!letter) return null;
  return (
    <div
      className="pointer-events-none absolute right-12 top-1/2 -translate-y-1/2 w-12 h-12 rounded-full border flex items-center justify-center font-aether-display text-[20px] font-medium z-30 aether-scale-in"
      style={{
        backgroundColor: 'var(--aether-surface-container-high)',
        borderColor: 'var(--aether-border-bright)',
        color: 'var(--aether-on-surface)',
      }}
    >
      {letter}
    </div>
  );
};
