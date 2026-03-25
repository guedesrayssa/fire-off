"use client";

import { useEffect, useState, useRef } from "react";
import Link from "next/link";
import { Icon } from "@/components/ui/icon";
import { resourceService } from "@/services/resource.service";
import { baseService } from "@/services/base.service";
import { loadResources, saveResources } from "./store";
import { resourceStatusLabels, resourceTypeLabels } from "./types";
import { statusBadges, typeBadges } from "./typesBadge";
import type { ResourceOld as Resource } from "./types";
import { BaseStationResponseDTO } from "@/types";

function countResourceStatus(resources: Resource[]) {
  return resources.reduce(
    (accumulator, resource) => {
      if (resource.status === "DISPATCHED") accumulator.inUse += 1;
      if (resource.status === "AVAILABLE") accumulator.available += 1;
      if (resource.status === "MAINTENANCE") accumulator.maintenance += 1;
      return accumulator;
    },
    { inUse: 0, available: 0, maintenance: 0 },
  );
}

function normalize(value: string) {
  return value.toLowerCase().trim();
}

export default function ResourcesClient() {
  const [resources, setResources] = useState<Resource[]>([]);
  const [search, setSearch] = useState("");
  const [selectedUf, setSelectedUf] = useState("TODOS");
  const [selectedBase, setSelectedBase] = useState("TODOS");
  const [selectedStatus, setSelectedStatus] = useState("TODOS");
  const [selectedType, setSelectedType] = useState("TODOS");
  const [openMenuId, setOpenMenuId] = useState<string | null>(null);
  const menuRef = useRef<HTMLDivElement | null>(null);

  useEffect(() => {
    async function refreshResources() {
      try {
        const [realResources, bases] = await Promise.all([
          resourceService.findAll(),
          baseService.findAll()
        ]);

        const baseMap = bases.reduce((acc, b) => ({ ...acc, [b.id]: b.name }), {} as Record<string, string>);

        const legacyFormatted: Resource[] = realResources.map(r => {
          const kind = (r.type === 'AIRCRAFT' && r.name.toLowerCase().includes('heli')) ? 'HELICOPTER' : 
                       (r.type === 'AIRCRAFT' ? 'PLANE' : 'TRUCK') as any;

          return {
            id: r.id,
            name: r.name,
            kind: kind,
            type: r.type as any,
            status: r.status as any,
            uf: "SP",
            baseName: r.baseStationId ? (baseMap[r.baseStationId] || "Desconhecido") : "Sem Base",
            linkedBaseId: r.baseStationId || undefined,
            location: r.latitude ? { latitude: r.latitude, longitude: r.longitude! } : undefined
          };
        });

        saveResources(legacyFormatted);
        setResources(legacyFormatted);
      } catch (err) {
        console.error("Erro ao carregar recursos:", err);
        setResources(loadResources());
      }
    }

    refreshResources();
    window.addEventListener("focus", refreshResources);
    window.addEventListener("storage", refreshResources);

    return () => {
      window.removeEventListener("focus", refreshResources);
      window.removeEventListener("storage", refreshResources);
    };
  }, []);

  useEffect(() => {
    function handlePointerDown(event: MouseEvent) {
      if (menuRef.current && !menuRef.current.contains(event.target as Node)) {
        setOpenMenuId(null);
      }
    }

    document.addEventListener("mousedown", handlePointerDown);
    return () => document.removeEventListener("mousedown", handlePointerDown);
  }, []);

  const { inUse, available, maintenance } = countResourceStatus(resources);
  const ufOptions = [...new Set(resources.map((resource) => resource.uf))].sort();
  const baseOptions = [...new Set(resources.map((resource) => resource.baseName))].sort((a, b) =>
    a.localeCompare(b),
  );
  const statusOptions = [...new Set(resources.map((resource) => resource.status))];
  const typeOptions = [...new Set(resources.map((resource) => resource.kind))];

  const filteredResources = resources.filter((resource) => {
    const matchesUf = selectedUf === "TODOS" || resource.uf === selectedUf;
    const matchesBase = selectedBase === "TODOS" || resource.baseName === selectedBase;
    const matchesStatus = selectedStatus === "TODOS" || resource.status === selectedStatus;
    const matchesType = selectedType === "TODOS" || resource.kind === selectedType;
    const matchesSearch =
      search === "" ||
      normalize(
        [resource.kind, resource.id, resource.uf, resource.baseName, resource.status].join(" "),
      ).includes(normalize(search));

    return matchesUf && matchesBase && matchesStatus && matchesType && matchesSearch;
  });

  return (
    <main className="mx-auto w-full max-w-6xl px-6 py-8">
      <div className="mb-6 flex flex-wrap items-center justify-between gap-4">
        <div className="flex flex-col gap-4">
          <h1 className="text-4xl font-semibold tracking-tight text-white">Recursos</h1>
          <div className="flex flex-wrap items-center gap-6 text-sm text-white">
            <span className="rounded-[5px] border border-[#3498DB] bg-[#1F4D7A]/80 px-3 py-1 text-white shadow-[0_4px_4px_0_rgba(0,0,0,0.25)]">
              {inUse} em uso
            </span>
            <span className="rounded-[5px] border border-[#2ECC71] bg-[#1F7A4D]/80 px-3 py-1 text-white shadow-[0_4px_4px_0_rgba(0,0,0,0.25)]">
              {available} disponiveis
            </span>
            <span className="rounded-[5px] border border-[#FF5C5C] bg-[#AD3131]/80 px-3 py-1 text-white shadow-[0_4px_4px_0_rgba(0,0,0,0.25)]">
              {maintenance} em manutencao
            </span>
          </div>
        </div>

        <Link
          href="/resources/new"
          className="rounded-lg bg-emerald-500 px-5 py-3 text-sm font-semibold text-slate-950 transition-colors hover:bg-emerald-400"
        >
          Novo recurso
        </Link>
      </div>

      <div className="mt-6 flex flex-col gap-4 xl:flex-row xl:items-center">
        <div className="relative w-full max-w-sm shrink-0">
          <div className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-300">
            <Icon name="Search1Outlined" size={20} />
          </div>
          <input
            type="text"
            placeholder="Buscar"
            value={search}
            onChange={(event) => setSearch(event.target.value)}
            className="w-full rounded-3xl border border-gray-700/50 bg-[#202C3F] py-2.5 pl-10 pr-4 text-sm text-gray-300 placeholder-gray-300 focus:border-emerald-500/50 focus:outline-none focus:ring-1 focus:ring-emerald-500/50"
          />
        </div>

        <div className="flex min-w-0 flex-1 flex-wrap items-center gap-3">
          <select
            value={selectedUf}
            onChange={(event) => setSelectedUf(event.target.value)}
            className="shrink-0 rounded-3xl border border-gray-700/50 bg-[#202C3F] px-4 py-1.5 text-sm text-gray-300 focus:border-emerald-500/50 focus:outline-none focus:ring-1 focus:ring-emerald-500/50"
          >
            <option value="TODOS">Brasil</option>
            {ufOptions.map((uf) => (
              <option key={uf} value={uf}>
                {uf}
              </option>
            ))}
          </select>

          <select
            value={selectedBase}
            onChange={(event) => setSelectedBase(event.target.value)}
            className="shrink-0 rounded-3xl border border-gray-700/50 bg-[#202C3F] px-4 py-1.5 text-sm text-gray-300 focus:border-emerald-500/50 focus:outline-none focus:ring-1 focus:ring-emerald-500/50"
          >
            <option value="TODOS">Bases</option>
            {baseOptions.map((base) => (
              <option key={base} value={base}>
                {base}
              </option>
            ))}
          </select>

          <select
            value={selectedStatus}
            onChange={(event) => setSelectedStatus(event.target.value)}
            className="shrink-0 rounded-3xl border border-gray-700/50 bg-[#202C3F] px-4 py-1.5 text-sm text-gray-300 focus:border-emerald-500/50 focus:outline-none focus:ring-1 focus:ring-emerald-500/50"
          >
            <option value="TODOS">Status</option>
            {statusOptions.map((status) => (
              <option key={status} value={status}>
                {resourceStatusLabels[status]}
              </option>
            ))}
          </select>

          <select
            value={selectedType}
            onChange={(event) => setSelectedType(event.target.value)}
            className="shrink-0 rounded-3xl border border-gray-700/50 bg-[#202C3F] px-4 py-1.5 text-sm text-gray-300 focus:border-emerald-500/50 focus:outline-none focus:ring-1 focus:ring-emerald-500/50"
          >
            <option value="TODOS">Tipos</option>
            {typeOptions.map((type) => (
              <option key={type} value={type}>
                {resourceTypeLabels[type]}
              </option>
            ))}
          </select>
        </div>
      </div>

      <section className="mt-6 rounded-[15px] border border-white/50 bg-[#2A3B54] p-6 shadow-[0_4px_4px_0_rgba(0,0,0,0.25)]">
        <div className="overflow-x-auto">
          <div className="min-w-235">
            <div className="grid grid-cols-[160px_160px_140px_1fr_180px_72px] gap-4 px-2 text-xl text-white/70">
              <div>Tipo</div>
              <div>ID</div>
              <div>Estado</div>
              <div>Base</div>
              <div>Status</div>
              <div className="text-right">Acoes</div>
            </div>

            <div className="mt-4 flex flex-col gap-3">
              {filteredResources.map((resource) => (
                <div
                  key={resource.id}
                  className="grid grid-cols-[160px_160px_140px_1fr_180px_72px] items-center gap-4 rounded-[15px] border border-white/5 px-2 py-2 text-white"
                >
                  <div className="font-semibold tracking-tight">{typeBadges[resource.kind]}</div>
                  <div>{resource.id}</div>
                  <div>{resource.uf}</div>
                  <div>{resource.baseName}</div>
                  <div>{statusBadges[resource.status]}</div>
                  <div className="relative flex justify-end" ref={openMenuId === resource.id ? menuRef : null}>
                    <button
                      type="button"
                      aria-label={`Editar ${resource.id}`}
                      onClick={() =>
                        setOpenMenuId((currentValue) =>
                          currentValue === resource.id ? null : resource.id,
                        )
                      }
                      className="flex h-10 w-10 items-center justify-center rounded-full border border-white/10 bg-white/5 transition-colors hover:border-white/20 hover:bg-white/10"
                    >
                      <span className="flex items-center gap-1">
                        <span className="h-1.5 w-1.5 rounded-full bg-white/80" />
                        <span className="h-1.5 w-1.5 rounded-full bg-white/80" />
                        <span className="h-1.5 w-1.5 rounded-full bg-white/80" />
                      </span>
                    </button>

                    {openMenuId === resource.id && (
                      <div className="absolute right-0 top-12 z-10 min-w-40 rounded-xl border border-white/10 bg-[#182334] p-2 shadow-xl">
                        <Link
                          href={`/resources/new?edit=${encodeURIComponent(resource.id)}`}
                          className="flex items-center gap-2 rounded-lg px-3 py-2 text-sm text-white/85 transition-colors hover:bg-white/10 hover:text-white"
                          onClick={() => setOpenMenuId(null)}
                        >
                          <Icon name="PenToSquareSolid" size={16} />
                          Editar recurso
                        </Link>
                      </div>
                    )}
                  </div>
                </div>
              ))}

              {filteredResources.length === 0 && (
                <div className="rounded-2xl border border-white/30 px-4 py-6 text-base text-white opacity-70">
                  Nenhum recurso encontrado para os filtros e busca atuais.
                </div>
              )}
            </div>
          </div>
        </div>
      </section>
    </main>
  );
}
