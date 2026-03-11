/**
 * Tipos centralizados da aplicação.
 * Refletem as entidades de domínio do backend Java.
 */

// Geo
export type { GeoPoint } from './geo';
export { geoPointToLatLng } from './geo';

// Enums
export {
  IncidentStatus,
  ResourceType,
  OperationalStatus,
  ReportSource,
  incidentStatusDisplayNames,
  resourceTypeDisplayNames,
  operationalStatusDisplayNames,
  reportSourceDisplayNames,
} from './enums';

// Organization
export type { Farm } from './organization';

// Resources
export type { Resource, BaseStation } from './resource';

// Fire
export type { FireReport, Incident } from './fire';
