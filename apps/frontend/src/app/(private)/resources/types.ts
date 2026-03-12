import type { GeoPoint } from "@/types/geo";

export const resourceTypes = ["PLANE", "HELICOPTER", "TRUCK"] as const;
export type ResourceType = (typeof resourceTypes)[number];

export const resourceStatuses = ["IN_USE", "AVAILABLE", "MAINTENANCE"] as const;
export type ResourceStatus = (typeof resourceStatuses)[number];

export const ufs = [
  "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", "MA",
  "MT", "MS", "MG", "PA", "PB", "PR", "PE", "PI", "RJ", "RN",
  "RS", "RO", "RR", "SC", "SP", "SE", "TO",
] as const;
export type UF = (typeof ufs)[number];

/**
 * @deprecated Tipo legado - use tipos adequados do @/types
 */
export type UF = "AC"|"AL"|"AP"|"AM"|"BA"|"CE"|"DF"|"ES"|"GO"|"MA"|"MT"|"MS"|"MG"|
  "PA"|"PB"|"PR"|"PE"|"PI"|"RJ"|"RN"|"RS"|"RO"|"RR"|"SC"|"SP"|"SE"|"TO";

/**
 * @deprecated Use Resource do @/types
 * Tipo legado para recursos - use o novo tipo Resource do @/types
 */
export type ResourceOld = {
  id: string;
  type: ResourceType;
  uf: UF;
  baseName: string;
  status: ResourceStatus;
  location?: GeoPoint;
  linkedBaseId?: string;
};

export const resourceTypeLabels: Record<ResourceType, string> = {
  PLANE: "Aviao",
  HELICOPTER: "Helicoptero",
  TRUCK: "Caminhao",
};

export const resourceStatusLabels: Record<ResourceStatus, string> = {
  IN_USE: "Em uso",
  AVAILABLE: "Disponivel",
  MAINTENANCE: "Em manutencao",
};
