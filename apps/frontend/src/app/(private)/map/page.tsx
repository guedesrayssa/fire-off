import type { Metadata } from 'next';
import {
  MapMarkerFilters,
  MapFiltersProvider,
  MapComponent,
  MapSearchFilters,
} from '@/components/ui/map';
import { MapSearchProvider } from '@/contexts/map-search-context';
import { GoogleMapsAPIProvider } from '@/contexts/map-context';

export const metadata: Metadata = {
  title: 'Mapa',
};

export default function Map() {
  return (
    <GoogleMapsAPIProvider>
      <MapSearchProvider>
        <MapFiltersProvider>
          <main className="flex flex-col h-[calc(100vh-5rem)] overflow-hidden p-8 gap-8">
            <div className="flex w-full items-center gap-8">
              <h2 className="font-bold text-lg w-full">Filtros ativos</h2>

              <MapSearchFilters />
            </div>

            <div className="flex flex-1 gap-6 overflow-hidden min-h-0">
              <MapMarkerFilters />

              <div className="flex-1 rounded-2xl overflow-hidden">
                <MapComponent />
              </div>
            </div>
          </main>
        </MapFiltersProvider>
      </MapSearchProvider>
    </GoogleMapsAPIProvider>
  );
}
