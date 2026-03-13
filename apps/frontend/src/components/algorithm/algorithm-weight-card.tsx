'use client';

import { AlgorithmPrioritySlider } from './algorithm-priority-slider';
import { PriorityIndicator } from './priority-indicator';
import { WeightPercentageDisplay } from './weight-percentage-display';
import { SettingsActions } from './settings-actions';

interface AlgorithmWeightCardProps {
  sliderValue: number;
  onSliderChange: (value: number) => void;
  onRestore: () => void;
  onSave: () => void;
  isSaving?: boolean;
}

export function AlgorithmWeightCard({
  sliderValue,
  onSliderChange,
  onRestore,
  onSave,
  isSaving = false,
}: AlgorithmWeightCardProps) {
  const time = 100 - sliderValue;
  const risk = sliderValue;

  return (
    <article className="rounded-xl bg-[var(--color-dark-secondary)] p-6 md:p-8 border border-[var(--color-dark-secondary)]">
      <header className="mb-8">
        <h3 className="text-lg font-semibold text-[var(--color-light)] mb-2">
          Prioridade de decisão
        </h3>
        <p className="text-sm text-[var(--color-light)]/85 max-w-2xl leading-relaxed">
          Defina se o algoritmo deve priorizar o tempo de chegada das equipes ou o nível de risco de incêndio ao recomendar recursos.
        </p>
      </header>

      <div className="flex flex-col gap-6">
        <AlgorithmPrioritySlider value={sliderValue} onChange={onSliderChange} />

        <div className="flex flex-col items-center gap-3 py-2">
          <PriorityIndicator time={time} risk={risk} />
          <WeightPercentageDisplay time={time} risk={risk} />
        </div>

        <SettingsActions
          onRestore={onRestore}
          onSave={onSave}
          isSaving={isSaving}
        />
      </div>
    </article>
  );
}
