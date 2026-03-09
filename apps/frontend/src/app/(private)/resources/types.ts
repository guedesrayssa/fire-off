export type ResourceStatus = "IN_USE" | "AVAILABLE" | "MAINTENANCE";
export type ResourceType = "PLANE" | "HELICOPTER" | "TRUCK";
export type UF = "AC"|"AL"|"AP"|"AM"|"BA"|"CE"|"DF"|"ES"|"GO"|"MA"|"MT"|"MS"|"MG"|
  "PA"|"PB"|"PR"|"PE"|"PI"|"RJ"|"RN"|"RS"|"RO"|"RR"|"SC"|"SP"|"SE"|"TO";

export const resourceStatuses: ResourceStatus[] = [
  "IN_USE",
  "AVAILABLE",
  "MAINTENANCE",
];

export const resourceTypes: ResourceType[] = [
  "PLANE",
  "HELICOPTER",
  "TRUCK",
];

export const resourceStatusLabels: Record<ResourceStatus, string> = {
  IN_USE: "Em uso",
  AVAILABLE: "Disponivel",
  MAINTENANCE: "Em manutencao",
};

export const resourceTypeLabels: Record<ResourceType, string> = {
  PLANE: "Aviao",
  HELICOPTER: "Helicoptero",
  TRUCK: "Caminhao",
};

export const ufs: UF[] = [
  "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", "MA", "MT", "MS", "MG",
  "PA", "PB", "PR", "PE", "PI", "RJ", "RN", "RS", "RO", "RR", "SC", "SP", "SE", "TO",
];

export type Resource = {
  id: string;
  type: ResourceType;
  uf: UF;
  baseName: string;
  status: ResourceStatus;
};
