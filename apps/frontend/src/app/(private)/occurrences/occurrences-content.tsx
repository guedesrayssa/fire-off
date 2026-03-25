'use client';

import Link from 'next/link';
import { useSearchParams } from 'next/navigation';
import { Suspense, useEffect, useState } from 'react';
import type { MockOccurrence } from '@/data';
import { IncidentStatus } from '@/types';
import { fetchOccurrences, updateOccurrenceStatusApi } from '@/services/mock-api';

interface OccurrenceCardProps {
  data: MockOccurrence;
}

function occurrenceHref(id: string): string {
  return `/occurrences/${id.replace(/^#/, '')}`;
}

function OccurrenceCard({ data }: OccurrenceCardProps) {
  return (
    <div
      draggable
      onDragStart={(event) => {
        event.dataTransfer.setData('occurrenceId', data.id);
      }}
      className="flex cursor-grab flex-col gap-5 rounded-xl border border-gray-700/50 bg-[#202C3F] p-5 transition-colors hover:border-gray-500 active:cursor-grabbing"
    >
      <div className="flex items-start justify-between">
        <div
          className={`rounded-md px-3 py-1.5 text-base font-semibold ${
            data.level === 5
              ? 'bg-red-500/20 text-red-500'
              : data.level === 3
                ? 'bg-yellow-500/20 text-yellow-500'
                : 'bg-emerald-500/20 text-emerald-500'
          }`}
        >
          Nivel {data.level}
        </div>

        <div className="flex gap-3 text-base text-gray-400">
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
              <path d="M21 11.5a8.38 8.38 0 0 1-.9 3.8 8.5 8.5 0 0 1-7.6 4.7 8.38 8.38 0 0 1-3.8-.9L3 21l1.9-5.7a8.38 8.38 0 0 1-.9-3.8 8.5 8.5 0 0 1 4.7-7.6 8.38 8.38 0 0 1 3.8-.9h.5a8.48 8.48 0 0 1 8 8v.5z" />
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
              <path d="M21.44 11.05l-9.19 9.19a6 6 0 0 1-8.49-8.49l9.19-9.19a4 4 0 0 1 5.66 5.66l-9.2 9.19a2 2 0 0 1-2.83-2.83l8.49-8.48" />
            </svg>
            <span>{data.attachmentsCount}</span>
          </div>
        </div>
      </div>

      <div className="flex flex-col gap-1">
        <div className="flex items-center justify-between text-base">
          <span className="font-bold text-gray-200">ID {data.id}</span>
          <span className="text-right text-base text-gray-400">
            Area estimada
            <br />
            {data.estimatedAreaHectares} ha
          </span>
        </div>
        <span className="text-base text-gray-300">{data.farm}</span>
      </div>

      <div className="text-base text-gray-300">
        <span className="text-gray-400">Recursos demandados:</span>
        <br />
        {Object.entries(data.resourceDemands)
          .map(([key, value]) => `${value}x ${key}`)
          .join(', ')}
      </div>

      <div className="mt-2 flex items-center justify-between">
        <Link
          href={occurrenceHref(data.id)}
          className="rounded bg-[#32445E] px-3 py-1.5 text-base text-gray-200 transition-colors hover:bg-[#3a506b]"
        >
          Visualizar
        </Link>
        <button className="cursor-pointer text-gray-400 transition-colors hover:text-white">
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
            <circle cx="12" cy="12" r="1" />
            <circle cx="19" cy="12" r="1" />
            <circle cx="5" cy="12" r="1" />
          </svg>
        </button>
      </div>
    </div>
  );
}

function InnerContent({ data: initialData }: { data: MockOccurrence[] }) {
  const searchParams = useSearchParams();
  const view = searchParams?.get('view') || 'quadro';
  const [occurrences, setOccurrences] = useState<MockOccurrence[]>(initialData);

  useEffect(() => {
    setOccurrences(initialData);
  }, [initialData]);

  const searchQuery = searchParams?.get('search')?.toLowerCase() || '';
  const filterLocation = searchParams?.get('location') || '';

  const handleDragOver = (event: React.DragEvent) => {
    event.preventDefault();
  };

  const handleDrop = async (
    event: React.DragEvent,
    status: IncidentStatus,
  ) => {
    event.preventDefault();
    const id = event.dataTransfer.getData('occurrenceId');

    if (!id) {
      return;
    }

    setOccurrences((current) =>
      current.map((occurrence) =>
        occurrence.id === id
          ? {
              ...occurrence,
              currentStatus: status,
              statusHistory: [...occurrence.statusHistory, status],
            }
          : occurrence,
      ),
    );

    try {
      await updateOccurrenceStatusApi(id, status);
      const latest = await fetchOccurrences();
      setOccurrences(latest.kanban);
    } catch (error) {
      console.error(error);
    }
  };

  const filteredData = occurrences.filter((occurrence) => {
    const matchesSearch =
      searchQuery === '' ||
      occurrence.id.toLowerCase().includes(searchQuery) ||
      occurrence.farm.toLowerCase().includes(searchQuery);
    const matchesLocation =
      filterLocation === '' || occurrence.farm === filterLocation;

    return matchesSearch && matchesLocation;
  });

  const pending = filteredData.filter(
    (occurrence) => occurrence.currentStatus === IncidentStatus.OPEN,
  );
  const inProgress = filteredData.filter(
    (occurrence) => occurrence.currentStatus === IncidentStatus.IN_PROGRESS,
  );
  const done = filteredData.filter(
    (occurrence) => occurrence.currentStatus === IncidentStatus.SOLVED,
  );

  return (
    <>
      {view === 'lista' ? (
        <div className="flex-1 w-full rounded-xl border border-gray-700/50 bg-[#1a2332] p-8">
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
                className="-m-2 flex flex-col gap-5 rounded-lg border border-transparent p-2 transition-colors hover:border-gray-700"
                onDragOver={handleDragOver}
                onDrop={(event) => handleDrop(event, section.status)}
              >
                <div className="flex items-center gap-2">
                  <h2 className="font-bold text-white">{section.title}</h2>
                  <span className="rounded bg-emerald-500/20 px-2 py-0.5 text-base font-bold text-emerald-500">
                    {section.count}
                  </span>
                </div>

                <div className="flex flex-col gap-2">
                  {section.items.map((item) => (
                    <div
                      key={item.id}
                      draggable
                      onDragStart={(event) => {
                        event.dataTransfer.setData('occurrenceId', item.id);
                      }}
                      className="flex cursor-grab items-center justify-between rounded-lg border border-transparent bg-[#202C3F] p-5 transition-colors hover:border-gray-600 active:cursor-grabbing"
                    >
                      <div className="flex items-center gap-8">
                        <div
                          className={`shrink-0 rounded-md px-3 py-1.5 text-base font-semibold ${
                            item.level === 5
                              ? 'bg-red-500/20 text-red-500'
                              : item.level === 3
                                ? 'bg-yellow-500/20 text-yellow-500'
                                : 'bg-emerald-500/20 text-emerald-500'
                          }`}
                        >
                          Nivel {item.level}
                        </div>
                        <span className="w-20 font-bold text-gray-200">
                          ID {item.id}
                        </span>
                        <span className="w-48 truncate text-gray-300">
                          {item.farm}
                        </span>
                      </div>

                      <Link
                        href={occurrenceHref(item.id)}
                        className="rounded bg-[#32445E] px-3 py-1.5 text-base text-gray-200 transition-colors hover:bg-[#3a506b]"
                      >
                        Visualizar
                      </Link>
                    </div>
                  ))}

                  {section.items.length === 0 ? (
                    <span className="text-base italic text-gray-500">
                      Nenhum item
                    </span>
                  ) : null}
                </div>
              </div>
            ))}
          </div>
        </div>
      ) : (
        <div className="flex min-h-125 w-full flex-1 gap-8 overflow-x-auto">
          <div
            className="flex min-w-95 flex-1 flex-col gap-5 rounded-xl border-2 border-transparent bg-transparent transition-colors"
            onDragOver={handleDragOver}
            onDrop={(event) => handleDrop(event, IncidentStatus.OPEN)}
          >
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <h2 className="text-xl font-bold text-white">Pendentes</h2>
                <span className="rounded bg-emerald-500/20 px-2 py-0.5 text-base font-bold text-emerald-500">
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
                <circle cx="12" cy="12" r="1" />
                <circle cx="19" cy="12" r="1" />
                <circle cx="5" cy="12" r="1" />
              </svg>
            </div>

            {pending.map((item) => (
              <OccurrenceCard key={item.id} data={item} />
            ))}

            <div className="flex min-h-25 flex-1 flex-col items-center justify-center rounded-lg border border-dashed border-gray-700/50 text-sm text-gray-500">
              Arraste aqui
            </div>
          </div>

          <div
            className="flex min-w-95 flex-1 flex-col gap-5 rounded-xl border-2 border-transparent bg-transparent transition-colors"
            onDragOver={handleDragOver}
            onDrop={(event) => handleDrop(event, IncidentStatus.IN_PROGRESS)}
          >
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <h2 className="text-xl font-bold text-white">Em andamento</h2>
                <span className="rounded bg-emerald-500/20 px-2 py-0.5 text-base font-bold text-emerald-500">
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
                <circle cx="12" cy="12" r="1" />
                <circle cx="19" cy="12" r="1" />
                <circle cx="5" cy="12" r="1" />
              </svg>
            </div>

            {inProgress.map((item) => (
              <OccurrenceCard key={item.id} data={item} />
            ))}

            <div className="flex min-h-25 flex-1 flex-col items-center justify-center rounded-lg border border-dashed border-gray-700/50 text-sm text-gray-500">
              Arraste aqui
            </div>
          </div>

          <div
            className="flex min-w-95 flex-1 flex-col gap-5 rounded-xl border-2 border-transparent bg-transparent transition-colors"
            onDragOver={handleDragOver}
            onDrop={(event) => handleDrop(event, IncidentStatus.SOLVED)}
          >
            <div className="flex items-center justify-between">
              <div className="flex items-center gap-2">
                <h2 className="text-xl font-bold text-white">Finalizadas</h2>
                <span className="rounded bg-emerald-500/20 px-2 py-0.5 text-base font-bold text-emerald-500">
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
                <circle cx="12" cy="12" r="1" />
                <circle cx="19" cy="12" r="1" />
                <circle cx="5" cy="12" r="1" />
              </svg>
            </div>

            {done.map((item) => (
              <OccurrenceCard key={item.id} data={item} />
            ))}

            <div className="flex min-h-25 flex-1 flex-col items-center justify-center rounded-lg border border-dashed border-gray-700/50 text-sm text-gray-500">
              Arraste aqui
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
        <div className="flex flex-1 items-center justify-center text-gray-400">
          Carregando quadro...
        </div>
      }
    >
      <InnerContent {...props} />
    </Suspense>
  );
}
