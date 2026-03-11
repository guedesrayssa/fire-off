'use client';

import { MapFilters, MapFiltersProvider, MapComponent, GoogleMapsAPIProvider } from '@/components/ui/map';
import { SearchAutocomplete } from '@/components/ui/search-autocomplete';
import { MapSearchProvider } from '@/contexts/map-search-context';
import { FilterInput } from '@/components/ui/filter-input';

export default function Map() {
  return (
    <GoogleMapsAPIProvider>
      <MapSearchProvider>
        <MapFiltersProvider>
          <main className="flex flex-col h-[calc(100vh-5rem)] overflow-hidden p-8 gap-8">
            <div className="p-4 rounded-2xl shrink-0">
              <div className="flex items-center gap-4 flex-wrap">
                <h2 className='font-bold text-lg'>Filtros ativos</h2>

                <SearchAutocomplete
                  bgColor="bg-dark-secondary"
                  borderRadius="rounded-2xl"
                />

                <FilterInput
                  type="select"
                  options={['Todos os locais', 'São Paulo', 'Rio de Janeiro', 'Minas Gerais']}
                  value="Todos os locais"
                  bgColor="bg-dark-secondary"
                />

                <FilterInput
                  type="select"
                  options={['Todos os locais', 'Norte', 'Sul', 'Leste', 'Oeste']}
                  value="Todos os locais"
                  bgColor="bg-dark-secondary"
                />

                <FilterInput
                  type="date"
                  value="Janeiro 2026"
                  bgColor="bg-dark-secondary"
                />
              </div>
            </div>

            <div className="flex flex-1 gap-6 overflow-hidden min-h-0">
              <MapFilters />

              <div className="flex-1 rounded-2xl overflow-hidden">
                <MapComponent />
              </div>
            </div>
          </main>
        </MapFiltersProvider>
      </MapSearchProvider>
    </GoogleMapsAPIProvider>
  )
}