"use client";

import { useState, useCallback, useEffect } from "react";
import {
  RiskLevelCard,
  type ResourcesConfig,
  type ResourceKey,
} from "./risk-level-card";
import { Icon } from "@/components/ui/icon";
import { getToken, checkUnauthorized } from "@/services/auth";

const API_URL = process.env.NEXT_PUBLIC_API_URL;

function getHeaders(): Record<string, string> {
  const headers: Record<string, string> = {
    "Content-Type": "application/json",
  };

  if (typeof window !== "undefined") {
    const token = getToken();
    if (token) {
      headers["Authorization"] = `Bearer ${token}`;
    }
  }
  return headers;
}

/**
 * Níveis de risco conforme classificação do Fire Weather Index (FWI)
 * do Canadian Forest Fire Danger Rating System:
 *
 * Level  Danger Class   FWI Range
 *   1    Muito Baixo    0-1
 *   2    Baixo          2-4
 *   3    Moderado       5-8
 *   4    Alto           9-16
 *   5    Muito Alto     17-29
 *   6    Extremo        30+
 */
const RISK_LEVELS = [
  { level: 1, name: "Muito Baixo", description: "FWI 0-1 • Condições favoráveis, baixo risco de propagação", color: "#22c55e" },
  { level: 2, name: "Baixo", description: "FWI 2-4 • Risco controlável, monitoramento básico", color: "#84cc16" },
  { level: 3, name: "Moderado", description: "FWI 5-8 • Atenção redobrada, mobilização preventiva", color: "#eab308" },
  { level: 4, name: "Alto", description: "FWI 9-16 • Situação crítica, resposta rápida necessária", color: "#f97316" },
  { level: 5, name: "Muito Alto", description: "FWI 17-29 • Alta intensidade, máxima mobilização", color: "#ef4444" },
  { level: 6, name: "Extremo", description: "FWI 30+ • Emergência total, todos os recursos disponíveis", color: "#dc2626" },
];

const DEFAULT_RESOURCES: ResourcesConfig = {
  AIRPLANE: 0,
  HELICOPTER: 0,
  WATER_TRUCK: 0,
  VEHICLE_4X2: 0,
  UTILITY_VEHICLE: 0,
  VEHICLE_4X4: 0,
};

export type RiskLevelState = {
  level: number;
  resources: ResourcesConfig;
};

const createDefaultRiskLevels = (): RiskLevelState[] =>
  RISK_LEVELS.map(({ level }) => ({
    level,
    resources: { ...DEFAULT_RESOURCES },
  }));

interface DemandByLevelResponse {
  id: string;
  level: number;
  resourceType: ResourceKey;
  quantity: number;
}

export function RiskLevelConfiguration() {
  const [riskLevels, setRiskLevels] = useState<RiskLevelState[]>(createDefaultRiskLevels);
  const [selectedLevel, setSelectedLevel] = useState<number | null>(null);
  const [isLoading, setIsLoading] = useState(false);
  const [isSaving, setIsSaving] = useState(false);

  // Carregar dados do backend
  useEffect(() => {
    async function loadDemands() {
      setIsLoading(true);
      try {
        const response = await fetch(`${API_URL}/config/demand`, {
          headers: getHeaders(),
        });
        if (checkUnauthorized(response)) return;
        if (response.ok) {
          const data: DemandByLevelResponse[] = await response.json();

          // Agrupar por level
          const levelMap = new Map<number, ResourcesConfig>();
          RISK_LEVELS.forEach(({ level }) => {
            levelMap.set(level, { ...DEFAULT_RESOURCES });
          });

          data.forEach((item) => {
            const resources = levelMap.get(item.level);
            if (resources && item.resourceType in resources) {
              resources[item.resourceType] = item.quantity;
            }
          });

          setRiskLevels(
            RISK_LEVELS.map(({ level }) => ({
              level,
              resources: levelMap.get(level) || { ...DEFAULT_RESOURCES },
            }))
          );
        }
      } catch (error) {
        console.error("Erro ao carregar demandas:", error);
      } finally {
        setIsLoading(false);
      }
    }
    loadDemands();
  }, []);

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
    if (selectedLevel === null) return;

    setIsSaving(true);
    try {
      const levelState = riskLevels.find((l) => l.level === selectedLevel);
      if (!levelState) return;

      const resourceKeys: ResourceKey[] = ["AIRPLANE", "HELICOPTER", "WATER_TRUCK", "VEHICLE_4X2", "UTILITY_VEHICLE", "VEHICLE_4X4"];

      // Construir array de demandas para envio em bulk
      const demands = resourceKeys.map((resourceType) => ({
        level: selectedLevel,
        resourceType,
        quantity: levelState.resources[resourceType],
      }));

      const response = await fetch(`${API_URL}/config/demand/bulk`, {
        method: "POST",
        headers: getHeaders(),
        body: JSON.stringify(demands),
      });

      if (checkUnauthorized(response)) return;

      if (!response.ok) {
        throw new Error("Falha ao salvar configuração");
      }

      alert("Configuração salva com sucesso!");
    } catch (error) {
      console.error("Erro ao salvar:", error);
      alert("Erro ao salvar configuração");
    } finally {
      setIsSaving(false);
    }
  }, [selectedLevel, riskLevels]);

  const handleBack = useCallback(() => {
    setSelectedLevel(null);
  }, []);

  const selectedLevelData = selectedLevel !== null
    ? RISK_LEVELS.find(l => l.level === selectedLevel)
    : null;

  const selectedLevelIndex = selectedLevel !== null
    ? riskLevels.findIndex(l => l.level === selectedLevel)
    : -1;

  // Step 1: Seleção do nível
  if (selectedLevel === null) {
    return (
      <div className="flex flex-col gap-8">
        <header>
          <h1 className="text-xl font-semibold text-[var(--color-light)] mb-2">
            Configurar níveis de risco
          </h1>
          <p className="text-sm text-[var(--color-gray)] max-w-2xl">
            Selecione um nível de risco para configurar a quantidade padrão de
            recursos recomendados. Os níveis são baseados no Fire Weather Index (FWI).
          </p>
        </header>

        <section className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {RISK_LEVELS.map((level) => {
            const levelState = riskLevels.find(l => l.level === level.level);
            const totalResources = levelState
              ? Object.values(levelState.resources).reduce((a, b) => a + b, 0)
              : 0;

            return (
              <button
                key={level.level}
                type="button"
                onClick={() => setSelectedLevel(level.level)}
                className="group relative rounded-xl bg-[var(--color-dark-secondary)] p-5 border border-[var(--color-dark-secondary)] hover:border-[var(--color-teal)] transition-all duration-200 text-left"
              >
                <div className="flex items-start justify-between mb-3">
                  <div
                    className="w-10 h-10 rounded-lg flex items-center justify-center text-white font-bold text-lg"
                    style={{ backgroundColor: level.color }}
                  >
                    {level.level}
                  </div>
                  <Icon
                    name="ChevronDownSolid"
                    className="w-5 h-5 text-[var(--color-gray)] group-hover:text-[var(--color-teal)] transition-colors -rotate-90"
                  />
                </div>

                <h3 className="text-base font-semibold text-[var(--color-light)] mb-1">
                  {level.name}
                </h3>
                <p className="text-xs text-[var(--color-gray)] mb-3">
                  {level.description}
                </p>

                <div className="flex items-center gap-2 text-xs text-[var(--color-gray)]">
                  <Icon name="Gear1Solid" className="w-3.5 h-3.5" />
                  <span>
                    {totalResources === 0
                      ? "Nenhum recurso configurado"
                      : `${totalResources} recurso${totalResources > 1 ? 's' : ''} configurado${totalResources > 1 ? 's' : ''}`
                    }
                  </span>
                </div>
              </button>
            );
          })}
        </section>
      </div>
    );
  }

  // Step 2: Configuração do nível selecionado
  return (
    <div className="flex flex-col gap-8">
      <header>
        <button
          type="button"
          onClick={handleBack}
          className="flex items-center gap-2 text-sm text-[var(--color-gray)] hover:text-[var(--color-light)] transition-colors mb-4"
        >
          <Icon name="ChevronLeftSolid" className="w-4 h-4" />
          Voltar para níveis
        </button>

        <div className="flex items-center gap-4 mb-2">
          <div
            className="w-12 h-12 rounded-lg flex items-center justify-center text-white font-bold text-xl"
            style={{ backgroundColor: selectedLevelData?.color }}
          >
            {selectedLevel}
          </div>
          <div>
            <h1 className="text-xl font-semibold text-[var(--color-light)]">
              Nível {selectedLevel} - {selectedLevelData?.name}
            </h1>
            <p className="text-sm text-[var(--color-gray)]">
              {selectedLevelData?.description}
            </p>
          </div>
        </div>
      </header>

      <section>
        <h2 className="text-sm font-medium text-[var(--color-light)] mb-4">
          Recursos recomendados para este nível
        </h2>
        <RiskLevelCard
          level={selectedLevel}
          description=""
          resources={riskLevels[selectedLevelIndex]?.resources || DEFAULT_RESOURCES}
          onResourceChange={(key, value) =>
            handleResourceChange(selectedLevelIndex, key, value)
          }
          hideHeader
        />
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
