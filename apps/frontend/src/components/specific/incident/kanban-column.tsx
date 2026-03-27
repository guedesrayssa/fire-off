import { useState } from 'react';
import { IncidentStatus } from '@/types';
import { IncidentResponseDTO } from '@/types';
import { IncidentCard } from './incident-card';

interface KanbanColumnProps {
  title: string;
  count: number;
  status: IncidentStatus;
  items: IncidentResponseDTO[];
  onViewItem: (item: IncidentResponseDTO) => void;
}

export function KanbanColumn({
  title,
  count,
  status,
  items,
  onViewItem,
}: KanbanColumnProps) {
  const [activeSubTab, setActiveSubTab] = useState<'awaiting' | 'allocated'>('awaiting');

  const isInProgress = title === "Em andamento";

  const awaitingAllocation = items.filter(
    (item) => !item.allocatedResourcesCount || item.allocatedResourcesCount === 0
  );
  const withResources = items.filter(
    (item) => item.allocatedResourcesCount && item.allocatedResourcesCount > 0
  );

  const displayItems = isInProgress
    ? (activeSubTab === 'awaiting' ? awaitingAllocation : withResources)
    : items;

  return (
    <div className="flex-1 min-w-95 flex flex-col gap-5 bg-transparent rounded-xl">
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-2">
          <h2 className="text-white font-bold text-xl">{title}</h2>
          <span className="bg-emerald-500/20 text-emerald-500 px-2 py-0.5 rounded text-base font-bold">
            {count}
          </span>
        </div>
      </div>

      {isInProgress && (
        <div className="flex gap-1 bg-[#0d1520] rounded-lg p-1">
          <button
            onClick={() => setActiveSubTab('awaiting')}
            className={`flex-1 flex items-center justify-center gap-2 px-3 py-2 rounded-md text-[0.78rem] font-medium transition-all ${
              activeSubTab === 'awaiting'
                ? 'bg-[#3AFF8F]/12 text-[#73f5b4] border border-[#3AFF8F]/30'
                : 'text-white/50 hover:text-white/70'
            }`}
          >
            Aguardando alocação
            <span className={`inline-flex h-5 min-w-5 items-center justify-center rounded-full px-1.5 text-[0.68rem] font-semibold ${
              activeSubTab === 'awaiting'
                ? 'bg-[#3AFF8F]/20 text-[#73f5b4]'
                : 'bg-white/10 text-white/50'
            }`}>
              {awaitingAllocation.length}
            </span>
          </button>
          <button
            onClick={() => setActiveSubTab('allocated')}
            className={`flex-1 flex items-center justify-center gap-2 px-3 py-2 rounded-md text-[0.78rem] font-medium transition-all ${
              activeSubTab === 'allocated'
                ? 'bg-[#3AFF8F]/12 text-[#73f5b4] border border-[#3AFF8F]/30'
                : 'text-white/50 hover:text-white/70'
            }`}
          >
            Recursos alocados
            <span className={`inline-flex h-5 min-w-5 items-center justify-center rounded-full px-1.5 text-[0.68rem] font-semibold ${
              activeSubTab === 'allocated'
                ? 'bg-[#3AFF8F]/20 text-[#73f5b4]'
                : 'bg-white/10 text-white/50'
            }`}>
              {withResources.length}
            </span>
          </button>
        </div>
      )}

      <div className="flex flex-col gap-4">
        {displayItems.map((item) => (
          <IncidentCard
            key={item.id}
            data={item}
            onView={() => onViewItem(item)}
          />
        ))}
        {displayItems.length === 0 && (
          <div className="flex-1 min-h-[100px] rounded-lg border border-dashed border-gray-700/50 flex flex-col justify-center items-center text-gray-500 text-sm">
            {isInProgress
              ? (activeSubTab === 'awaiting'
                  ? 'Nenhuma ocorrência aguardando alocação'
                  : 'Nenhuma ocorrência com recursos alocados')
              : 'Nenhuma ocorrência'}
          </div>
        )}
      </div>
    </div>
  );
}
