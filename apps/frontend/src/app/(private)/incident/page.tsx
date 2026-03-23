import { Metadata } from 'next';
import { Suspense } from 'react';
import { IncidentPageClient } from './incident-page-client';
import { incidentService } from '@/services/incident.service';

export const metadata: Metadata = {
  title: 'Ocorrências',
};

export default async function Ocorrencias() {
  const data = await incidentService.findAllActive();
  return (
    <Suspense
      fallback={
        <div className="flex-1 flex items-center justify-center text-gray-400">
          Carregando...
        </div>
      }
    >
      <IncidentPageClient dataBase={data} />
    </Suspense>
  );
}
