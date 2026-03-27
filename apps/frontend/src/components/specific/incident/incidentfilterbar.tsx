"use client";

import { useState, useEffect } from "react";
import { useRouter, useSearchParams, usePathname } from "next/navigation";
import Link from "next/link";
import { Icon } from "@/components/ui/icon";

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
    searchParams?.get("search") || "",
  );

  useEffect(() => {
    const currentQuery = searchParams?.toString() || "";
    const params = new URLSearchParams(currentQuery);

    if (selectedSeverity) params.set("severity", selectedSeverity);
    else params.delete("severity");

    if (selectedRegion) params.set("region", selectedRegion);
    else params.delete("region");

    if (searchTerm) params.set("search", searchTerm);
    else params.delete("search");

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
            placeholder="Buscar por ID ou unidade"
            value={searchTerm}
            onChange={(event) => setSearchTerm(event.target.value)}
            className="h-10 w-full rounded-xl border border-white/10 bg-[#182334] pl-10 pr-3 text-[0.88rem] text-white/90 placeholder:text-white/38 transition-all duration-200 focus:border-[#3AFF8F]/30 focus:outline-none"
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
    </div>
  );
}
