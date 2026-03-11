'use client';

import { AlgorithmPrioritySlider } from './AlgorithmPrioritySlider';
import { PriorityIndicator } from './PriorityIndicator';
import { WeightPercentageDisplay } from './WeightPercentageDisplay';
import { SettingsActions } from './SettingsActions';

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
          Decision priority
        </h3>
        <p className="text-sm text-[var(--color-light)]/85 max-w-2xl leading-relaxed">
          Define whether the algorithm should prioritize team arrival time or fire
          risk level when recommending resources.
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
