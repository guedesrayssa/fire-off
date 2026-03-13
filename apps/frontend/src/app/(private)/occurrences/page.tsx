import { Metadata } from 'next';
import { OccurrencesPageClient } from './occurrences-page-client';

export const metadata: Metadata = {
  title: 'Ocorrências',
};

export default function Ocorrencias() {
  return <OccurrencesPageClient />;
}
