'use client';

import Image from 'next/image';
import { useMapFilters } from './map-filters-context';

export function MapMarkerFilters() {
  const { filters, updateFilter, updateBaseSubfilter } = useMapFilters();

  return (
    <div className="w-80 bg-dark-secondary p-4 rounded-2xl overflow-y-auto flex flex-col gap-6">
      {/* Seção de Filtros */}
      <div>
        <h3 className="font-bold text-xl mb-4">Camadas</h3>

        <div className="flex flex-col gap-3">
          {/* Focos */}
          <label className="flex items-center gap-2 cursor-pointer">
            <input 
              type="checkbox" 
              checked={filters.focos}
              onChange={(e) => updateFilter('focos', e.target.checked)}
              className="w-5 h-5 accent-green-500" 
            />
            <span>Focos</span>
          </label>

          {/* Recursos disponíveis */}
          <label className="flex items-center gap-2 cursor-pointer">
            <input 
              type="checkbox" 
              checked={filters.recursosDisponiveis}
              onChange={(e) => updateFilter('recursosDisponiveis', e.target.checked)}
              className="w-5 h-5 accent-green-500" 
            />
            <span>Recursos disponíveis</span>
          </label>

          {/* Recursos em uso */}
          <label className="flex items-center gap-2 cursor-pointer">
            <input 
              type="checkbox" 
              checked={filters.recursosEmUso}
              onChange={(e) => updateFilter('recursosEmUso', e.target.checked)}
              className="w-5 h-5 accent-green-500" 
            />
            <span>Recursos em uso</span>
          </label>

          {/* Bases */}
          <div className="flex flex-col gap-2">
            <label className="flex items-center gap-2 cursor-pointer">
              <input 
                type="checkbox" 
                checked={filters.bases}
                onChange={(e) => updateFilter('bases', e.target.checked)}
                className="w-5 h-5 accent-green-500" 
              />
              <span>Bases</span>
            </label>
            
            {/* Sub-itens de Bases */}
            <div className="ml-7 flex flex-col gap-2">
              <label className="flex items-center gap-2 cursor-pointer">
                <input 
                  type="checkbox" 
                  checked={filters.basesSubfilters.avioes}
                  onChange={(e) => updateBaseSubfilter('avioes', e.target.checked)}
                  className="w-4 h-4 accent-green-500" 
                />
                <span className="text-sm">Aviões</span>
              </label>
              <label className="flex items-center gap-2 cursor-pointer">
                <input 
                  type="checkbox" 
                  checked={filters.basesSubfilters.helicopteros}
                  onChange={(e) => updateBaseSubfilter('helicopteros', e.target.checked)}
                  className="w-4 h-4 accent-green-500" 
                />
                <span className="text-sm">Helicópteros</span>
              </label>
              <label className="flex items-center gap-2 cursor-pointer">
                <input 
                  type="checkbox" 
                  checked={filters.basesSubfilters.caminhoes}
                  onChange={(e) => updateBaseSubfilter('caminhoes', e.target.checked)}
                  className="w-4 h-4 accent-green-500" 
                />
                <span className="text-sm">Caminhões</span>
              </label>
              <label className="flex items-center gap-2 cursor-pointer">
                <input 
                  type="checkbox" 
                  checked={filters.basesSubfilters.quatroXQuatro}
                  onChange={(e) => updateBaseSubfilter('quatroXQuatro', e.target.checked)}
                  className="w-4 h-4 accent-green-500" 
                />
                <span className="text-sm">4x4</span>
              </label>
            </div>
          </div>

          {/* Fazendas */}
          <label className="flex items-center gap-2 cursor-pointer">
            <input 
              type="checkbox" 
              checked={filters.fazendas}
              onChange={(e) => updateFilter('fazendas', e.target.checked)}
              className="w-5 h-5 accent-green-500" 
            />
            <span>Fazendas</span>
          </label>

          {/* UPs */}
          <label className="flex items-center gap-2 cursor-pointer">
            <input 
              type="checkbox" 
              checked={filters.ups}
              onChange={(e) => updateFilter('ups', e.target.checked)}
              className="w-5 h-5 accent-green-500" 
            />
            <span>UPs</span>
          </label>
        </div>
      </div>

      {/* Seção de Legenda */}
      <div className="border-t border-gray-700 pt-4">
        <div className="flex flex-col gap-3">
          {/* Bases */}
          <div className="flex items-center gap-3">
            <Image 
              src="/map-elements/markers/base.svg" 
              alt="Base" 
              width={32}
              height={32}
            />
            <span>Bases</span>
          </div>

          {/* Foco nível 5 */}
          <div className="flex items-center gap-3">
            <Image 
              src="/map-elements/markers/fire-level-05.svg" 
              alt="Foco nível 5" 
              width={32}
              height={32}
            />
            <span>Foco nível 5</span>
          </div>

          {/* Foco nível 4 */}
          <div className="flex items-center gap-3">
            <Image 
              src="/map-elements/markers/fire-level-04.svg" 
              alt="Foco nível 4" 
              width={32}
              height={32}
            />
            <span>Foco nível 4</span>
          </div>

          {/* Foco nível 3 */}
          <div className="flex items-center gap-3">
            <Image 
              src="/map-elements/markers/fire-level-03.svg" 
              alt="Foco nível 3" 
              width={32}
              height={32}
            />
            <span>Foco nível 3</span>
          </div>

          {/* Foco nível 2 */}
          <div className="flex items-center gap-3">
            <Image 
              src="/map-elements/markers/fire-level-02.svg" 
              alt="Foco nível 2" 
              width={32}
              height={32}
            />
            <span>Foco nível 2</span>
          </div>

          {/* Foco nível 1 */}
          <div className="flex items-center gap-3">
            <Image 
              src="/map-elements/markers/fire-level-01.svg" 
              alt="Foco nível 1" 
              width={32}
              height={32}
            />
            <span>Foco nível 1</span>
          </div>
        </div>
      </div>
    </div>
  );
}
