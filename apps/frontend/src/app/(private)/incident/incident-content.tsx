'use client';

import { useSearchParams } from 'next/navigation';
import { useState, useEffect, Suspense } from 'react';
import { IncidentStatus } from '@/types';
import { IncidentResponseDTO } from '@/types/incident';
import { incidentService } from '@/services/incident.service';
import { KanbanColumn } from '@/components/specific/incident/kanban-column';
import { incidentDetailsModal as IncidentDetailsModal } from '@/components/specific/incident/incident-details-modal';

function InnerContent({ data: initialData }: { data: IncidentResponseDTO[] }) {
  const searchParams = useSearchParams();
  const view = searchParams?.get('view') || 'quadro';
  const [selectedItem, setSelectedItem] = useState<IncidentResponseDTO | null>(
    null,
  );
  const [incidents, setIncidents] =
    useState<IncidentResponseDTO[]>(initialData);

  useEffect(() => {
    setIncidents(initialData);
  }, [initialData]);

  const searchQuery = searchParams?.get('search')?.toLowerCase() || '';
  const filterLocation = searchParams?.get('location') || '';

  const handleDragOver = (e: React.DragEvent) => {
    e.preventDefault();
  };

  const handleDrop = async (e: React.DragEvent, status: IncidentStatus) => {
    e.preventDefault();
    const id = e.dataTransfer.getData('incidentId');
    if (id) {
      setIncidents((prev) =>
        prev.map((o) =>
          o.id === id
            ? {
                ...o,
                status: status,
                // statusHistory: [...o.statusHistory, status], -> no futuro servir como histórico de status
              }
            : o,
        ),
      );

      try {
        await incidentService.updateStatus(id, status);
        const latest = await incidentService.findAllActive();
        setIncidents(latest);
      } catch (err) {
        console.error(err);
      }
    }
  };

  const filteredData = incidents.filter((d) => {
    const matchesSearch =
      searchQuery === '' ||
      d.id.toLowerCase().includes(searchQuery) ||
      (d.productiveUnit?.name || '').toLowerCase().includes(searchQuery);

    const matchesLocation =
      filterLocation === '' || (d.productiveUnit?.id || '') === filterLocation;

    return matchesSearch && matchesLocation;
  });

  const pending = filteredData.filter((d) => d.status === IncidentStatus.OPEN);
  const inProgress = filteredData.filter(
    (d) => d.status === IncidentStatus.IN_PROGRESS,
  );
  const done = filteredData.filter((d) => d.status === IncidentStatus.SOLVED);

  return (
    <>
      {view === 'lista' ? (
        <div className="flex-1 w-full bg-[#1a2332] border border-gray-700/50 rounded-xl p-8">
          <div className="flex flex-col gap-8">
            {[
              {
                title: 'Pendentes',
                count: pending.length,
                items: pending,
                status: IncidentStatus.OPEN,
              },
              {
                title: 'Em andamento',
                count: inProgress.length,
                items: inProgress,
                status: IncidentStatus.IN_PROGRESS,
              },
              {
                title: 'Finalizadas',
                count: done.length,
                items: done,
                status: IncidentStatus.SOLVED,
              },
            ].map((section) => (
              <div
                key={section.title}
                className="flex flex-col gap-5 rounded-lg border border-transparent transition-colors hover:border-gray-700 p-2 -m-2"
                onDragOver={handleDragOver}
                onDrop={(e) => handleDrop(e, section.status)}
              >
                <div className="flex items-center gap-2">
                  <h2 className="text-white font-bold">{section.title}</h2>
                  <span className="bg-emerald-500/20 text-emerald-500 px-2 py-0.5 rounded text-base font-bold">
                    {section.count}
                  </span>
                </div>
                <div className="flex flex-col gap-2">
                  {section.items.map((item) => (
                    <div
                      key={item.id}
                      draggable
                      onDragStart={(e) => {
                        e.dataTransfer.setData('incidentId', item.id);
                      }}
                      className="bg-[#202C3F] p-5 rounded-lg flex items-center justify-between cursor-grab active:cursor-grabbing hover:border-gray-600 border border-transparent transition-colors"
                    >
                      <div className="flex items-center gap-8">
                        <div
                          className={`px-3 py-1.5 rounded-md text-base font-semibold shrink-0 ${
                            item.level === 5
                              ? 'bg-red-500/20 text-red-500'
                              : item.level === 3
                                ? 'bg-yellow-500/20 text-yellow-500'
                                : 'bg-emerald-500/20 text-emerald-500'
                          }`}
                        >
                          Nível {item.level}
                        </div>
                        <span className="font-bold text-gray-200 w-20">
                          ID {item.id.substring(0, 8)}
                        </span>
                        <span className="text-gray-300 w-48 truncate">
                          {item.productiveUnit?.name || 'Sem Unidade'}
                        </span>
                      </div>
                      <button
                        onClick={() => setSelectedItem(item)}
                        className="bg-[#32445E] hover:bg-[#3a506b] text-gray-200 text-base px-3 py-1.5 rounded transition-colors cursor-pointer"
                      >
                        Visualizar
                      </button>
                    </div>
                  ))}
                  {section.items.length === 0 && (
                    <span className="text-gray-500 text-base italic">
                      Nenhum item
                    </span>
                  )}
                </div>
              </div>
            ))}
          </div>
        </div>
      ) : (
        <div className="flex-1 w-full flex gap-8 overflow-x-auto min-h-125">
          {[
            {
              title: 'Pendentes',
              count: pending.length,
              status: IncidentStatus.OPEN,
              items: pending,
            },
            {
              title: 'Em andamento',
              count: inProgress.length,
              status: IncidentStatus.IN_PROGRESS,
              items: inProgress,
            },
            {
              title: 'Finalizadas',
              count: done.length,
              status: IncidentStatus.SOLVED,
              items: done,
            },
          ].map((col) => (
            <KanbanColumn
              key={col.title}
              title={col.title}
              count={col.count}
              status={col.status}
              items={col.items}
              onDrop={handleDrop}
              onDragOver={handleDragOver}
              onViewItem={setSelectedItem}
            />
          ))}
        </div>
      )}

      {selectedItem && (
        <IncidentDetailsModal
          item={selectedItem}
          onClose={() => setSelectedItem(null)}
          onStatusChange={(newStatus) => {
            setIncidents((prev) =>
              prev.map((o) =>
                o.id === selectedItem.id
                  ? { 
                      ...o, 
                      status: newStatus, 
                      statusHistory: [...(o.statusHistory || []), { from: o.status, to: newStatus, changedAt: new Date().toISOString() }] 
                    }
                  : o,
              ),
            );
            setSelectedItem((prev) =>
              prev ? { ...prev, status: newStatus } : null,
            );
          }}
        />
      )}
    </>
  );
}

export function IncidentContent(props: { data: IncidentResponseDTO[] }) {
  return (
    <Suspense
      fallback={
        <div className="flex-1 flex items-center justify-center text-gray-400">
          Carregando quadro...
        </div>
      }
    >
      <InnerContent {...props} />
    </Suspense>
  );
}
