'use client';

import { RecursoItem } from './RecursoItem';
import type { IconName } from '@/components/ui/icon';

export type RecursoKey = 'aviao' | 'helicoptero' | 'caminhao_pipa' | 'veiculo_4x2' | 'veiculo_multiuso' | 'veiculo_4x4';

export interface RecursosConfig {
  aviao: number;
  helicoptero: number;
  caminhao_pipa: number;
  veiculo_4x2: number;
  veiculo_multiuso: number;
  veiculo_4x4: number;
}

const RECURSOS_CONFIG: { key: RecursoKey; name: string; icon: IconName }[] = [
  { key: 'aviao', name: 'Avião', icon: 'Aeroplane1Solid' },
  { key: 'helicoptero', name: 'Helicóptero', icon: 'Helicopter2Solid' },
  { key: 'caminhao_pipa', name: 'Caminhão pipa', icon: 'TruckDelivery1Solid' },
  { key: 'veiculo_4x2', name: 'Veículo 4x2', icon: 'Car2Solid' },
  { key: 'veiculo_multiuso', name: 'Veículo multiuso', icon: 'Car6Solid' },
  { key: 'veiculo_4x4', name: 'Veículo 4x4', icon: 'Car4Solid' },
];

interface NivelRiscoCardProps {
  nivel: number;
  descricao: string;
  recursos: RecursosConfig;
  onRecursoChange: (recursoKey: RecursoKey, value: number) => void;
}

export function NivelRiscoCard({ nivel, descricao, recursos, onRecursoChange }: NivelRiscoCardProps) {
  return (
    <article className="rounded-xl bg-[var(--color-dark-secondary)] p-6 border border-[var(--color-dark-secondary)]">
      <header className="mb-5">
        <h3 className="text-lg font-semibold text-[var(--color-light)] mb-1">
          Nível {nivel}
        </h3>
        <p className="text-sm text-[var(--color-gray)]">
          {descricao}
        </p>
      </header>

      <div className="flex flex-col gap-3">
        {RECURSOS_CONFIG.map(({ key, name, icon }) => (
          <RecursoItem
            key={key}
            name={name}
            icon={icon}
            value={recursos[key]}
            onIncrement={() => onRecursoChange(key, recursos[key] + 1)}
            onDecrement={() => onRecursoChange(key, Math.max(0, recursos[key] - 1))}
          />
        ))}
      </div>
    </article>
  );
}
