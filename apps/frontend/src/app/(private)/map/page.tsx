'use client';

import { MapFilters, MapFiltersProvider, MapProvider } from '@/components/ui/map';

export default function Map() {
  return (
    <MapFiltersProvider>
      <main className="flex flex-col h-[calc(100vh-5rem)] overflow-hidden p-8 gap-8">
        <div className="bg-dark-secondary p-4 rounded-2xl shrink-0">
          <h2 className='font-bold text-lg'>Filtros de cima</h2>
        </div>

        <div className="flex flex-1 gap-6 overflow-hidden min-h-0">
          <MapFilters />

          <div className="flex-1 rounded-2xl overflow-hidden">
            <MapProvider />
          </div>
        </div>
      </main>
    </MapFiltersProvider>
  )
}