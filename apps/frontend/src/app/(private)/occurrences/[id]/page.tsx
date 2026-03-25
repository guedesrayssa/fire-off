import type { Metadata } from 'next';
import { GoogleMapsAPIProvider } from '@/contexts/map-context';
import OccurrenceDetailClient from './client';

export const metadata: Metadata = {
  title: 'Detalhes da Ocorrencia',
};

export default async function OccurrenceDetailPage({
  params,
}: {
  params: Promise<{ id: string }>;
}) {
  const { id } = await params;

  return (
    <GoogleMapsAPIProvider>
      <OccurrenceDetailClient occurrenceId={id} />
    </GoogleMapsAPIProvider>
  );
}
