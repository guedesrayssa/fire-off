import { Metadata } from 'next';
import { Suspense } from 'react';
import { OccurrencesPageClient } from './occurrences-page-client';
import { occurrencesService } from '@/services/occurrences.service';

export const metadata: Metadata = {
  title: 'Ocorrências',
};

export default async function Ocorrencias() {
  const data = await occurrencesService.findAllActive();
  return (
    <Suspense fallback={<div className="flex-1 flex items-center justify-center text-gray-400">Carregando...</div>}>
      <OccurrencesPageClient dataBase={data}/>
    </Suspense>
  );
}
