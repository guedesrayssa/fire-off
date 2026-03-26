'use client';

import { ResourceItem } from './resource-item';
import type { IconName } from '@/components/ui/icon';

export type ResourceKey =
  | 'airplane'
  | 'helicopter'
  | 'water_truck'
  | 'vehicle_4x2'
  | 'utility_vehicle'
  | 'vehicle_4x4';

export interface ResourcesConfig {
  airplane: number;
  helicopter: number;
  water_truck: number;
  vehicle_4x2: number;
  utility_vehicle: number;
  vehicle_4x4: number;
}

const RESOURCES_CONFIG: { key: ResourceKey; name: string; icon: IconName }[] = [
  { key: 'airplane', name: 'Avião', icon: 'Aeroplane1Solid' },
  { key: 'helicopter', name: 'Helicóptero', icon: 'Helicopter2Solid' },
  { key: 'water_truck', name: 'Caminhão-pipa', icon: 'TruckDelivery1Solid' },
  { key: 'vehicle_4x2', name: 'Veículo 4x2', icon: 'Car2Solid' },
  { key: 'utility_vehicle', name: 'Veículo utilitário', icon: 'Car6Solid' },
  { key: 'vehicle_4x4', name: 'Veículo 4x4', icon: 'Car4Solid' },
];

interface RiskLevelCardProps {
  level: number;
  description: string;
  resources: ResourcesConfig;
  onResourceChange: (resourceKey: ResourceKey, value: number) => void;
  hideHeader?: boolean;
}

export function RiskLevelCard({
  level,
  description,
  resources,
  onResourceChange,
  hideHeader = false,
}: RiskLevelCardProps) {
  return (
    <article className="rounded-xl bg-[var(--color-dark-secondary)] p-6 border border-[var(--color-dark-secondary)]">
      {!hideHeader && (
        <header className="mb-5">
          <h3 className="text-lg font-semibold text-[var(--color-light)] mb-1">
            Nível {level}
          </h3>
          <p className="text-sm text-[var(--color-gray)]">{description}</p>
        </header>
      )}

      <div className="flex flex-col gap-3">
        {RESOURCES_CONFIG.map(({ key, name, icon }) => (
          <ResourceItem
            key={key}
            name={name}
            icon={icon}
            value={resources[key]}
            onIncrement={() => onResourceChange(key, resources[key] + 1)}
            onDecrement={() =>
              onResourceChange(key, Math.max(0, resources[key] - 1))
            }
          />
        ))}
      </div>
    </article>
  );
}
