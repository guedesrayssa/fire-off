export {
  IncidentStatus,
  ResourceType,
  OperationalStatus,
  ReportSource,
  UserRole,
  incidentStatusDisplayNames,
  resourceTypeDisplayNames,
  operationalStatusDisplayNames,
  reportSourceDisplayNames,
  userRoleDisplayNames,
} from './enums';

export type { GeoPoint, Farm, Resource, BaseStation, FireReport, Incident } from './core-domain';
export { geoPointToLatLng } from './core-domain';

export type {
  CreateIncidentRequestDTO,
  UpdateIncidentRequestDTO,
  ProductiveUnitView,
  StatusHistoryEntry,
  IncidentResponseDTO,

  UserDTO,
  AuthResponseDTO,
  LoginRequestDTO,
  RegisterRequestDTO,
  RefreshTokenRequestDTO,
  UpdateEmailRequestDTO,
  UpdatePasswordRequestDTO,
  UpdateProfileRequestDTO,
  UserResponseDTO,

  BaseStationResponseDTO,
  CreateBaseStationRequestDTO,

  ResourceResponseDTO,
  CreateResourceRequestDTO,
  UpdateResourceStatusDTO,

  ProductiveUnitResponseDTO,
  CreateProductiveUnitRequestDTO,

  OccurrenceStats,
  ResourceStats,
  ReportStats,
  DashboardStatisticsDTO,
} from './api-contracts';

export type {
  AllocationSuggestionDTO,
  AcceptAllocationRequestDTO,
  AllocateManuallyRequestDTO,
  AllocationDecisionDTO,
} from './allocation';