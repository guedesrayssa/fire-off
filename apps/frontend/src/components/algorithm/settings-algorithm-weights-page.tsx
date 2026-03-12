'use client';

import { useState, useCallback } from 'react';
import { AlgorithmWeightCard } from './algorithm-weight-card';

const DEFAULT_SLIDER_VALUE = 50;

export function SettingsAlgorithmWeightsPage() {
  const [sliderValue, setSliderValue] = useState(DEFAULT_SLIDER_VALUE);
  const [isSaving, setIsSaving] = useState(false);

  const handleRestore = useCallback(() => {
    setSliderValue(DEFAULT_SLIDER_VALUE);
  }, []);

  const handleSave = useCallback(async () => {
    setIsSaving(true);
    try {
      const timeWeight = 100 - sliderValue;
      const riskWeight = sliderValue;
      const response = await fetch('/api/config/algoritmo/pesos', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ pesoTempo: timeWeight, pesoRisco: riskWeight }),
      });
      if (!response.ok) throw new Error('Failed to save');
    } catch {
      // In production: show error toast
    } finally {
      setIsSaving(false);
    }
  }, [sliderValue]);

  return (
    <div className="flex flex-col gap-8 max-w-4xl">
      <header>
        <h1 className="text-xl font-semibold text-[var(--color-light)] mb-2">
          Pesos do algoritmo
        </h1>
        <p className="text-sm text-[var(--color-light)]/85 max-w-2xl leading-relaxed">
          Ajuste a prioridade entre tempo de deslocamento e risco de incêndio na recomendação automática de recursos.
        </p>
      </header>

      <AlgorithmWeightCard
        sliderValue={sliderValue}
        onSliderChange={setSliderValue}
        onRestore={handleRestore}
        onSave={handleSave}
        isSaving={isSaving}
      />
    </div>
  );
}
