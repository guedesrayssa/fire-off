import { Metadata } from 'next';
import { Suspense } from 'react';
import { incidentsPageClient } from './incidents-page-client';
import { incidentsService } from '@/services/incidents.service';

export const metadata: Metadata = {
  title: 'Ocorrências',
};

export default async function Ocorrencias() {
  const data = await incidentsService.findAllActive();
  return (
    <Suspense
      fallback={
        <div className="flex-1 flex items-center justify-center text-gray-400">
          Carregando...
        </div>
      }
    >
      <incidentsPageClient dataBase={data} />
    </Suspense>
  );
}
