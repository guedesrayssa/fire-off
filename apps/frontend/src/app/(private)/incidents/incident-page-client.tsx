'use client';

import { ViewToggle } from '@/components/specific/incident/view-toggle';
import { Suspense, useEffect, useState } from 'react';
import { IncidentFilterBar } from '@/components/specific/incident/incidentfilterbar';
import { IncidentContent } from './incident-content';
import { IncidentResponseDTO } from '@/types';
import { incidentService } from '@/services/incident.service';
import { IncidentStatus } from '@/types';
import Link from 'next/link';
import { Button } from '@/components/ui/button';

export function IncidentPageClient() {
  const [dataBase, setDataBase] = useState<IncidentResponseDTO[]>([]);

  useEffect(() => {
    incidentService.findAll()
      .then(setDataBase)
      .catch(console.error);
  }, []);

  const pendingCount = dataBase.filter(
    (incident) =>
      incident.status === IncidentStatus.OPEN ||
      incident.status === IncidentStatus.WAITING_OPERATOR,
  ).length;
  const inProgressCount = dataBase.filter(
    (incident) => incident.status === IncidentStatus.IN_PROGRESS,
  ).length;
  const solvedCount = dataBase.filter(
    (incident) => incident.status === IncidentStatus.SOLVED,
  ).length;

  return (
    <main className="dashboard-shell flex flex-col gap-8 text-[0.9rem] lg:gap-10">
      <section className="dashboard-panel animate-dashboard-in overflow-hidden px-4 py-4 sm:px-5 sm:py-5">
        <div className="flex flex-col gap-5 xl:flex-row xl:items-end xl:justify-between">
          <div className="max-w-3xl">
            <h1
              className="text-[1.55rem] font-semibold text-white sm:text-[1.82rem] lg:text-[1.98rem]"
              style={{ letterSpacing: '-0.02em' }}
            >
              Ocorrências
            </h1>
          </div>

          <div className="ml-auto flex flex-wrap items-center justify-end gap-2.5 self-end">
            <Link href="/incidents/new">
              <Button
                variant="primary"
                rounded="lg"
                size="md"
                className="px-7 py-2.5 text-[0.84rem] font-semibold shadow-[0_10px_22px_rgba(58,255,143,0.12)]"
              >
                Nova ocorrência
              </Button>
            </Link>

            <Suspense
              fallback={
                <div className="h-10 w-48 rounded-xl border border-white/10 bg-[#182334]" />
              }
            >
              <ViewToggle />
            </Suspense>
          </div>
        </div>

        <div className="mt-4 grid grid-cols-1 gap-2.5 md:grid-cols-2 xl:grid-cols-4">
          <div className="dashboard-panel-soft rounded-2xl px-3.5 py-3">
            <p className="text-[0.62rem] font-semibold uppercase tracking-[0.15em] text-white/48">
              Total
            </p>
            <p className="mt-1 text-[1.22rem] font-semibold tracking-[-0.04em] text-white">
              {dataBase.length}
            </p>
          </div>

          <div className="dashboard-panel-soft rounded-2xl border-[#ffd43b]/18 px-3.5 py-3">
            <p className="text-[0.62rem] font-semibold uppercase tracking-[0.15em] text-white/48">
              Pendentes
            </p>
            <p className="mt-1 text-[1.22rem] font-semibold tracking-[-0.04em] text-[#ffe066]">
              {pendingCount}
            </p>
          </div>

          <div className="dashboard-panel-soft rounded-2xl border-[#53b7ff]/18 px-3.5 py-3">
            <p className="text-[0.62rem] font-semibold uppercase tracking-[0.15em] text-white/48">
              Em andamento
            </p>
            <p className="mt-1 text-[1.22rem] font-semibold tracking-[-0.04em] text-[#7fd1ff]">
              {inProgressCount}
            </p>
          </div>

          <div className="dashboard-panel-soft rounded-2xl border-[#3aff8f]/18 px-3.5 py-3">
            <p className="text-[0.62rem] font-semibold uppercase tracking-[0.15em] text-white/48">
              Finalizadas
            </p>
            <p className="mt-1 text-[1.22rem] font-semibold tracking-[-0.04em] text-[#73f5b4]">
              {solvedCount}
            </p>
          </div>
        </div>
      </section>

      <section className="dashboard-panel animate-dashboard-in dashboard-delay-1 px-4 py-4 sm:px-5">
        <IncidentFilterBar />
      </section>

      <section className="animate-dashboard-in dashboard-delay-2">
        <IncidentContent data={dataBase} />
      </section>
    </main>
  );
}
