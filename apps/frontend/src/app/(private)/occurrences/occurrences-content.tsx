'use client';

import { useSearchParams } from 'next/navigation';
import { useState, useEffect, Suspense } from 'react';
import { MockOccurrence } from '@/data';
import { IncidentStatus } from '@/types';
import { loadOccurrences, updateOccurrenceStatus } from './store'; // Deprecated import, will be removed
import { fetchOccurrences, updateOccurrenceStatusApi } from '@/services/mock-api';

interface OccurrenceCardProps {
  data: MockOccurrence;
  onView: () => void;
}

function OccurrenceCard({ data, onView }: OccurrenceCardProps) {
  return (
    <div
      draggable
      onDragStart={(e) => {
        e.dataTransfer.setData('occurrenceId', data.id);
      }}
      className="bg-[#202C3F] border border-gray-700/50 rounded-xl p-5 flex flex-col gap-5 cursor-grab active:cursor-grabbing hover:border-gray-500 transition-colors"
    >
      <div className="flex justify-between items-start">
        <div
          className={`px-3 py-1.5 rounded-md text-base font-semibold ${
            data.level === 5
              ? 'bg-red-500/20 text-red-500'
              : data.level === 3
                ? 'bg-yellow-500/20 text-yellow-500'
                : 'bg-emerald-500/20 text-emerald-500'
          }`}
        >
          Nível {data.level}
        </div>
        <div className="flex gap-3 text-gray-400 text-base">
          <div className="flex items-center gap-1">
            <svg
              width="14"
              height="14"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              strokeWidth="2"
              strokeLinecap="round"
              strokeLinejoin="round"
              className="opacity-70"
            >
              <path d="M21 11.5a8.38 8.38 0 0 1-.9 3.8 8.5 8.5 0 0 1-7.6 4.7 8.38 8.38 0 0 1-3.8-.9L3 21l1.9-5.7a8.38 8.38 0 0 1-.9-3.8 8.5 8.5 0 0 1 4.7-7.6 8.38 8.38 0 0 1 3.8-.9h.5a8.48 8.48 0 0 1 8 8v.5z"></path>
            </svg>
            <span>{data.commentsCount}</span>
          </div>
          <div className="flex items-center gap-1">
            <svg
              width="14"
              height="14"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              strokeWidth="2"
              strokeLinecap="round"
              strokeLinejoin="round"
              className="opacity-70"
            >
              <path d="M21.44 11.05l-9.19 9.19a6 6 0 0 1-8.49-8.49l9.19-9.19a4 4 0 0 1 5.66 5.66l-9.2 9.19a2 2 0 0 1-2.83-2.83l8.49-8.48"></path>
            </svg>
            <span>{data.attachmentsCount}</span>
          </div>
        </div>
      </div>

      <div className="flex flex-col gap-1">
        <div className="flex justify-between items-center text-base">
          <span className="font-bold text-gray-200">ID {data.id}</span>
          <span className="text-gray-400 text-base text-right">
            Área Estimada
            <br />
            {data.estimatedAreaHectares} ha
          </span>
        </div>
        <span className="text-gray-300 text-base">{data.farm}</span>
      </div>

      <div className="text-base text-gray-300">
        <span className="text-gray-400">Recursos demandados:</span>
        <br />
        {Object.entries(data.resourceDemands)
          .map(([key, val]) => `${val}x ${key}`)
          .join(', ')}
      </div>

      <div className="flex justify-between items-center mt-2">
        <button
          onClick={onView}
          className="bg-[#32445E] hover:bg-[#3a506b] text-gray-200 text-base px-3 py-1.5 rounded transition-colors cursor-pointer"
        >
          Visualizar
        </button>
        <button className="text-gray-400 hover:text-white transition-colors cursor-pointer">
          <svg
            width="20"
            height="20"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            strokeWidth="2"
            strokeLinecap="round"
            strokeLinejoin="round"
          >
            <circle cx="12" cy="12" r="1"></circle>
            <circle cx="19" cy="12" r="1"></circle>
            <circle cx="5" cy="12" r="1"></circle>
          </svg>
        </button>
      </div>
    </div>
  );
}

function InnerContent({ data: initialData }: { data: MockOccurrence[] }) {
  const searchParams = useSearchParams();
  const view = searchParams?.get('view') || 'quadro';
  const [selectedItem, setSelectedItem] = useState<MockOccurrence | null>(null);
  const [occurrences, setOccurrences] = useState<MockOccurrence[]>(initialData);

  useEffect(() => {
    setOccurrences(initialData);
  }, [initialData]);

  const searchQuery = searchParams?.get('search')?.toLowerCase() || '';
  const filterLocation = searchParams?.get('location') || '';

  const handleDragOver = (e: React.DragEvent) => {
    e.preventDefault();
  };

  const handleDrop = async (e: React.DragEvent, status: IncidentStatus) => {
    e.preventDefault();
    const id = e.dataTransfer.getData('occurrenceId');
    if (id) {
      setOccurrences(prev => prev.map(o => o.id === id ? { 
        ...o, 
        currentStatus: status, 
        statusHistory: [...o.statusHistory, status] 
      } : o));
      
      try {
        await updateOccurrenceStatusApi(id, status);
        const latest = await fetchOccurrences();
        setOccurrences(latest.kanban);
      } catch (err) {
        console.error(err);
      }
    }
  };

  const filteredData = occurrences.filter((d) => {
    const matchesSearch =
      searchQuery === '' ||
      d.id.toLowerCase().includes(searchQuery) ||
      d.farm.toLowerCase().includes(searchQuery);

    const matchesLocation = filterLocation === '' || d.farm === filterLocation;

    return matchesSearch && matchesLocation;
  });

  const pending = filteredData.filter(
    (d) => d.currentStatus === IncidentStatus.OPEN,
  );
  const inProgress = filteredData.filter(
    (d) => d.currentStatus === IncidentStatus.IN_PROGRESS,
  );
  const done = filteredData.filter(
    (d) => d.currentStatus === IncidentStatus.SOLVED,
  );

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
                        e.dataTransfer.setData('occurrenceId', item.id);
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
                          ID {item.id}
                        </span>
                        <span className="text-gray-300 w-48 truncate">
                          {item.farm}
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
          <div
            className="flex-1 min-w-95 flex flex-col gap-5 bg-transparent rounded-xl border-2 border-transparent transition-colors"
            onDragOver={handleDragOver}
            onDrop={(e) => handleDrop(e, IncidentStatus.OPEN)}
          >
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <h2 className="text-white font-bold text-xl">Pendentes</h2>
                <span className="bg-emerald-500/20 text-emerald-500 px-2 py-0.5 rounded text-base font-bold">
                  {pending.length}
                </span>
              </div>
              <svg
                width="20"
                height="20"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                strokeWidth="2"
                strokeLinecap="round"
                strokeLinejoin="round"
                className="text-gray-400"
              >
                <circle cx="12" cy="12" r="1"></circle>
                <circle cx="19" cy="12" r="1"></circle>
                <circle cx="5" cy="12" r="1"></circle>
              </svg>
            </div>
            {pending.map((item) => (
              <OccurrenceCard
                key={item.id}
                data={item}
                onView={() => setSelectedItem(item)}
              />
            ))}
            <div className="flex-1 min-h-[100px] rounded-lg border border-dashed border-gray-700/50 flex flex-col justify-center items-center text-gray-500 text-sm">
              Arraste aqui
            </div>
          </div>

          <div
            className="flex-1 min-w-95 flex flex-col gap-5 bg-transparent rounded-xl border-2 border-transparent transition-colors"
            onDragOver={handleDragOver}
            onDrop={(e) => handleDrop(e, IncidentStatus.IN_PROGRESS)}
          >
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <h2 className="text-white font-bold text-xl">Em andamento</h2>
                <span className="bg-emerald-500/20 text-emerald-500 px-2 py-0.5 rounded text-base font-bold">
                  {inProgress.length}
                </span>
              </div>
              <svg
                width="20"
                height="20"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                strokeWidth="2"
                strokeLinecap="round"
                strokeLinejoin="round"
                className="text-gray-400"
              >
                <circle cx="12" cy="12" r="1"></circle>
                <circle cx="19" cy="12" r="1"></circle>
                <circle cx="5" cy="12" r="1"></circle>
              </svg>
            </div>
            {inProgress.map((item) => (
              <OccurrenceCard
                key={item.id}
                data={item}
                onView={() => setSelectedItem(item)}
              />
            ))}
            <div className="flex-1 min-h-[100px] rounded-lg border border-dashed border-gray-700/50 flex flex-col justify-center items-center text-gray-500 text-sm">
              Arraste aqui
            </div>
          </div>

          <div
            className="flex-1 min-w-95 flex flex-col gap-5 bg-transparent rounded-xl border-2 border-transparent transition-colors"
            onDragOver={handleDragOver}
            onDrop={(e) => handleDrop(e, IncidentStatus.SOLVED)}
          >
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <h2 className="text-white font-bold text-xl">Finalizadas</h2>
                <span className="bg-emerald-500/20 text-emerald-500 px-2 py-0.5 rounded text-base font-bold">
                  {done.length}
                </span>
              </div>
              <svg
                width="20"
                height="20"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                strokeWidth="2"
                strokeLinecap="round"
                strokeLinejoin="round"
                className="text-gray-400"
              >
                <circle cx="12" cy="12" r="1"></circle>
                <circle cx="19" cy="12" r="1"></circle>
                <circle cx="5" cy="12" r="1"></circle>
              </svg>
            </div>
            {done.map((item) => (
              <OccurrenceCard
                key={item.id}
                data={item}
                onView={() => setSelectedItem(item)}
              />
            ))}
            <div className="flex-1 min-h-[100px] rounded-lg border border-dashed border-gray-700/50 flex flex-col justify-center items-center text-gray-500 text-sm">
              Arraste aqui
            </div>
          </div>
        </div>
      )}

      {selectedItem && (
        <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-sm p-5">
          <div className="bg-[#1a2332] border border-gray-700/50 w-full max-w-2xl rounded-xl shadow-2xl relative flex flex-col">
            <div className="flex justify-between items-center p-8 border-b border-gray-700/50">
              <h2 className="text-xl font-bold text-white tracking-tight">
                Detalhes da Ocorrência
              </h2>
              <button
                onClick={() => setSelectedItem(null)}
                className="text-gray-400 hover:text-white transition-colors cursor-pointer"
              >
                <svg
                  width="24"
                  height="24"
                  viewBox="0 0 24 24"
                  fill="none"
                  stroke="currentColor"
                  strokeWidth="2"
                >
                  <line x1="18" y1="6" x2="6" y2="18"></line>
                  <line x1="6" y1="6" x2="18" y2="18"></line>
                </svg>
              </button>
            </div>
            <div className="p-8 flex flex-col gap-5 text-base text-gray-300">
              <div className="grid grid-cols-2 gap-5">
                <div className="flex flex-col gap-1">
                  <span className="text-gray-500">ID</span>
                  <span className="font-semibold text-gray-100">
                    {selectedItem.id}
                  </span>
                </div>
                <div className="flex flex-col gap-1">
                  <span className="text-gray-500">Status</span>
                  <select
                    value={selectedItem.currentStatus}
                    onChange={(e) => {
                      const newVal = e.target.value as IncidentStatus;
                      updateOccurrenceStatus(selectedItem.id, newVal);
                      setOccurrences(loadOccurrences());
                      setSelectedItem((prev) =>
                        prev ? { ...prev, currentStatus: newVal } : null,
                      );
                    }}
                    className="bg-[#2A3850] text-[#f7f7f7] font-semibold border border-gray-600 rounded-md px-2 py-1 focus:outline-none focus:border-emerald-500 transition-colors cursor-pointer w-fit"
                  >
                    <option value={IncidentStatus.OPEN}>Pendente</option>
                    <option value={IncidentStatus.IN_PROGRESS}>Em andamento</option>
                    <option value={IncidentStatus.SOLVED}>Finalizada</option>
                  </select>
                </div>
                <div className="flex flex-col gap-1">
                  <span className="text-gray-500">Localização Central</span>
                  <span className="font-semibold text-gray-100">
                    {selectedItem.centerLocation.lat.toFixed(4)},{' '}
                    {selectedItem.centerLocation.lng.toFixed(4)}
                  </span>
                </div>
                <div className="flex flex-col gap-1">
                  <span className="text-gray-500">Fazenda</span>
                  <span className="font-semibold text-gray-100">
                    {selectedItem.farm}
                  </span>
                </div>
                <div className="flex flex-col gap-1 col-span-2">
                  <span className="text-gray-500">Área Estimada</span>
                  <span className="font-semibold text-gray-100">
                    {selectedItem.estimatedAreaHectares} ha
                  </span>
                </div>
                <div className="flex flex-col gap-1 col-span-2">
                  <span className="text-gray-500">Fator de Risco Base</span>
                  <span className="font-semibold text-gray-100">
                    {selectedItem.riskFactor}
                  </span>
                </div>
                <div className="flex flex-col gap-2 col-span-2 pt-2 border-t border-gray-700/50 mt-2">
                  <span className="text-gray-500">
                    Recursos Demandados pelo Algoritmo
                  </span>
                  <div className="flex flex-wrap gap-2">
                    {Object.entries(selectedItem.resourceDemands).map(
                      ([res, amount], i) => (
                        <span
                          key={i}
                          className="bg-[#32445E]/50 text-[#F7F7F7] px-2.5 py-1 rounded-md text-base border border-gray-600/30"
                        >
                          {amount}x {res}
                        </span>
                      ),
                    )}
                  </div>
                </div>
              </div>
            </div>
            <div className="p-8 pt-0 flex justify-end">
              <button
                onClick={() => setSelectedItem(null)}
                className="bg-emerald-500 hover:bg-emerald-600 text-background px-4 py-2 rounded-lg font-bold transition-colors cursor-pointer"
              >
                Concluir
              </button>
            </div>
          </div>
        </div>
      )}
    </>
  );
}

export function OccurrencesContent(props: { data: MockOccurrence[] }) {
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
