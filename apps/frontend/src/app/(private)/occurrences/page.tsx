import { ViewToggle } from '@/components/specific/occurrences/view-toggle';
import { Metadata } from 'next';
import { Suspense } from 'react';
import { OccurrencesFilterBar } from '@/components/specific/ocorrencias/ocurrencesfilterbar';
import { mockKanbanOccurrences } from '@/data';
import { OccurrencesContent } from './occurrences-content';

export const metadata: Metadata = {
  title: 'Ocorrências',
};

export default function Ocorrencias() {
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
      <OccurrencesFilterBar />
      <OccurrencesContent data={mockKanbanOccurrences} />
    </main>
  );
}
