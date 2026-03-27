import { OperationalStatus, ResourceType, type Resource } from "@/types";

export const ufs = [
  "AC", "AL", "AP", "AM", "BA", "CE", "DF", "ES", "GO", "MA",
  "MT", "MS", "MG", "PA", "PB", "PR", "PE", "PI", "RJ", "RN",
  "RS", "RO", "RR", "SC", "SP", "SE", "TO",
] as const;

export type UF = (typeof ufs)[number];

export const resourceKinds = [
  "PLANE",
  "HELICOPTER",
  "TRUCK",
  "VEHICLE_4X2",
  "VEHICLE_4X4",
  "UTILITY_VEHICLE",
] as const;
export type ResourceKind = (typeof resourceKinds)[number];

export const resourceStatuses = [
  OperationalStatus.DISPATCHED,
  OperationalStatus.AVAILABLE,
  OperationalStatus.MAINTENANCE,
] as const;

export type ResourceStatusOption = (typeof resourceStatuses)[number];

export type ManagedResourceType =
  | ResourceType.WATER_TRUCK
  | ResourceType.AIRPLANE
  | ResourceType.HELICOPTER
  | ResourceType.VEHICLE_4X2
  | ResourceType.VEHICLE_4X4
  | ResourceType.UTILITY_VEHICLE;

export type ManagedResource = Resource & {
  type: ManagedResourceType;
  status: ResourceStatusOption;
  kind: ResourceKind;
  uf: UF;
  baseName: string;
  linkedBaseId?: string;
};

export const resourceKindLabels: Record<ResourceKind, string> = {
  PLANE: "Avião",
  HELICOPTER: "Helicóptero",
  TRUCK: "Caminhão-pipa",
  VEHICLE_4X2: "Veículo 4x2",
  VEHICLE_4X4: "Veículo 4x4",
  UTILITY_VEHICLE: "Veículo utilitário",
};

export const resourceStatusLabels: Record<ResourceStatusOption, string> = {
  [OperationalStatus.DISPATCHED]: "Em uso",
  [OperationalStatus.AVAILABLE]: "Disponível",
  [OperationalStatus.MAINTENANCE]: "Em manutenção",
};

export function kindToResourceType(kind: ResourceKind): ManagedResourceType {
  if (kind === "TRUCK") {
    return ResourceType.WATER_TRUCK;
  }
  if (kind === "HELICOPTER") {
    return ResourceType.HELICOPTER;
  }
  if (kind === "VEHICLE_4X2") {
    return ResourceType.VEHICLE_4X2;
  }
  if (kind === "VEHICLE_4X4") {
    return ResourceType.VEHICLE_4X4;
  }
  if (kind === "UTILITY_VEHICLE") {
    return ResourceType.UTILITY_VEHICLE;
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
  if (type === ResourceType.VEHICLE_4X2) {
    return "VEHICLE_4X2";
  }
  if (type === ResourceType.VEHICLE_4X4) {
    return "VEHICLE_4X4";
  }
  if (type === ResourceType.UTILITY_VEHICLE) {
    return "UTILITY_VEHICLE";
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
