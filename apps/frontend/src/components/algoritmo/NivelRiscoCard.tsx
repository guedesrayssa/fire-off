'use client';

import { RecursoItem } from './RecursoItem';
import type { IconName } from '@/components/ui/icon';

export type ResourceKey = 'aviao' | 'helicoptero' | 'caminhao_pipa' | 'veiculo_4x2' | 'veiculo_multiuso' | 'veiculo_4x4';

export interface ResourcesConfig {
  aviao: number;
  helicoptero: number;
  caminhao_pipa: number;
  veiculo_4x2: number;
  veiculo_multiuso: number;
  veiculo_4x4: number;
}

const RESOURCES_CONFIG: { key: ResourceKey; name: string; icon: IconName }[] = [
  { key: 'aviao', name: 'Aircraft', icon: 'Aeroplane1Solid' },
  { key: 'helicoptero', name: 'Helicopter', icon: 'Helicopter2Solid' },
  { key: 'caminhao_pipa', name: 'Water truck', icon: 'TruckDelivery1Solid' },
  { key: 'veiculo_4x2', name: '4x2 vehicle', icon: 'Car2Solid' },
  { key: 'veiculo_multiuso', name: 'Utility vehicle', icon: 'Car6Solid' },
  { key: 'veiculo_4x4', name: '4x4 vehicle', icon: 'Car4Solid' },
];

interface RiskLevelCardProps {
  level: number;
  description: string;
  resources: ResourcesConfig;
  onResourceChange: (resourceKey: ResourceKey, value: number) => void;
}

export function NivelRiscoCard({ level, description, resources, onResourceChange }: RiskLevelCardProps) {
  return (
    <article className="rounded-xl bg-[var(--color-dark-secondary)] p-6 border border-[var(--color-dark-secondary)]">
      <header className="mb-5">
        <h3 className="text-lg font-semibold text-[var(--color-light)] mb-1">
          Level {level}
        </h3>
        <p className="text-sm text-[var(--color-gray)]">
          {description}
        </p>
      </header>

      <div className="flex flex-col gap-3">
        {RESOURCES_CONFIG.map(({ key, name, icon }) => (
          <RecursoItem
            key={key}
            name={name}
            icon={icon}
            value={resources[key]}
            onIncrement={() => onResourceChange(key, resources[key] + 1)}
            onDecrement={() => onResourceChange(key, Math.max(0, resources[key] - 1))}
          />
        ))}
      </div>
    </article>
  );
}
