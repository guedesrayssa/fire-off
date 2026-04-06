"use client";

import { Icon, type IconName } from "@/components/ui/icon";

interface ResourceItemProps {
  name: string;
  icon: IconName;
  value: number;
  onIncrement: () => void;
  onDecrement: () => void;
  readOnly?: boolean;
}

export function ResourceItem({
  name,
  icon,
  value,
  onIncrement,
  onDecrement,
  readOnly = false,
}: ResourceItemProps) {
  const canDecrement = value > 0;

  if (readOnly) {
    return (
      <div className="flex items-center justify-between gap-3 rounded-lg bg-dark-secondary/60 px-3 py-2">
        <div className="flex min-w-0 items-center gap-2.5">
          <div className="flex h-7 w-7 shrink-0 items-center justify-center rounded-md bg-teal/20">
            <Icon name={icon} size={16} className="text-teal" aria-hidden />
          </div>
          <span className="truncate text-[0.78rem] font-medium text-light">{name}</span>
        </div>
        <span className="text-[0.82rem] font-semibold text-light tabular-nums">
          {value}
        </span>
      </div>
    );
  }

  return (
    <div className="flex items-center justify-between gap-4 rounded-xl bg-dark-secondary/60 p-4 transition-all duration-200 hover:bg-dark-secondary">
      <div className="flex min-w-0 items-center gap-3">
        <div className="flex h-10 w-10 shrink-0 items-center justify-center rounded-lg bg-teal/20">
          <Icon name={icon} size={22} className="text-teal" aria-hidden />
        </div>
        <span className="truncate text-sm font-medium text-light">{name}</span>
      </div>

      <div className="flex shrink-0 items-center gap-1">
        <button
          type="button"
          onClick={onDecrement}
          disabled={!canDecrement}
          className="flex h-10 w-10 items-center justify-center rounded-lg bg-dark-primary text-light transition-all duration-200 hover:bg-teal/20 focus:ring-2 focus:ring-teal focus:ring-offset-2 focus:ring-offset-dark-primary focus:outline-none disabled:cursor-not-allowed disabled:opacity-40 disabled:hover:bg-dark-primary"
          aria-label={`Diminuir quantidade de ${name}`}
        >
          <Icon name="MinusOutlined" size={18} />
        </button>

        <span
          className="min-w-10 text-center text-base font-semibold text-light tabular-nums"
          role="status"
          aria-live="polite"
        >
          {value}
        </span>

        <button
          type="button"
          onClick={onIncrement}
          className="flex h-10 w-10 items-center justify-center rounded-lg bg-dark-primary text-light transition-all duration-200 hover:bg-teal/20 focus:ring-2 focus:ring-teal focus:ring-offset-2 focus:ring-offset-dark-primary focus:outline-none"
          aria-label={`Aumentar quantidade de ${name}`}
        >
          <Icon name="PlusOutlined" size={18} />
        </button>
      </div>
    </div>
  );
}
