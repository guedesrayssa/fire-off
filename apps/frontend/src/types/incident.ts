export enum ReportSource {
  SATELLITE = 'SATELLITE',
  TOWER = 'TOWER',
  PATROL = 'PATROL',
  CITIZEN = 'CITIZEN',
  AIRCRAFT = 'AIRCRAFT',
}

export interface IncidentRequestDTO {
  latitude: number;
  longitude: number;
  sources: Array<ReportSource>;
  confirmed: boolean;
}

export interface UpdateIncidentRequestDTO {
  latitude: number;
  longitude: number;
  level: number;
  confirmed: boolean;
  estimatedAreaHectares?: number;
  productiveUnitId?: string;
}

export interface ProductiveUnitView {
  id: string;
  name: string;
  code: string;
  areaHectares: number;
}

export interface StatusHistoryEntry {
  from: string;
  to: string;
  changedAt: string;
}

export interface IncidentResponseDTO {
  id: string;
  latitude: number;
  longitude: number;
  riskFactor: number;
  level: number;
  status: string;
  statusDisplayName: string;
  confirmed: boolean;
  estimatedAreaHectares?: number;
  productiveUnit: ProductiveUnitView | null;
  createdBy: string;
  createdAt: string;
  solvedAt?: string;
  statusHistory: StatusHistoryEntry[];
}
