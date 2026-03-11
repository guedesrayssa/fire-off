import { MapComponent, MapSearchFilters, MapFiltersProvider } from '@/components/ui/map';
import { GoogleMapsAPIProvider } from '@/contexts/map-context';
import { MapSearchProvider } from '@/contexts/map-search-context';

export default function Home() {
  return (
    <GoogleMapsAPIProvider>
      <MapFiltersProvider>
        <MapSearchProvider>
          <main className='w-4/5 min-w-2xl m-auto flex flex-col gap-12 px-8 py-12'>
            <section>
              <h2 className='text-white text-lg font-semibold'>
                Ocorrências não atendidas
              </h2>
            </section>

            <section>
              <h2 className='text-white text-lg font-semibold'>
                Ocorrências em andamento
              </h2>
            </section>

            <section className='w-full m-auto'>
              <div className='flex justify-between gap-8 pb-8'>
                <div className="bg-[#004D4D] px-6 pt-3 pb-10 rounded-t-2xl">
                  <h2 className='text-white text-lg font-semibold'>
                    Visualização
                  </h2>
                </div>

                <div className='flex-1'>
                  <MapSearchFilters />
                </div>
              </div>

              <div className='rounded-t-4xl rounded-b-2xl overflow-hidden w-full aspect-video -mt-15'>
                <MapComponent />
              </div>
            </section>
          </main>
        </MapSearchProvider>
      </MapFiltersProvider>
    </GoogleMapsAPIProvider>
  )
}