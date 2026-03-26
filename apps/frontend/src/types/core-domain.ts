import { IncidentStatus, OperationalStatus, ReportSource, ResourceType } from './enums';

export interface GeoPoint {
  latitude: number;
  longitude: number;
  altitude?: number;
}

export const geoPointToLatLng = (point: GeoPoint) => ({
  lat: point.latitude,
  lng: point.longitude,
});

export interface Farm {
  id: number;
  name: string;
  location?: GeoPoint;
  areaHectares?: number;
  registrationCode?: string;
  nucleusId?: number;
}

export interface Resource {
  id: string;
  name?: string;
  type: ResourceType;
  status: OperationalStatus;
  location?: GeoPoint;
  assignedIncidentId?: string;
  lastStatusChange?: string;
}

export interface BaseStation {
  id: string;
  name?: string;
  location: GeoPoint;
}

export interface FireReport {
  id: string;
  source: ReportSource;
  reportedLocation: GeoPoint;
  reportedAt: string;
  verified: boolean;
  incidentId?: string;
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
  resourceDemands?: Partial<Record<ResourceType, number>>;
  allocatedResources?: Resource[];
}