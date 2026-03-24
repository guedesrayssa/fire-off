'use client';

import { ViewToggle } from '@/components/specific/incident/view-toggle';
import { Suspense, useEffect, useState } from 'react';
import { IncidentFilterBar } from '@/components/specific/incident/incidentfilterbar';
import { IncidentContent } from './incident-content';
import { IncidentResponseDTO } from '@/types/incident';
import { incidentService } from '@/services/incident.service';

export function IncidentPageClient() {
  const [dataBase, setDataBase] = useState<IncidentResponseDTO[]>([]);

  useEffect(() => {
    incidentService.findAll()
      .then(setDataBase)
      .catch(console.error);
  }, []);

  return (
    <main className="flex-1 p-12 lg:p-16 min-h-full flex flex-col gap-10 bg-background">
      <div className="flex justify-between items-center w-full">
        <h1 className="text-white text-4xl font-bold tracking-tight">
          Ocorrências
        </h1>
        <Suspense
          fallback={<div className="h-14.5 w-55 rounded-[14px] bg-[#202C3F]" />}
        >
          <ViewToggle />
        </Suspense>
      </div>
      <IncidentFilterBar />
      <IncidentContent data={dataBase} />
    </main>
  );
}
