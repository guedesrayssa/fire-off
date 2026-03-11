"use client";

import { useState, useCallback } from "react";
import {
  NivelRiscoCard,
  type ResourcesConfig,
  type ResourceKey,
} from "./NivelRiscoCard";

const LEVEL_DESCRIPTIONS: Record<number, string> = {
  1: "Initial focus, low intensity",
  2: "Moderate expansion, requires monitoring",
  3: "High intensity, multiple fronts",
  4: "Critical situation, maximum mobilization",
  5: "Extreme emergency, all resources",
};

const DEFAULT_RESOURCES: ResourcesConfig = {
  aviao: 0,
  helicoptero: 0,
  caminhao_pipa: 0,
  veiculo_4x2: 0,
  veiculo_multiuso: 0,
  veiculo_4x4: 0,
};

export type RiskLevelState = {
  level: number;
  resources: ResourcesConfig;
};

const createDefaultLevels = (): RiskLevelState[] =>
  [1, 2, 3, 4, 5].map((level) => ({
    level,
    resources: { ...DEFAULT_RESOURCES },
  }));

export function ConfiguracaoNivelRisco() {
  const [riskLevels, setRiskLevels] =
    useState<RiskLevelState[]>(createDefaultLevels);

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

  const handleRestoreDefault = useCallback(() => {
    setRiskLevels(createDefaultLevels());
  }, []);

  const handleSave = useCallback(async () => {
    // TODO: Integrate with backend endpoint
    console.log("Saving configuration:", riskLevels);
    // Save simulation
    await new Promise((resolve) => setTimeout(resolve, 500));
  }, [riskLevels]);

  return (
    <div className="flex flex-col gap-8">
      <header>
        <h1 className="text-xl font-semibold text-[var(--color-light)] mb-2">
          Modify risk level
        </h1>
        <p className="text-sm text-[var(--color-gray)] max-w-2xl">
          Configure the default quantity of recommended resources for each fire
          severity level. These settings will be used automatically when an
          occurrence is classified.
        </p>
      </header>

      <section className="flex flex-col gap-6">
        {riskLevels.map((item, index) => (
          <NivelRiscoCard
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
          onClick={handleRestoreDefault}
          className="px-5 py-2.5 rounded-lg text-sm font-medium bg-[var(--color-dark-secondary)] text-[var(--color-light)] hover:bg-[var(--color-dark-secondary)]/80 transition-colors duration-200"
        >
          Restore default
        </button>
        <button
          type="button"
          onClick={handleSave}
          className="px-5 py-2.5 rounded-lg text-sm font-medium bg-[var(--color-teal)] text-white hover:bg-[var(--color-teal)]/90 transition-colors duration-200"
        >
          Save configuration
        </button>
      </footer>
    </div>
  );
}
