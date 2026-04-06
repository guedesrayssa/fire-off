export enum IncidentStatus {
  OPEN = 'OPEN',
  WAITING_OPERATOR = 'WAITING_OPERATOR',
  IN_PROGRESS = 'IN_PROGRESS',
  SOLVED = 'SOLVED',
}

export const incidentStatusDisplayNames: Record<IncidentStatus, string> = {
  [IncidentStatus.OPEN]: 'Aberta',
  [IncidentStatus.WAITING_OPERATOR]: 'Aguardando Operador',
  [IncidentStatus.IN_PROGRESS]: 'Em Andamento',
  [IncidentStatus.SOLVED]: 'Resolvida',
};

export enum ResourceType {
  AIRPLANE = 'AIRPLANE',
  HELICOPTER = 'HELICOPTER',
  WATER_TRUCK = 'WATER_TRUCK',
  VEHICLE_4X2 = 'VEHICLE_4X2',
  UTILITY_VEHICLE = 'UTILITY_VEHICLE',
  VEHICLE_4X4 = 'VEHICLE_4X4',
}

export const resourceTypeDisplayNames: Record<ResourceType, string> = {
  [ResourceType.AIRPLANE]: 'Avião',
  [ResourceType.HELICOPTER]: 'Helicóptero',
  [ResourceType.WATER_TRUCK]: 'Caminhão-pipa',
  [ResourceType.VEHICLE_4X2]: 'Veículo 4x2',
  [ResourceType.UTILITY_VEHICLE]: 'Veículo utilitário',
  [ResourceType.VEHICLE_4X4]: 'Veículo 4x4',
};

export enum OperationalStatus {
  AVAILABLE = 'AVAILABLE',
  DISPATCHED = 'DISPATCHED',
  ON_SITE = 'ON_SITE',
  RETURNING = 'RETURNING',
  MAINTENANCE = 'MAINTENANCE',
  OUT_OF_SERVICE = 'OUT_OF_SERVICE',
}

export const operationalStatusDisplayNames: Record<OperationalStatus, string> = {
  [OperationalStatus.AVAILABLE]: 'Disponível',
  [OperationalStatus.DISPATCHED]: 'Despachado',
  [OperationalStatus.ON_SITE]: 'No Local',
  [OperationalStatus.RETURNING]: 'Retornando',
  [OperationalStatus.MAINTENANCE]: 'Em Manutenção',
  [OperationalStatus.OUT_OF_SERVICE]: 'Fora de Serviço',
};

export enum ReportSource {
  SATELLITE = 'SATELLITE',
  TOWER = 'TOWER',
  PATROL = 'PATROL',
  CITIZEN = 'CITIZEN',
  AIRCRAFT = 'AIRCRAFT',
  CAMERA = 'CAMERA',
}

export const reportSourceDisplayNames: Record<ReportSource, string> = {
  [ReportSource.SATELLITE]: 'Satélite',
  [ReportSource.TOWER]: 'Torre de Vigilância',
  [ReportSource.PATROL]: 'Patrulha',
  [ReportSource.CITIZEN]: 'Cidadão',
  [ReportSource.AIRCRAFT]: 'Vigilância Aérea',
  [ReportSource.CAMERA]: 'Câmera',
};

export enum UserRole {
  EXECUTIVO = 'EXECUTIVO',
  OPERADOR = 'OPERADOR',
}

export const userRoleDisplayNames: Record<UserRole, string> = {
  [UserRole.EXECUTIVO]: 'Executivo',
  [UserRole.OPERADOR]: 'Operador',
};
