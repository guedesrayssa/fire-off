import type { Metadata } from 'next';
import { GoogleMapsAPIProvider } from '@/contexts/map-context';
import EditOccurrenceClient from './client';

export const metadata: Metadata = {
  title: 'Editando Ocorrência',
};

export default async function EditOccurrencePage({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = await params;

  return (
    <GoogleMapsAPIProvider>
      <main className="flex-1 p-12 lg:p-16 h-full flex flex-col gap-6 bg-background overflow-y-auto w-full">
        <div>
          <h1 className="text-white text-3xl font-bold tracking-tight">
            Editando Ocorrência #{id}
          </h1>
        </div>
        <EditOccurrenceClient occurrenceId={`#${id}`} />
      </main>
    </GoogleMapsAPIProvider>
  );
}
