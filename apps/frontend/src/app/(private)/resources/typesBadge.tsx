import { JSX } from "react";
import type { ResourceStatus, ResourceType } from "./types";

const basePill =
  "inline-flex items-center gap-2 rounded-full border px-2.5 py-1 text-[0.72rem] font-semibold leading-none tracking-tight";

export const statusBadges: Record<ResourceStatus, JSX.Element> = {
  DISPATCHED: (
    <span
      className={`${basePill} border-[#53b7ff]/35 bg-[#53b7ff]/12 text-[#9bddff]`}
    >
      <span className="h-1.5 w-1.5 rounded-full bg-[#53b7ff]" />
      Em uso
    </span>
  ),
  AVAILABLE: (
    <span
      className={`${basePill} border-[#3aff8f]/35 bg-[#3aff8f]/12 text-[#9afcc5]`}
    >
      <span className="h-1.5 w-1.5 rounded-full bg-[#3aff8f]" />
      Disponivel
    </span>
  ),
  MAINTENANCE: (
    <span
      className={`${basePill} border-[#ff6b6b]/35 bg-[#ff6b6b]/12 text-[#ffaaaa]`}
    >
      <span className="h-1.5 w-1.5 rounded-full bg-[#ff6b6b]" />
      Manutencao
    </span>
  ),
};

const baseType =
  "inline-flex items-center rounded-md border px-2.5 py-1 text-[0.78rem] font-semibold leading-none";

export const typeBadges: Record<ResourceType, JSX.Element> = {
  PLANE: (
    <span
      className={`${baseType} border-[#89c8ff]/35 bg-[#89c8ff]/12 text-[#b9e1ff]`}
    >
      Avião
    </span>
  ),
  HELICOPTER: (
    <span
      className={`${baseType} border-[#c8a6ff]/35 bg-[#c8a6ff]/12 text-[#dcc4ff]`}
    >
      Helicóptero
    </span>
  ),
  TRUCK: (
    <span
      className={`${baseType} border-[#f4bd73]/35 bg-[#f4bd73]/12 text-[#ffd8a5]`}
    >
      Caminhão-pipa
    </span>
  ),
  VEHICLE_4X2: (
    <span
      className={`${baseType} border-[#7dd3fc]/35 bg-[#7dd3fc]/12 text-[#bae6fd]`}
    >
      Veículo 4x2
    </span>
  ),
  VEHICLE_4X4: (
    <span
      className={`${baseType} border-[#86efac]/35 bg-[#86efac]/12 text-[#bbf7d0]`}
    >
      Veículo 4x4
    </span>
  ),
  UTILITY_VEHICLE: (
    <span
      className={`${baseType} border-[#fca5a5]/35 bg-[#fca5a5]/12 text-[#fecaca]`}
    >
      Veículo utilitário
    </span>
  ),
};
