import { JSX } from "react"
import {ResourceStatus} from "./types"

export const statusBadge: Record<ResourceStatus, JSX.Element> = {
    IN_USE: (
        <span className="text-[#3d9eff] before:content-['●'] before:mr-1 before:text-[10px] before:relative before:bottom-0.5 "> Em Uso </span>),
    AVAILABLE: (
        <span className="text-[#0edd76] before:content-['●'] before:mr-1 before:text-[10px] before:relative before:bottom-0.5 "> Disponível </span>),
    MAINTENANCE: (
        <span className="text-[#ff2f2f] before:content-['●'] before:mr-1 before:text-[10px] before:relative before:bottom-0.5 "> Em manutenção </span>),
}
