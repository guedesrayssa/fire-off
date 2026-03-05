"use client";

import { useEffect, useState } from "react";

// para quem for fazer o backend ver oq eu preciso
type ResourceStatus = "IN_USE" | "AVAILABLE" | "MAINTENANCE";
type ResourceType = "PLANE" | "HELICOPTER" | "TRUCK";
type UF = "AC"|"AL"|"AP"|"AM"|"BA"|"CE"|"DF"|"ES"|"GO"|"MA"|"MT"|"MS"|"MG"|"PA"|"PB"|"PR"|"PE"|"PI"|"RJ"|"RN"|"RS"|"RO"|"RR"|"SC"|"SP"|"SE"|"TO";

type Resource = {
  id: string;
  type: ResourceType;
  uf: UF;
  baseName: string;
  status: ResourceStatus;
};

async function fetchResources(): Promise<Resource[]> {
  const response = await fetch("/api/resources");
  if (!response.ok) {
    throw new Error("Erro ao buscar recursos");
  }
  return response.json();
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

export default function ResourcesPage() {

  const [resources, setResources] = useState<Resource[]>([]);

  useEffect(() => {
    async function load() {
      const data = await fetchResources();
      setResources(data);
    }
    load();
  }, []);

  const { cUse, cAvailable, cMaintenance } = countResourceStatus(resources);

  return (
<main className="mx-auto w-full max-w-6xl px-6 py-8">
    <div className="flex flex-wrap items-center justify-between gap-4">
      <div className="flex items-center gap-14.25">
        <h1 className="text-4xl text-white font-semibold tracking-tight">Recursos</h1>
        <div className="flex flex-wrap items-center gap-6 text-sm text-white fontsize">
          <span className="rounded-[5px] text-white bg-[#1F7A4D]/80 border border-[#2ECC71] shadow-[0_4px_4px_0_rgba(0,0,0,0.25)] px-0.75 py-1">
            {cUse} em uso
          </span>
          <span className="rounded-[5px] text-white bg-[#1F4D7A]/80 border border-[#3498DB] shadow-[0_4px_4px_0_rgba(0,0,0,0.25)] px-0.75 py-1">
            {cAvailable} Disponíveis
          </span>
          <span className="rounded-[5px] text-white bg-[#AD3131]/80 border border-[#FF5C5C] shadow-[0_4px_4px_0_rgba(0,0,0,0.25)] px-0.75 py-1">
            {cMaintenance} Em manutenção
          </span>
        </div>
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
      {resources.map((r) => (
        <div
          key={r.id}
          className="grid grid-cols-[160px_160px_140px_1fr_180px] items-center gap-4 rounded-[15px] border border-white/5 px-2 py-2 text-white">
          <div className="font-semibold tracking-tight">{r.id}</div>
          <div>{r.uf}</div>
          <div>{r.baseName}</div>
          <div>{r.status}</div>
        </div>
      ))}
      {resources.length === 0 && (
      <div className="rounded-2xl border border-white/30 px-4 py-6 text-base text-white opacity-70">
        Nenhum recurso encontrado.
      </div>
      )}
    </div>
  </section>
</main>
);}
