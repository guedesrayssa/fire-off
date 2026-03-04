"use client";

import { useEffect, useMemo, useState } from "react";

type ResourceStatus = "IN_USE" | "AVAILABLE" | "MAINTENANCE";
type ResourceType = "PLANE" | "HELICOPTER" | "TRUCK";
type UF = "AC"|"AL"|"AP"|"AM"|"BA"|"CE"|"DF"|"ES"|"GO"|"MA"|"MT"|"MS"|"MG"|"PA"|"PB"|"PR"|"PE"|"PI"|"RJ"|"RN"|"RS"|"RO"|"RR"|"SC"|"SP"|"SE"|"TO";

type Resource = {
  id: string; // usar uuidv4
  type: ResourceType;
  uf: UF;
  baseName: string;
  status: ResourceStatus;
};

const STATUS_LABEL: Record<ResourceStatus, string> = {
  IN_USE: "Em uso",
  AVAILABLE: "Disponível",
  MAINTENANCE: "Em manutenção",
};

const TYPE_LABEL: Record<ResourceType, string> = {
  PLANE: "Avião",
  HELICOPTER: "Helicóptero",
  TRUCK: "Caminhão",
};
export default function ResourcesPage() {
  return (
    <main className="mx-auto w-full max-w-6xl px-6 py-8">
        <header className="flex flex-wrap items-center justify-between gap-4">
          <div className="flex items-center gap-4">
            <h1 className="text-4xl font-semibold tracking-tight">Recursos</h1>
            <div className="flex flex-wrap items-center gap-2 text-sm opacity-80">
              <span className="rounded-[5px] bg-[#AD3131]/81 border border-[#FF5C5C] px-3 py-1">Disponível
              </span>
              <span className="rounded-[5px] bg-[#3175AD]/81 border border-[#5CB4FF] px-3 py-1">Em manutenção
              </span>
              <span className="rounded-[5px] bg-[#8E763B]/81 border border-[#AD7731] px-3 py-1">Em uso
              </span>
            </div>
          </div>
        </header>
      </main>
      );
}
