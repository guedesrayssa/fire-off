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
        <span className="rounded-[5px] text-white bg-[#1F7A4D]/80 border border-[#2ECC71] px-0.75 py-1">
          {cUse} em uso
        </span>
        <span className="rounded-[5px] text-white bg-[#1F4D7A]/80 border border-[#3498DB] px-0.75 py-1">
          {cAvailable} Disponíveis
        </span>
        <span className="rounded-[5px] text-white bg-[#AD3131]/80 border border-[#FF5C5C] px-0.75 py-1">
          {cMaintenance} Em manutenção
        </span>
      </div>
    </div>
  </div>
</main>
  );
}
