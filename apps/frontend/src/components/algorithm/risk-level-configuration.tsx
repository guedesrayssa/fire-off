"use client";

import { useState, useCallback } from "react";
import {
  RiskLevelCard,
  type ResourcesConfig,
  type ResourceKey,
} from "./risk-level-card";

const LEVEL_DESCRIPTIONS: Record<number, string> = {
  1: "Foco inicial, baixa intensidade",
  2: "Expansão moderada, requer monitoramento",
  3: "Alta intensidade, múltiplos focos",
  4: "Situação crítica, máxima mobilização",
  5: "Emergência extrema, todos os recursos",
};

const DEFAULT_RESOURCES: ResourcesConfig = {
  airplane: 0,
  helicopter: 0,
  water_truck: 0,
  vehicle_4x2: 0,
  utility_vehicle: 0,
  vehicle_4x4: 0,
};

export type RiskLevelState = {
  level: number;
  resources: ResourcesConfig;
};

const createDefaultRiskLevels = (): RiskLevelState[] =>
  [1, 2, 3, 4, 5].map((level) => ({
    level,
    resources: { ...DEFAULT_RESOURCES },
  }));

export function RiskLevelConfiguration() {
  const [riskLevels, setRiskLevels] =
    useState<RiskLevelState[]>(createDefaultRiskLevels);

  const handleResourceChange = useCallback(
    (levelIndex: number, resourceKey: ResourceKey, value: number) => {
      setRiskLevels((prev) =>
        prev.map((item, i) =>
          i === levelIndex
            ? {
                ...item,
                resources: {
                  ...item.resources,
                  [resourceKey]: Math.max(0, value),
                },
              }
            : item,
        ),
      );
    },
    [],
  );

  const handleRestoreDefaultRiskLevels = useCallback(() => {
    setRiskLevels(createDefaultRiskLevels());
  }, []);

  const handleSave = useCallback(async () => {
    // TODO: Integrate with backend endpoint
    console.log("Saving risk level configuration:", riskLevels);
    // Simulate save
    await new Promise((resolve) => setTimeout(resolve, 500));
  }, [riskLevels]);

  return (
    <div className="flex flex-col gap-8">
      <header>
        <h1 className="text-xl font-semibold text-[var(--color-light)] mb-2">
          Configurar níveis de risco
        </h1>
        <p className="text-sm text-[var(--color-gray)] max-w-2xl">
          Configure a quantidade padrão de recursos recomendados para cada
          nível de severidade de incêndio. Essas definições serão usadas
          automaticamente quando uma ocorrência for classificada.
        </p>
      </header>

      <section className="flex flex-col gap-6">
        {riskLevels.map((item, index) => (
          <RiskLevelCard
            key={item.level}
            level={item.level}
            description={LEVEL_DESCRIPTIONS[item.level]}
            resources={item.resources}
            onResourceChange={(key, value) =>
              handleResourceChange(index, key, value)
            }
          />
        ))}
      </section>

      <footer className="flex gap-4 pt-4 border-t border-[var(--color-dark-secondary)]">
        <button
          type="button"
          onClick={handleRestoreDefaultRiskLevels}
          className="px-5 py-2.5 rounded-lg text-sm font-medium bg-[var(--color-dark-secondary)] text-[var(--color-light)] hover:bg-[var(--color-dark-secondary)]/80 transition-colors duration-200"
        >
          Restaurar padrão
        </button>
        <button
          type="button"
          onClick={handleSave}
          className="px-5 py-2.5 rounded-lg text-sm font-medium bg-[var(--color-teal)] text-white hover:bg-[var(--color-teal)]/90 transition-colors duration-200"
        >
          Salvar configuração
        </button>
      </footer>
    </div>
  );
}
