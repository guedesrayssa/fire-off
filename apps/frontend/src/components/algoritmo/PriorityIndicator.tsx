'use client';

interface PriorityIndicatorProps {
  time: number;
  risk: number;
}

function getPriorityText(time: number, risk: number): string {
  const diff = Math.abs(time - risk);

  if (diff <= 10) {
    return 'Balance between time and risk';
  }

  if (time > risk) {
    if (time >= 70) return 'Travel time with high priority';
    return 'Travel time with moderate priority';
  }

  if (risk >= 70) return 'Risk with high priority';
  return 'Fire risk with moderate priority';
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
