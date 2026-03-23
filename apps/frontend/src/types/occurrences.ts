export enum ReportSource {
    SATELLITE = 'SATELLITE',
    TOWER = 'TOWER',
    PATROL = 'PATROL',
    CITIZEN = 'CITIZEN',
    AIRCRAFT = 'AIRCRAFT'
}

export interface OccurrenceRequestDTO {
  latitude: number; // <= 90 > e >= =90
  longitude: number; // >= -180 e <= 180
  sources: Array<ReportSource>;
  confirmed: boolean;
}

export interface OccurrencesResponseDTO {
  id: string;
  latitude: number;
  longitude: number;
  riskFactor: number;
  level: number;
  status: string;
  confirmed: boolean;
  productiveUnitId: number;
  createdBy: number;
  createdAt: Date;
  solvedAt: Date;
}
