'use client';

import { useState, useCallback, useEffect } from 'react';
import { AlgorithmWeightCard } from './algorithm-weight-card';
import { getToken, checkUnauthorized } from '@/services/auth';

const DEFAULT_SLIDER_VALUE = 50;
const API_URL = process.env.NEXT_PUBLIC_API_URL;

function getHeaders(): Record<string, string> {
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
  };

  if (typeof window !== 'undefined') {
    const token = getToken();
    if (token) {
      headers['Authorization'] = `Bearer ${token}`;
    }
  }
  return headers;
}

export function SettingsAlgorithmWeightsPage() {
  const [sliderValue, setSliderValue] = useState(DEFAULT_SLIDER_VALUE);
  const [isSaving, setIsSaving] = useState(false);
  const [lastSavedAt, setLastSavedAt] = useState<Date | null>(null);

  useEffect(() => {
    async function carregarConfiguracao() {
      try {
        const response = await fetch(`${API_URL}/config/algorithm`, {
          headers: getHeaders(),
        });
        if (checkUnauthorized(response)) return;
        if (response.ok) {
          const data = await response.json();
          if (data.weights?.distance !== undefined && data.weights?.severity !== undefined) {
            const total = data.weights.distance + data.weights.severity;
            if (total > 0) {
              const severityPercent = Math.round((data.weights.severity / total) * 100);
              setSliderValue(severityPercent);
            }
          }
        }
      } catch (error) {
        console.error('Erro ao carregar pesos:', error);
      }
    }
    carregarConfiguracao();
  }, []);

  const handleRestore = useCallback(async () => {
    setSliderValue(DEFAULT_SLIDER_VALUE);
    setIsSaving(true);
    try {
      const response = await fetch(`${API_URL}/config/algorithm`, {
        method: 'PUT',
        headers: getHeaders(),
        body: JSON.stringify({
          weights: { distance: 1.0, severity: 1.0 },
        }),
      });
      if (checkUnauthorized(response)) return;
      setLastSavedAt(null);
    } catch (error) {
      console.error('Erro ao restaurar pesos:', error);
    } finally {
      setIsSaving(false);
    }
  }, []);

  const handleSave = useCallback(async () => {
    setIsSaving(true);
    try {
      const distanceWeight = (100 - sliderValue) / 100;
      const severityWeight = sliderValue / 100;

      const response = await fetch(`${API_URL}/config/algorithm`, {
        method: 'PUT',
        headers: getHeaders(),
        body: JSON.stringify({
          weights: { distance: distanceWeight, severity: severityWeight },
        }),
      });

      if (checkUnauthorized(response)) return;

      if (!response.ok) {
        throw new Error('Falha ao salvar configuração');
      }

      setLastSavedAt(new Date());
    } catch (error) {
      console.error('Erro ao salvar pesos:', error);
      alert('Erro ao salvar configuração');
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
          Configuração salva às{' '}
          {lastSavedAt.toLocaleTimeString('pt-BR', { hour: '2-digit', minute: '2-digit' })}
          .
        </p>
      )}
    </div>
  );
}
