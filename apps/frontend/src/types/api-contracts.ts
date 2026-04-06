import { IncidentStatus, OperationalStatus, ResourceType, ReportSource, UserRole } from './enums';
import { GeoPoint, Farm, Resource } from './core-domain';

// ============================================================================
// INCIDENT (com.suzano.backend.incident.dto.*)
// ============================================================================

export interface CreateIncidentRequestDTO {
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
  from: IncidentStatus | null;
  to: IncidentStatus;
  changedAt: string;
}

export interface IncidentResponseDTO {
  id: string;
  latitude: number;
  longitude: number;
  riskFactor: number;
  level: number;
  status: IncidentStatus;
  statusDisplayName: string;
  confirmed: boolean;
  estimatedAreaHectares?: number;
  productiveUnit: ProductiveUnitView | null;
  createdBy: string;
  createdAt: string;
  solvedAt?: string;
  statusHistory: StatusHistoryEntry[];
  demandSummary?: string;
  allocatedResourcesCount?: number;
}

// ============================================================================
// AUTH (com.suzano.backend.auth.dto.*)
// ============================================================================

export interface UserDTO {
  id: string;
  name: string;
  email: string;
  role: UserRole;
}

export interface AuthResponseDTO {
  accessToken: string;
  refreshToken: string;
  expiresIn: number;
  tokenType: string;
  user: UserDTO;
}

export interface LoginRequestDTO {
  email: string;
  password: string;
}

export interface RegisterRequestDTO {
  name: string;
  email: string;
  password: string;
  role: UserRole;
}

export interface RefreshTokenRequestDTO {
  refreshToken: string;
}

export interface UpdateEmailRequestDTO {
  email: string;
}

export interface UpdatePasswordRequestDTO {
  currentPassword: string;
  newPassword: string;
}

export interface UpdateProfileRequestDTO {
  name: string;
}

export interface UserResponseDTO {
  id: string;
  name: string;
  email: string;
  role: UserRole;
}

// ============================================================================
// BASE STATION (com.suzano.backend.base.dto.*)
// ============================================================================

export interface BaseStationResponseDTO {
  id: string;
  name: string;
  latitude: number;
  longitude: number;
  createdAt: string;
}

export interface CreateBaseStationRequestDTO {
  name: string;
  latitude: number;
  longitude: number;
}

// ============================================================================
// RESOURCE (com.suzano.backend.resource.dto.*)
// ============================================================================

export interface ResourceResponseDTO {
  id: string;
  name: string;
  type: ResourceType;
  typeDisplayName: string;
  status: OperationalStatus;
  statusDisplayName: string;
  latitude: number | null;
  longitude: number | null;
  baseStationId: string | null;
  assignedIncidentId: string | null;
  lastStatusChange: string | null;
  createdAt: string;
}

export interface CreateResourceRequestDTO {
  name: string;
  type: ResourceType;
  latitude: number;
  longitude: number;
  baseStationId: string;
}

export interface UpdateResourceStatusDTO {
  status: OperationalStatus;
  force?: boolean;
}

// ============================================================================
// PRODUCTIVE UNIT (com.suzano.backend.productiveunit.dto.*)
// ============================================================================

export interface ProductiveUnitResponseDTO {
  id: string;
  name: string;
  code: string;
  latitude: number;
  longitude: number;
  areaHectares: number;
  createdAt: string;
}

export interface CreateProductiveUnitRequestDTO {
  name: string;
  code: string;
  latitude: number;
  longitude: number;
  areaHectares: number;
}

// ============================================================================
// STATISTICS (com.suzano.backend.statistics.dto.*)
// ============================================================================

export interface OccurrenceStats {
  ongoing: number;
  total: number;
}

export interface ResourceStats {
  active: number;
  total: number;
  percentage: number;
}

export interface ReportStats {
  total: number;
  today: number;
}

export interface ReportSourceCountDTO {
  name: string;
  value: number;
  color: string;
}

export interface ResponseTimePointDTO {
  time: string;
  value: number;
}

export interface DashboardStatisticsDTO {
  occurrences: OccurrenceStats;
  resources: ResourceStats;
  reports: ReportStats;
  reportSources: ReportSourceCountDTO[];
  responseTimes: ResponseTimePointDTO[];
}
