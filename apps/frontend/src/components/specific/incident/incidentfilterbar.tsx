'use client';

import { useState, useEffect } from 'react';
import { useRouter, useSearchParams, usePathname } from 'next/navigation';
import Link from 'next/link';
import { Filter } from '@/components/ui/filterButton/filter-arrow';
import { Calendar } from '@/components/ui/filterButton/filter-calendar';
import { Icon } from '@/components/ui/icon';
import { baseService } from '@/services/base.service';
import { productiveUnitService } from '@/services/productive-unit.service';
import { BaseStationResponseDTO, ProductiveUnitResponseDTO } from '@/types';

export function IncidentFilterBar() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const pathname = usePathname();

  const [selectedLocation, setSelectedLocation] = useState(
    searchParams?.get('location') || '',
  );
  const [selectedUnit, setSelectedUnit] = useState(
    searchParams?.get('unit') || '',
  );
  const [selectedDate, setSelectedDate] = useState<string>(
    searchParams?.get('date') || '',
  );
  const [searchTerm, setSearchTerm] = useState(
    searchParams?.get('search') || '',
  );

  const [isModalOpen, setIsModalOpen] = useState(false);
  const [locations, setLocations] = useState<BaseStationResponseDTO[]>([]);
  const [productiveUnits, setProductiveUnits] = useState<ProductiveUnitResponseDTO[]>([]);

  useEffect(() => {
    async function loadFilterData() {
      try {
        const [bases, units] = await Promise.all([
          baseService.findAll(),
          productiveUnitService.findAll(),
        ]);
        setLocations(bases);
        setProductiveUnits(units);
      } catch (err) {
        console.error('Erro ao carregar dados dos filtros:', err);
      }
    }
    loadFilterData();
  }, []);

  useEffect(() => {
    const currentQuery = searchParams?.toString() || '';
    const params = new URLSearchParams(currentQuery);

    if (selectedLocation) params.set('location', selectedLocation);
    else params.delete('location');

    if (selectedUnit) params.set('unit', selectedUnit);
    else params.delete('unit');

    if (selectedDate) params.set('date', selectedDate);
    else params.delete('date');

    if (searchTerm) params.set('search', searchTerm);
    else params.delete('search');

    const newQuery = params.toString();

    if (newQuery !== currentQuery) {
      router.replace(`${pathname}?${newQuery}`, { scroll: false });
    }
  }, [
    selectedLocation,
    selectedUnit,
    selectedDate,
    searchTerm,
    pathname,
    router,
    searchParams,
  ]);

  return (
    <>
      <div className="flex items-center gap-6 w-full">
        <div className="relative w-full max-w-lg">
          <div className="absolute left-4 top-1/2 -translate-y-1/2 text-gray-300">
            <Icon name="Search1Outlined" size={24} />
          </div>
          <input
            type="text"
            placeholder="Buscar ID ou Fazenda"
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            className="w-full bg-[#202C3F] border border-gray-700/50 rounded-3xl py-3 pl-12 pr-6 text-base text-gray-300 placeholder-gray-300 focus:outline-none focus:border-emerald-500/50 focus:ring-1 focus:ring-emerald-500/50"
          />
        </div>

        <div className="flex items-center gap-6 w-full justify-between">
          <div className="flex items-center gap-6">
            <Filter
              value={selectedLocation}
              onChange={(e) => setSelectedLocation(e.target.value)}
            >
              <option value="">Brasil (Todas as Bases)</option>
              {locations.map((loc) => (
                <option key={loc.id} value={loc.id}>
                  {loc.name}
                </option>
              ))}
            </Filter>

            <Filter
              value={selectedUnit}
              onChange={(e) => setSelectedUnit(e.target.value)}
            >
              <option value="">Todas as Unidades</option>
              {productiveUnits.map((unit) => (
                <option key={unit.id} value={unit.id}>
                  {unit.name}
                </option>
              ))}
            </Filter>

            <Calendar
              value={selectedDate}
              onChange={(e) => setSelectedDate(e.target.value)}
            />
          </div>

          <Link
            href="/incidents/new"
            className="flex items-center justify-center bg-emerald-400 text-background px-6 py-3 rounded-lg font-bold text-base hover:bg-emerald-500 transition-colors cursor-pointer shrink-0"
          >
            Nova Ocorrência
          </Link>
        </div>
      </div>

      {isModalOpen && (
        <div className="fixed inset-0 z-100 flex items-center justify-center bg-black/60 backdrop-blur-sm p-4">
          <div className="bg-[#1a2332] border border-gray-700/50 w-full max-w-xl rounded-xl shadow-2xl relative flex flex-col">
            <div className="flex justify-between items-center p-8 border-b border-gray-700/50">
              <h2 className="text-2xl font-bold text-white tracking-tight">
                Criar Nova Ocorrência
              </h2>
              <button
                onClick={() => setIsModalOpen(false)}
                className="text-gray-400 hover:text-white transition-colors cursor-pointer"
              >
                <svg
                  width="24"
                  height="24"
                  viewBox="0 0 24 24"
                  fill="none"
                  stroke="currentColor"
                  strokeWidth="2"
                >
                  <line x1="18" y1="6" x2="6" y2="18"></line>
                  <line x1="6" y1="6" x2="18" y2="18"></line>
                </svg>
              </button>
            </div>

            <div className="p-8 flex flex-col gap-6 text-base text-gray-300">
              <div className="flex flex-col gap-2">
                <label className="text-gray-400 font-semibold mb-1">
                  Fazenda
                </label>
                <select className="bg-[#202C3F] border border-gray-700 text-gray-200 rounded-lg p-3 focus:outline-none focus:border-emerald-500">
                  <option value="">Selecione uma fazenda</option>
                  {productiveUnits.map((unit) => (
                    <option key={unit.id} value={unit.id}>
                      {unit.name}
                    </option>
                  ))}
                </select>
              </div>

              <div className="flex gap-6">
                <div className="flex flex-col gap-2 w-1/2">
                  <label className="text-gray-400 font-semibold mb-1">
                    Nível de Gravidade (1-5)
                  </label>
                  <input
                    type="number"
                    min="1"
                    max="5"
                    defaultValue="1"
                    className="bg-[#202C3F] border border-gray-700 text-gray-200 rounded-lg p-3 focus:outline-none focus:border-emerald-500"
                  />
                </div>
                <div className="flex flex-col gap-2 w-1/2">
                  <label className="text-gray-400 font-semibold mb-1">
                    Área Afetada (ha)
                  </label>
                  <input
                    type="number"
                    step="0.1"
                    placeholder="Ex: 15.5"
                    className="bg-[#202C3F] border border-gray-700 text-gray-200 rounded-lg p-3 focus:outline-none focus:border-emerald-500"
                  />
                </div>
              </div>

              <div className="flex gap-6">
                <div className="flex flex-col gap-2 w-1/2">
                  <label className="text-gray-400 font-semibold mb-1">
                    Coordenada Central (Lat)
                  </label>
                  <input
                    type="text"
                    placeholder="-23.5505"
                    className="bg-[#202C3F] border border-gray-700 text-gray-200 rounded-lg p-3 focus:outline-none focus:border-emerald-500"
                  />
                </div>
                <div className="flex flex-col gap-2 w-1/2">
                  <label className="text-gray-400 font-semibold mb-1">
                    Coordenada Central (Lng)
                  </label>
                  <input
                    type="text"
                    placeholder="-46.6333"
                    className="bg-[#202C3F] border border-gray-700 text-gray-200 rounded-lg p-3 focus:outline-none focus:border-emerald-500"
                  />
                </div>
              </div>
            </div>

            <div className="p-8 pt-4 flex justify-end gap-4 border-t border-gray-700/50 mt-4">
              <button
                onClick={() => setIsModalOpen(false)}
                className="px-6 py-3 rounded-lg font-bold text-gray-300 text-base hover:text-white transition-colors cursor-pointer"
              >
                Cancelar
              </button>
              <button
                onClick={() => setIsModalOpen(false)}
                className="bg-emerald-500 hover:bg-emerald-600 text-background px-6 py-3 rounded-lg font-bold text-base transition-colors cursor-pointer"
              >
                Criar Ocorrência
              </button>
            </div>
          </div>
        </div>
      )}
    </>
  );
}
