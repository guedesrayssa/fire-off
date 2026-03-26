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
      Aviao
    </span>
  ),
  HELICOPTER: (
    <span
      className={`${baseType} border-[#c8a6ff]/35 bg-[#c8a6ff]/12 text-[#dcc4ff]`}
    >
      Helicoptero
    </span>
  ),
  TRUCK: (
    <span
      className={`${baseType} border-[#f4bd73]/35 bg-[#f4bd73]/12 text-[#ffd8a5]`}
    >
      Caminhao
    </span>
  ),
};
