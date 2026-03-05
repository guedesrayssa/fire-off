import { JSX } from "react"
import {ResourceStatus, ResourceType} from "./types"

export const statusBadges: Record<ResourceStatus, JSX.Element> = {
    IN_USE: (
        <span className="text-[#3d9eff] text-base before:content-['●'] before:mr-0.5 before:text-[15px] before:relative before:bottom-px "> Em Uso </span>),
    AVAILABLE: (
        <span className="text-[#0edd76] text-base before:content-['●'] before:mr-0.5 before:text-[15px] before:relative before:bottom-px "> Disponível </span>),
    MAINTENANCE: (
        <span className="text-[#FF5C5C] text-base before:content-['●'] before:mr-0.5 before:text-[15px] before:relative before:bottom-px "> Em manutenção </span>),
}

export const typeBadges: Record<ResourceType, JSX.Element> = {
    PLANE: (
        <span className="rounded-[5px] text-white bg-[#1E3A5F]/80 border border-[#60A5FA] px-1 py-1">Avião</span>
    ),
    HELICOPTER: (
        <span className="rounded-[5px] text-white bg-[#3F2A56]/80 border border-[#C084FC] px-1 py-1">Helicóptero</span>
    ),
    TRUCK: (
        <span className="rounded-[5px] text-white bg-[#3F3F1A]/80 border border-[#FACC15] px-1 py-1">Caminhão</span>
    ),
}
