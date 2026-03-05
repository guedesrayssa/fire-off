import { JSX } from "react"
import {ResourceStatus} from "./types"

export const statusBadges: Record<ResourceStatus, JSX.Element> = {
    IN_USE: (
        <span className="text-[#3d9eff] text-base before:content-['●'] before:mr-0.5 before:text-[15px] before:relative before:bottom-px "> Em Uso </span>),
    AVAILABLE: (
        <span className="text-[#0edd76] text-base before:content-['●'] before:mr-0.5 before:text-[15px] before:relative before:bottom-px "> Disponível </span>),
    MAINTENANCE: (
        <span className="text-[#FF5C5C] text-base before:content-['●'] before:mr-0.5 before:text-[15px] before:relative before:bottom-px "> Em manutenção </span>),
}
