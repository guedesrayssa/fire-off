import { Suspense } from 'react';
import { IncidentPageClient } from './incident-page-client';

export const metadata = {
  title: 'Ocorrências',
};

export default function Incidents() {
  return (
    <Suspense
      fallback={
        <div className="flex-1 flex items-center justify-center text-gray-400">
          Carregando...
        </div>
      }
    >
      <IncidentPageClient />
    </Suspense>
  );
}
