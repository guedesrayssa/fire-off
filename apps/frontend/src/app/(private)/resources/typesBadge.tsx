import { JSX } from "react";
import type { ResourceStatus, ResourceType } from "./types";

const basePill = "inline-flex items-center gap-2 rounded-full border px-2.5 py-1 text-sm font-medium leading-none tracking-tight";

export const statusBadges: Record<ResourceStatus, JSX.Element> = {
    DISPATCHED: (
        <span className={`${basePill} border-[#3d9eff]/35 bg-[#3d9eff]/10 text-white`}>
            <span className="text-[15px] text-[#3d9eff]"> ● </span> Em uso </span> ),
    AVAILABLE: (
        <span className={`${basePill} border-[#0edd76]/35 bg-[#0edd76]/10 text-white`}>
            <span className="text-[15px] text-[#0edd76]"> ● </span> Disponível </span> ),
    MAINTENANCE: (
        <span className={`${basePill} border-[#FF5C5C]/35 bg-[#FF5C5C]/10 text-white`} >
            <span className="text-[15px] text-[#FF5C5C]"> ● </span> Em manutenção </span> ),
};

const baseType =
  "inline-flex items-center rounded-md border px-2 py-1 text-sm font-medium leading-none";

export const typeBadges: Record<ResourceType, JSX.Element> = {
    PLANE: (
        <span className={`${baseType} border-white/15 bg-white/5 text-white/90`}> Aviao </span>
    ),
    HELICOPTER: (
        <span className={`${baseType} border-white/15 bg-white/5 text-white/90`}> Helicoptero </span>
    ),
  TRUCK: (
        <span className={`${baseType} border-white/15 bg-white/5 text-white/90`}> Caminhao </span>
    ),
}
