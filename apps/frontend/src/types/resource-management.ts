import { OperationalStatus, ResourceType, type Resource } from "@/types";

export const ufs = [
  "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", "MA",
  "MT", "MS", "MG", "PA", "PB", "PR", "PE", "PI", "RJ", "RN",
  "RS", "RO", "RR", "SC", "SP", "SE", "TO",
] as const;

export type UF = (typeof ufs)[number];

export const resourceKinds = ["PLANE", "HELICOPTER", "TRUCK"] as const;
export type ResourceKind = (typeof resourceKinds)[number];

export const resourceStatuses = [
  OperationalStatus.DISPATCHED,
  OperationalStatus.AVAILABLE,
  OperationalStatus.MAINTENANCE,
] as const;

export type ResourceStatusOption = (typeof resourceStatuses)[number];

export type ManagedResourceType = ResourceType.WATER_TRUCK | ResourceType.AIRPLANE | ResourceType.HELICOPTER;

export type ManagedResource = Resource & {
  type: ManagedResourceType;
  status: ResourceStatusOption;
  kind: ResourceKind;
  uf: UF;
  baseName: string;
  linkedBaseId?: string;
};

export const resourceKindLabels: Record<ResourceKind, string> = {
  PLANE: "Aviao",
  HELICOPTER: "Helicoptero",
  TRUCK: "Caminhao",
};

export const resourceStatusLabels: Record<ResourceStatusOption, string> = {
  [OperationalStatus.DISPATCHED]: "Em uso",
  [OperationalStatus.AVAILABLE]: "Disponivel",
  [OperationalStatus.MAINTENANCE]: "Em manutencao",
};

export function kindToResourceType(kind: ResourceKind): ManagedResourceType {
  if (kind === "TRUCK") {
    return ResourceType.WATER_TRUCK;
  }
  if (kind === "HELICOPTER") {
    return ResourceType.HELICOPTER;
  }
  return ResourceType.AIRPLANE;
}

export function resourceTypeToKind(type: ResourceType, id: string): ResourceKind {
  if (type === ResourceType.WATER_TRUCK) {
    return "TRUCK";
  }
  if (type === ResourceType.HELICOPTER) {
    return "HELICOPTER";
  }
  return "PLANE";
}

export function isManagedResource(value: Partial<ManagedResource>): value is ManagedResource {
  return Boolean(
    value.id &&
      value.type &&
      value.kind &&
      value.uf &&
      value.baseName &&
      value.status,
  );
}
