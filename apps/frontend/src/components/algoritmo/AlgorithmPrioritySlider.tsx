'use client';

interface AlgorithmPrioritySliderProps {
  value: number;
  onChange: (value: number) => void;
}

export function AlgorithmPrioritySlider({ value, onChange }: AlgorithmPrioritySliderProps) {
  return (
    <div className="w-full max-w-4xl mx-auto">
      <div className="flex justify-between items-start gap-8 mb-6">
        <div className="flex-1 min-w-0 text-left">
          <p className="text-base font-semibold text-[var(--color-light)] mb-1">
            Travel time
          </p>
          <p className="text-sm text-[var(--color-light)]/80 leading-relaxed">
            Prioritizes closer teams to reduce arrival time.
          </p>
        </div>
        <div className="flex-1 min-w-0 text-right">
          <p className="text-base font-semibold text-[var(--color-light)] mb-1">
            Fire risk
          </p>
          <p className="text-sm text-[var(--color-light)]/80 leading-relaxed">
            Prioritizes more critical occurrences even if travel distance is greater.
          </p>
        </div>
      </div>

      <div
        className="algorithm-priority-slider-wrapper"
        style={{ '--slider-progress': `${value}%` } as React.CSSProperties}
      >
        <div className="algorithm-priority-slider-track" aria-hidden />
        <div className="algorithm-priority-slider-fill" aria-hidden />
        <input
          type="range"
          min={0}
          max={100}
          value={value}
          onChange={(e) => onChange(Number(e.target.value))}
          className="algorithm-priority-slider"
          aria-label="Priority between travel time and fire risk"
          aria-valuemin={0}
          aria-valuemax={100}
          aria-valuenow={value}
          aria-valuetext={`Time ${100 - value}%, Risk ${value}%`}
        />
      </div>
    </div>
  );
}
