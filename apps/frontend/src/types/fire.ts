import { GeoPoint } from './geo';
import { IncidentStatus, ReportSource, ResourceType } from './enums';
import { Farm } from './organization';
import { Resource } from './resource';

/**
 * Reporte de incêndio - notificação inicial de um potencial foco.
 * Corresponde a FireReport.java no backend.
 */
export interface FireReport {
  id: string;
  source: ReportSource;
  reportedLocation: GeoPoint;
  reportedAt: string; // ISO 8601 date string
  verified: boolean;
  incidentId?: number;
  notes?: string;
}

/**
 * Ocorrência de incêndio - agrupa múltiplos focos em um único evento.
 * Corresponde a Incident.java no backend.
 */
export interface Incident {
  id: number;
  farm: Farm;
  centerLocation: GeoPoint;
  currentStatus: IncidentStatus;
  level: number; // 1-5
  riskFactor: number;
  estimatedAreaHectares?: number;
  createdAt: string; // ISO 8601 date string
  solvedAt?: string; // ISO 8601 date string
  reports?: FireReport[];
  resourceDemands?: Record<ResourceType, number>;
  allocatedResources?: Resource[];
}
