'use client';

interface PriorityIndicatorProps {
  time: number;
  risk: number;
}

function getPriorityText(time: number, risk: number): string {
  const diff = Math.abs(time - risk);

  if (diff <= 10) {
    return 'Equilíbrio entre tempo e risco';
  }

  if (time > risk) {
    if (time >= 70) return 'Tempo de deslocamento com alta prioridade';
    return 'Tempo de deslocamento com prioridade moderada';
  }

  if (risk >= 70) return 'Risco com alta prioridade';
  return 'Risco de incêndio com prioridade moderada';
}

export function PriorityIndicator({ time, risk }: PriorityIndicatorProps) {
  const text = getPriorityText(time, risk);

  return (
    <p
      className="text-base font-medium text-[var(--color-light)] text-center transition-opacity duration-150"
      role="status"
      aria-live="polite"
    >
      {text}
    </p>
  );
}
