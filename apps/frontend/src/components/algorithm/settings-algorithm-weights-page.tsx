'use client';

import { useState, useCallback, useEffect } from 'react';
import { AlgorithmWeightCard } from './algorithm-weight-card';

const DEFAULT_SLIDER_VALUE = 50;
const STORAGE_KEY = 'algorithm_weights';

export function SettingsAlgorithmWeightsPage() {
  const [sliderValue, setSliderValue] = useState(DEFAULT_SLIDER_VALUE);
  const [isSaving, setIsSaving] = useState(false);
  const [lastSavedAt, setLastSavedAt] = useState<Date | null>(null);

  useEffect(() => {
    if (typeof window === 'undefined') return;

    const stored = window.localStorage.getItem(STORAGE_KEY);
    if (!stored) return;

    try {
      const parsed = JSON.parse(stored) as { timeWeight: number; riskWeight: number };
      if (
        typeof parsed.timeWeight === 'number' &&
        typeof parsed.riskWeight === 'number' &&
        parsed.timeWeight + parsed.riskWeight === 100
      ) {
        setSliderValue(parsed.riskWeight);
      }
    } catch {
      // ignore invalid stored value
    }
  }, []);

  const handleRestore = useCallback(() => {
    setSliderValue(DEFAULT_SLIDER_VALUE);
    if (typeof window !== 'undefined') {
      window.localStorage.removeItem(STORAGE_KEY);
    }
    setLastSavedAt(null);
  }, []);

  const handleSave = useCallback(async () => {
    setIsSaving(true);
    try {
      const timeWeight = 100 - sliderValue;
      const riskWeight = sliderValue;

      if (typeof window !== 'undefined') {
        window.localStorage.setItem(
          STORAGE_KEY,
          JSON.stringify({ timeWeight, riskWeight }),
        );
      }

      setLastSavedAt(new Date());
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
          Ajuste a prioridade entre tempo de deslocamento e risco de incêndio na
          recomendação automática de recursos.
        </p>
      </header>

      <AlgorithmWeightCard
        sliderValue={sliderValue}
        onSliderChange={setSliderValue}
        onRestore={handleRestore}
        onSave={handleSave}
        isSaving={isSaving}
      />

      {lastSavedAt && (
        <p className="text-xs text-[var(--color-light)]/70">
          Configuração salva localmente às{' '}
          {lastSavedAt.toLocaleTimeString('pt-BR', { hour: '2-digit', minute: '2-digit' })}
          .
        </p>
      )}
    </div>
  );
}
