'use client';

interface WeightPercentageDisplayProps {
  time: number;
  risk: number;
}

export function WeightPercentageDisplay({ time, risk }: WeightPercentageDisplayProps) {
  return (
    <p
      className="text-sm font-semibold text-[var(--color-light)]/90 tabular-nums"
      aria-live="polite"
    >
      Time: {Math.round(time)}% | Risk: {Math.round(risk)}%
    </p>
  );
}
