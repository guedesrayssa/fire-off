'use client';

import { Icon, type IconName } from '@/components/ui/icon';

interface ResourceItemProps {
  name: string;
  icon: IconName;
  value: number;
  onIncrement: () => void;
  onDecrement: () => void;
}

export function ResourceItem({
  name,
  icon,
  value,
  onIncrement,
  onDecrement,
}: ResourceItemProps) {
  const canDecrement = value > 0;

  return (
    <div className="flex items-center justify-between gap-4 p-4 rounded-xl bg-[var(--color-dark-secondary)]/60 hover:bg-[var(--color-dark-secondary)] transition-all duration-200">
      <div className="flex items-center gap-3 min-w-0">
        <div className="flex items-center justify-center w-10 h-10 rounded-lg bg-[var(--color-teal)]/20 shrink-0">
          <Icon
            name={icon}
            size={22}
            className="text-[var(--color-teal)]"
            aria-hidden
          />
        </div>
        <span className="text-sm font-medium text-[var(--color-light)] truncate">
          {name}
        </span>
      </div>

      <div className="flex items-center gap-1 shrink-0">
        <button
          type="button"
          onClick={onDecrement}
          disabled={!canDecrement}
          className="flex items-center justify-center w-10 h-10 rounded-lg bg-[var(--color-dark-primary)] text-[var(--color-light)] hover:bg-[var(--color-teal)]/20 disabled:opacity-40 disabled:cursor-not-allowed disabled:hover:bg-[var(--color-dark-primary)] transition-all duration-200 focus:outline-none focus:ring-2 focus:ring-[var(--color-teal)] focus:ring-offset-2 focus:ring-offset-[var(--color-dark-primary)]"
          aria-label={`Diminuir quantidade de ${name}`}
        >
          <Icon name="MinusOutlined" size={18} />
        </button>

        <span
          className="min-w-[2.5rem] text-center text-base font-semibold text-[var(--color-light)] tabular-nums"
          role="status"
          aria-live="polite"
        >
          {value}
        </span>

        <button
          type="button"
          onClick={onIncrement}
          className="flex items-center justify-center w-10 h-10 rounded-lg bg-[var(--color-dark-primary)] text-[var(--color-light)] hover:bg-[var(--color-teal)]/20 transition-all duration-200 focus:outline-none focus:ring-2 focus:ring-[var(--color-teal)] focus:ring-offset-2 focus:ring-offset-[var(--color-dark-primary)]"
          aria-label={`Aumentar quantidade de ${name}`}
        >
          <Icon name="PlusOutlined" size={18} />
        </button>
      </div>
    </div>
  );
}
