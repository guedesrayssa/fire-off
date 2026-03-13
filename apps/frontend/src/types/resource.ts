import { GeoPoint } from './geo';
import { ResourceType, OperationalStatus } from './enums';

export interface Resource {
  id: string;
  name?: string;
  type: ResourceType;
  status: OperationalStatus;
  location?: GeoPoint;
  assignedIncidentId?: number;
  lastStatusChange?: string;
}

export interface BaseStation {
  id: string;
  name?: string;
  location: GeoPoint;
}
