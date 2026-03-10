"use client";

import { useEffect, useState } from "react";
import type { Resource } from "./types";
import {statusBadges, typeBadges} from "./typesBadge";
import { mockResources } from "./mockresources";
import { Icon } from "@/components/ui/icon";


//add aqui a funcao para dar fetch no back
async function fetchResources(): Promise<Resource[]> {
    return mockResources;
}

// contador de tipos de status
function countResourceStatus(resources: Resource[]) {
  return resources.reduce((acc, resource) => {
    if (resource.status === "IN_USE") acc.cUse++;
    if (resource.status === "AVAILABLE") acc.cAvailable++;
    if (resource.status === "MAINTENANCE") acc.cMaintenance++;
    return acc;
  }, { cUse: 0, cAvailable: 0, cMaintenance: 0 });
}

function normalize(value: string) {
  return value.toLowerCase().trim();
}

export default function ResourcesClient() {

  const [resources, setResources] = useState<Resource[]>([]);
  const [search, setSearch] = useState("");
  const [selectedUf, setSelectedUf] = useState("TODOS");
  const [selectedBase, setSelectedBase] = useState("TODAS");
  const [selectedStatus, setSelectedStatus] = useState("TODOS");
  const [selectedType, setSelectedType] = useState("TODOS");

  useEffect(() => {
    async function load() {
      const data = await fetchResources();
      setResources(data);
    }
    load();
  }, []);

  const { cUse, cAvailable, cMaintenance } = countResourceStatus(resources);

  const ufOptions = [...new Set(resources.map((resource) => resource.uf))].sort();
  const baseOptions = [...new Set(resources.map((resource) => resource.baseName))].sort((a, b) => a.localeCompare(b));
  const statusOptions = [...new Set(resources.map((resource) => resource.status))];
  const typeOptions = [...new Set(resources.map((resource) => resource.type))];

  const filteredResources = resources.filter((resource) => {
    const matchesUf = selectedUf === "TODOS" || resource.uf === selectedUf;
    const matchesBase = selectedBase === "TODAS" || resource.baseName === selectedBase;
    const matchesStatus = selectedStatus === "TODOS" || resource.status === selectedStatus;
    const matchesType = selectedType === "TODOS" || resource.type === selectedType;

    const searchValue = normalize(search);
    const rowValue = normalize([
      resource.type,
      resource.id,
      resource.uf,
      resource.baseName,
      resource.status,
    ].join(" "));

    const matchesSearch = searchValue === "" || rowValue.includes(searchValue);

    return matchesUf && matchesBase && matchesStatus && matchesType && matchesSearch;
  });

  return (

<main className="mx-auto w-full max-w-6xl px-6 py-8">
    <div className="flex flex-wrap items-center justify-between gap-4">
      <div className="flex items-center gap-14.25">
        <h1 className="text-4xl text-white font-semibold tracking-tight">Recursos</h1>
        <div className="flex flex-wrap items-center gap-6 text-sm text-white fontsize">
          <span className="rounded-[5px] text-white bg-[#1F4D7A]/80 border border-[#3498DB] shadow-[0_4px_4px_0_rgba(0,0,0,0.25)] px-0.75 py-1">
            {cUse} em uso
          </span>
          <span className="rounded-[5px] text-white bg-[#1F7A4D]/80 border border-[#2ECC71] shadow-[0_4px_4px_0_rgba(0,0,0,0.25)] px-0.75 py-1">
            {cAvailable} Disponíveis
          </span>
          <span className="rounded-[5px] text-white bg-[#AD3131]/80 border border-[#FF5C5C] shadow-[0_4px_4px_0_rgba(0,0,0,0.25)] px-0.75 py-1">
            {cMaintenance} Em manutenção
          </span>
        </div>
      </div>
    </div>

  <div className="flex items-center gap-4 w-full mt-6">
    <div className="relative w-full max-w-sm shrink-0">
      <div className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-300">
        <Icon name="Search1Outlined" size={20} />
      </div>
      <input
        type="text"
        placeholder="Buscar"
        value={search}
        onChange={(e) => setSearch(e.target.value)}
        className="w-full bg-[#202C3F] border border-gray-700/50 rounded-3xl py-2.5 pl-10 pr-4 text-sm text-gray-300 placeholder-gray-300 focus:outline-none focus:border-emerald-500/50 focus:ring-1 focus:ring-emerald-500/50"
      />
    </div>

    <div className="flex items-center gap-3 min-w-0 flex-1">
      <select
        value={selectedUf}
        onChange={(e) => setSelectedUf(e.target.value)}
        className="shrink-0 rounded-3xl bg-[#202C3F] border border-gray-700/50 px-4 py-1.5 text-sm text-gray-300 focus:outline-none focus:border-emerald-500/50 focus:ring-1 focus:ring-emerald-500/50"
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
        onChange={(e) => setSelectedBase(e.target.value)}
        className="shrink-0 rounded-3xl bg-[#202C3F] border border-gray-700/50 px-4 py-1.5 text-sm text-gray-300 focus:outline-none focus:border-emerald-500/50 focus:ring-1 focus:ring-emerald-500/50"
      >
        <option value="TODAS">Bases</option>
        {baseOptions.map((base) => (
          <option key={base} value={base}>
            {base}
          </option>
        ))}
      </select>

      <select
        value={selectedStatus}
        onChange={(e) => setSelectedStatus(e.target.value)}
        className="shrink-0 rounded-3xl bg-[#202C3F] border border-gray-700/50 px-4 py-1.5 text-sm text-gray-300 focus:outline-none focus:border-emerald-500/50 focus:ring-1 focus:ring-emerald-500/50"
      >
        <option value="TODOS">Status</option>
        {statusOptions.map((status) => (
          <option key={status} value={status}>
            {status === "IN_USE"
              ? "Em uso"
              : status === "AVAILABLE"
              ? "Disponível"
              : "Em manutenção"}
          </option>
        ))}
      </select>

      <select
        value={selectedType}
        onChange={(e) => setSelectedType(e.target.value)}
        className="shrink-0 rounded-3xl bg-[#202C3F] border border-gray-700/50 px-4 py-1.5 text-sm text-gray-300 focus:outline-none focus:border-emerald-500/50 focus:ring-1 focus:ring-emerald-500/50"
      >
        <option value="TODOS">Tipos</option>
        {typeOptions.map((type) => (
          <option key={type} value={type}>
            {type === "PLANE"
              ? "Avião"
              : type === "HELICOPTER"
              ? "Helicóptero"
              : "Caminhão"}
          </option>
        ))}
      </select>
    </div>
  </div>

  <section className="mt-6 rounded-[15px] bg-[#2A3B54] border border-white/50 shadow-[0_4px_4px_0_rgba(0,0,0,0.25)] p-6">
    <div className="grid grid-cols-[160px_160px_140px_1fr_180px] gap-4 px-2 text-xl text-white/70">
      <div>Tipo</div>
      <div>ID</div>
      <div>Estado</div>
      <div>Base</div>
      <div>Status</div>
    </div>
    <div className="mt-4 flex flex-col gap-3">
      {filteredResources.map((r) => (
        <div
          key={r.id}
          className="grid grid-cols-[160px_160px_140px_1fr_180px] items-center gap-4 rounded-[15px] border border-white/5 px-2 py-2 text-white">
          <div className="font-semibold tracking-tight">{typeBadges[r.type]}</div>
          <div>{r.id}</div>
          <div>{r.uf}</div>
          <div>{r.baseName}</div>
          <div>{statusBadges[r.status]}</div>
        </div>
      ))}
      {filteredResources.length === 0 && (
      <div className="rounded-2xl border border-white/30 px-4 py-6 text-base text-white opacity-70">
        Nenhum recurso encontrado para os filtros e busca atuais.
      </div>
      )}
    </div>
  </section>

  <div className="flex justify-center mt-6">
  <a href="/resources/new" className="rounded-lg bg-emerald-500 px-5 py-3 text-sm font-semibold text-slate-950 transition-colors hover:bg-emerald-400 inline-block">
    Novo recurso
  </a>
  </div>

</main>
  );
}
