'use client';

import { useState, useCallback } from 'react';
import { NivelRiscoCard, type RecursosConfig, type RecursoKey } from './NivelRiscoCard';

const NIVEL_DESCRICOES: Record<number, string> = {
  1: 'Foco inicial, baixa intensidade',
  2: 'Expansão moderada, demanda acompanhamento',
  3: 'Alta intensidade, múltiplos fronts',
  4: 'Situação crítica, máxima mobilização',
  5: 'Emergência extrema, todos os recursos',
};

const DEFAULT_RECURSOS: RecursosConfig = {
  aviao: 0,
  helicoptero: 0,
  caminhao_pipa: 0,
  veiculo_4x2: 0,
  veiculo_multiuso: 0,
  veiculo_4x4: 0,
};

export type NivelRiscoState = {
  nivel: number;
  recursos: RecursosConfig;
};

const createDefaultNiveis = (): NivelRiscoState[] =>
  [1, 2, 3, 4, 5].map((nivel) => ({
    nivel,
    recursos: { ...DEFAULT_RECURSOS },
  }));

export function ConfiguracaoNivelRisco() {
  const [niveisRisco, setNiveisRisco] = useState<NivelRiscoState[]>(createDefaultNiveis);

  const handleRecursoChange = useCallback(
    (nivelIndex: number, recursoKey: RecursoKey, value: number) => {
      setNiveisRisco((prev) =>
        prev.map((item, i) =>
          i === nivelIndex
            ? {
                ...item,
                recursos: {
                  ...item.recursos,
                  [recursoKey]: Math.max(0, value),
                },
              }
            : item
        )
      );
    },
    []
  );

  const handleRestaurarPadrao = useCallback(() => {
    setNiveisRisco(createDefaultNiveis());
  }, []);

  const handleSalvar = useCallback(async () => {
    // TODO: Integrar com endpoint do backend
    console.log('Salvando configurações:', niveisRisco);
    // Simulação de salvamento
    await new Promise((resolve) => setTimeout(resolve, 500));
  }, [niveisRisco]);

  return (
    <div className="flex flex-col gap-8">
      <header>
        <h1 className="text-xl font-semibold text-[var(--color-light)] mb-2">
          Modificar nível de risco
        </h1>
        <p className="text-sm text-[var(--color-gray)] max-w-2xl">
          Configure a quantidade padrão de recursos recomendados para cada nível de severidade de
          incêndio. Essas configurações serão utilizadas automaticamente quando uma ocorrência for
          classificada.
        </p>
      </header>

      <section className="flex flex-col gap-6">
        {niveisRisco.map((item, index) => (
          <NivelRiscoCard
            key={item.nivel}
            nivel={item.nivel}
            descricao={NIVEL_DESCRICOES[item.nivel]}
            recursos={item.recursos}
            onRecursoChange={(key, value) => handleRecursoChange(index, key, value)}
          />
        ))}
      </section>

      <footer className="flex gap-4 pt-4 border-t border-[var(--color-dark-secondary)]">
        <button
          type="button"
          onClick={handleRestaurarPadrao}
          className="px-5 py-2.5 rounded-lg text-sm font-medium bg-[var(--color-dark-secondary)] text-[var(--color-light)] hover:bg-[var(--color-dark-secondary)]/80 transition-colors duration-200"
        >
          Restaurar padrão
        </button>
        <button
          type="button"
          onClick={handleSalvar}
          className="px-5 py-2.5 rounded-lg text-sm font-medium bg-[var(--color-teal)] text-white hover:bg-[var(--color-teal)]/90 transition-colors duration-200"
        >
          Salvar configurações
        </button>
      </footer>
    </div>
  );
}
