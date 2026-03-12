'use client';

interface WeightPercentageDisplayProps {
  time: number;
  risk: number;
}

export function WeightPercentageDisplay({
  time,
  risk,
}: WeightPercentageDisplayProps) {
  return (
    <p
      className="text-sm font-semibold text-[var(--color-light)]/90 tabular-nums"
      aria-live="polite"
    >
      Tempo: {Math.round(time)}% | Risco: {Math.round(risk)}%
    </p>
  );
}
