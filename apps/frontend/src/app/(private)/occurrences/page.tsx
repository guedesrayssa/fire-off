import { Metadata } from 'next';
import { Suspense } from 'react';
import { OccurrencesPageClient } from './occurrences-page-client';

export const metadata: Metadata = {
  title: 'Ocorrências',
};

export default function Ocorrencias() {
  return (
    <Suspense fallback={<div className="flex-1 flex items-center justify-center text-gray-400">Carregando...</div>}>
      <OccurrencesPageClient />
    </Suspense>
  );
}
