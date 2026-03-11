import { GeoPoint } from './geo';
import { ResourceType, OperationalStatus } from './enums';

/**
 * Recurso de combate a incêndio.
 * Corresponde a Resource.java no backend.
 */
export interface Resource {
  id: string;
  name?: string;
  type: ResourceType;
  status: OperationalStatus;
  location?: GeoPoint;
  assignedIncidentId?: number;
  lastStatusChange?: string; // ISO 8601 date string
}

/**
 * Estação base onde recursos estão localizados.
 * Corresponde a BaseStation.java no backend.
 */
export interface BaseStation {
  id: string;
  name?: string;
  location: GeoPoint;
}
