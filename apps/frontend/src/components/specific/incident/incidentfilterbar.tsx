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

  const [selectedSeverity, setSelectedSeverity] = useState(
    searchParams?.get("severity") || "",
  );
  const [selectedRegion, setSelectedRegion] = useState(
    searchParams?.get("region") || "",
  );
  const [searchTerm, setSearchTerm] = useState(
    searchParams?.get('search') || '',
  );

  useEffect(() => {
    const currentQuery = searchParams?.toString() || '';
    const params = new URLSearchParams(currentQuery);

    if (selectedSeverity) params.set("severity", selectedSeverity);
    else params.delete("severity");

    if (selectedRegion) params.set("region", selectedRegion);
    else params.delete("region");

    if (searchTerm) params.set('search', searchTerm);
    else params.delete('search');

    const newQuery = params.toString();

    if (newQuery !== currentQuery) {
      router.replace(`${pathname}?${newQuery}`, { scroll: false });
    }
  }, [
    selectedSeverity,
    selectedRegion,
    searchTerm,
    pathname,
    router,
    searchParams,
  ]);

  return (
    <div className="flex flex-col gap-3.5">
      <div className="mb-0.5 flex flex-col gap-1.5 xl:flex-row xl:items-end xl:justify-between">
        <div>
          <h2
            className="dashboard-section-title"
            style={{ letterSpacing: "-0.02em" }}
          >
            Filtros
          </h2>
        </div>

        <div className="flex items-center gap-2.5 self-start xl:self-auto">
          <button
            type="button"
            onClick={() => {
              setSearchTerm("");
              setSelectedSeverity("");
              setSelectedRegion("");
            }}
            className="inline-flex h-10 items-center justify-center rounded-xl border border-white/12 bg-white/3 px-3 text-[0.84rem] font-semibold text-white/80 transition-colors hover:border-[#53b7ff]/24 hover:bg-white/8 hover:text-white"
          >
            Limpar filtros
          </button>
          <Link
            href="/incidents/new"
            className="inline-flex h-10 items-center justify-center rounded-xl bg-[#3AFF8F] px-4 text-[0.84rem] font-semibold text-[#0d1c16]! transition-colors hover:bg-[#5cffaa] hover:text-[#0d1c16]!"
          >
            Nova ocorrência
          </Link>
        </div>
      </div>

      <div className="grid grid-cols-1 gap-3 xl:grid-cols-12">
        <div className="relative xl:col-span-5">
          <div className="pointer-events-none absolute inset-y-0 left-3 flex items-center text-white/45">
            <Icon name="Search1Outlined" size={18} />
          </div>
          <input
            type="text"
            placeholder="Buscar ID ou Fazenda"
            value={searchTerm}
            onChange={(e) => setSearchTerm(e.target.value)}
            className="w-full bg-[#202C3F] border border-gray-700/50 rounded-3xl py-3 pl-12 pr-6 text-base text-gray-300 placeholder-gray-300 focus:outline-none focus:border-emerald-500/50 focus:ring-1 focus:ring-emerald-500/50"
          />
        </div>

        <div className="grid grid-cols-1 gap-3 sm:grid-cols-2 xl:col-span-7">
          <div className="relative">
            <select
              value={selectedSeverity}
              onChange={(event) => setSelectedSeverity(event.target.value)}
              className="h-10 w-full appearance-none rounded-xl border border-white/10 bg-[#182334] px-3 pr-9 text-[0.84rem] text-white/90 transition-all duration-200 focus:border-[#3AFF8F]/30 focus:outline-none"
            >
              <option value="">Severidade</option>
              <option value="baixa">Baixa (1-2)</option>
              <option value="media">Média (3)</option>
              <option value="alta">Alta (4)</option>
              <option value="critica">Crítica (5+)</option>
            </select>
            <span className="pointer-events-none absolute inset-y-0 right-3 flex items-center text-white/60">
              <Icon name="ChevronDownSolid" size={14} />
            </span>
          </div>

          <div className="relative">
            <select
              value={selectedRegion}
              onChange={(event) => setSelectedRegion(event.target.value)}
              className="h-10 w-full appearance-none rounded-xl border border-white/10 bg-[#182334] px-3 pr-9 text-[0.84rem] text-white/90 transition-all duration-200 focus:border-[#3AFF8F]/30 focus:outline-none"
            >
              <option value="">Região</option>
              <option value="norte">Norte</option>
              <option value="nordeste">Nordeste</option>
              <option value="centro-oeste">Centro-Oeste</option>
              <option value="sudeste">Sudeste</option>
              <option value="sul">Sul</option>
            </select>
            <span className="pointer-events-none absolute inset-y-0 right-3 flex items-center text-white/60">
              <Icon name="ChevronDownSolid" size={14} />
            </span>
          </div>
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
