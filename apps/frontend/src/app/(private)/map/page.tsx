'use client';

import { MapProvider } from '@/components/ui/map';

export default function Map() {
  return (
    <main className="flex flex-col h-[calc(100vh-5rem)] overflow-hidden p-8 gap-8">
      <div className="bg-dark-secondary p-4 rounded-2xl shrink-0">
        <h2 className='font-bold text-lg'>Filtros de cima</h2>
      </div>

      <div className="flex flex-1 gap-6 overflow-hidden min-h-0">
        <div className="w-80 bg-dark-secondary p-4 rounded-2xl overflow-y-auto">
          <h3 className="font-bold text-xl mb-4">Camadas</h3>

          <div className="flex flex-col gap-3">
            <span>Filtros do lado</span>
          </div>
        </div>

        <div className="flex-1 rounded-2xl overflow-hidden">
          <MapProvider />
        </div>
      </div>
    </main>
  )
}