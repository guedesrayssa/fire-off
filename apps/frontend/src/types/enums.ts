/**
 * Status de uma ocorrência de incêndio.
 * Corresponde a IncidentStatus.java no backend.
 */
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

/**
 * Tipos de recursos de combate a incêndio.
 * Corresponde a ResourceType.java no backend.
 */
export enum ResourceType {
  BRIGADE = 'BRIGADE',
  TRUCK = 'TRUCK',
  VEHICLE_4X4 = 'VEHICLE_4X4',
  AIRCRAFT = 'AIRCRAFT',
}

export const resourceTypeDisplayNames: Record<ResourceType, string> = {
  [ResourceType.BRIGADE]: 'Brigada',
  [ResourceType.TRUCK]: 'Caminhão-Pipa',
  [ResourceType.VEHICLE_4X4]: 'Veículo 4x4',
  [ResourceType.AIRCRAFT]: 'Aeronave',
};

/**
 * Status operacional de um recurso.
 * Corresponde a OperationalStatus.java no backend.
 */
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

/**
 * Fonte de origem de um reporte de incêndio.
 * Corresponde a ReportSource.java no backend.
 */
export enum ReportSource {
  SATELLITE = 'SATELLITE',
  TOWER = 'TOWER',
  PATROL = 'PATROL',
  CITIZEN = 'CITIZEN',
  AIRCRAFT = 'AIRCRAFT',
}

export const reportSourceDisplayNames: Record<ReportSource, string> = {
  [ReportSource.SATELLITE]: 'Satélite',
  [ReportSource.TOWER]: 'Torre de Vigilância',
  [ReportSource.PATROL]: 'Patrulha',
  [ReportSource.CITIZEN]: 'Cidadão',
  [ReportSource.AIRCRAFT]: 'Vigilância Aérea',
};
