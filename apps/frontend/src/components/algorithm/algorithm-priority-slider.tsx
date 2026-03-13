'use client';

interface AlgorithmPrioritySliderProps {
  value: number;
  onChange: (value: number) => void;
}

export function AlgorithmPrioritySlider({
  value,
  onChange,
}: AlgorithmPrioritySliderProps) {
  return (
    <div className="w-full mx-auto">
      <div className="flex justify-between items-start gap-8 mb-6">
        <div className="flex-1 min-w-0 text-left">
          <p className="text-base font-semibold text-[var(--color-light)] mb-1">
            Tempo de deslocamento
          </p>
          <p className="text-sm text-[var(--color-light)]/80 leading-relaxed">
            Prioriza equipes mais próximas para reduzir o tempo de chegada.
          </p>
        </div>
        <div className="flex-1 min-w-0 text-right">
          <p className="text-base font-semibold text-[var(--color-light)] mb-1">
            Risco de incêndio
          </p>
          <p className="text-sm text-[var(--color-light)]/80 leading-relaxed">
            Prioriza ocorrências mais críticas mesmo que a distância seja maior.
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
          aria-label="Prioridade entre tempo de deslocamento e risco de incêndio"
          aria-valuemin={0}
          aria-valuemax={100}
          aria-valuenow={value}
          aria-valuetext={`Tempo ${100 - value}%, Risco ${value}%`}
        />
      </div>
    </div>
  );
}
