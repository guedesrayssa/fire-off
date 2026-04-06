'use client';

import { ResourceItem } from './resource-item';
import type { IconName } from '@/components/ui/icon';

// Tipos de recursos (devem corresponder ao enum ResourceType no backend)
export type ResourceKey =
  | 'AIRPLANE'
  | 'HELICOPTER'
  | 'WATER_TRUCK'
  | 'VEHICLE_4X2'
  | 'UTILITY_VEHICLE'
  | 'VEHICLE_4X4';

export interface ResourcesConfig {
  AIRPLANE: number;
  HELICOPTER: number;
  WATER_TRUCK: number;
  VEHICLE_4X2: number;
  UTILITY_VEHICLE: number;
  VEHICLE_4X4: number;
}

const RESOURCES_CONFIG: { key: ResourceKey; name: string; icon: IconName }[] = [
  { key: 'AIRPLANE', name: 'Avião', icon: 'Aeroplane1Solid' },
  { key: 'HELICOPTER', name: 'Helicóptero', icon: 'Helicopter2Solid' },
  { key: 'WATER_TRUCK', name: 'Caminhão-pipa', icon: 'TruckDelivery1Solid' },
  { key: 'VEHICLE_4X2', name: 'Veículo 4x2', icon: 'Car2Solid' },
  { key: 'UTILITY_VEHICLE', name: 'Veículo utilitário', icon: 'Car6Solid' },
  { key: 'VEHICLE_4X4', name: 'Veículo 4x4', icon: 'Car4Solid' },
];

interface RiskLevelCardProps {
  level: number;
  description: string;
  resources: ResourcesConfig;
  onResourceChange?: (resourceKey: ResourceKey, value: number) => void;
  hideHeader?: boolean;
  readOnly?: boolean;
}

export function RiskLevelCard({
  level,
  description,
  resources,
  onResourceChange,
  hideHeader = false,
  readOnly = false,
}: RiskLevelCardProps) {
  const isReadOnly = readOnly || !onResourceChange;

  return (
    <article className={`rounded-xl bg-[var(--color-dark-secondary)] border border-[var(--color-dark-secondary)] ${isReadOnly ? 'p-4' : 'p-6'}`}>
      {!hideHeader && (
        <header className="mb-5">
          <h3 className="text-lg font-semibold text-[var(--color-light)] mb-1">
            Nível {level}
          </h3>
          <p className="text-sm text-[var(--color-gray)]">{description}</p>
        </header>
      )}

      <div className={`flex flex-col ${isReadOnly ? 'gap-1.5' : 'gap-3'}`}>
        {RESOURCES_CONFIG.map(({ key, name, icon }) => (
          <ResourceItem
            key={key}
            name={name}
            icon={icon}
            value={resources[key]}
            readOnly={isReadOnly}
            onIncrement={() => onResourceChange?.(key, resources[key] + 1)}
            onDecrement={() =>
              onResourceChange?.(key, Math.max(0, resources[key] - 1))
            }
          />
        ))}
      </div>
    </article>
  );
}
