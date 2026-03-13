import { GeoPoint } from './geo';
import { IncidentStatus, ReportSource, ResourceType } from './enums';
import { Farm } from './organization';
import { Resource } from './resource';

export interface FireReport {
  id: string;
  source: ReportSource;
  reportedLocation: GeoPoint;
  reportedAt: string;
  verified: boolean;
  incidentId?: number;
  notes?: string;
}

export interface Incident {
  id: number;
  farm: Farm;
  centerLocation: GeoPoint;
  currentStatus: IncidentStatus;
  level: number;
  riskFactor: number;
  estimatedAreaHectares?: number;
  createdAt: string;
  solvedAt?: string;
  reports?: FireReport[];
  resourceDemands?: Record<ResourceType, number>;
  allocatedResources?: Resource[];
}
