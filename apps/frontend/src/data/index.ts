/**
 * Ponto de entrada centralizado para todos os dados mockados
 * Facilita a importação em outros arquivos
 */

// Ocorrências
export {
  mockIncidents,
  mockKanbanOccurrences,
  mockUnattendedOccurrences,
  mockOngoingOccurrences,
  type MockOccurrence,
  type OccurrenceTableRow,
} from './occurrences';

// Recursos
export {
  mockResources,
  mockResourcesLegacy,
  type ResourceLegacy,
  type ResourceTypeOld,
  type ResourceStatus,
  type UF,
} from './resources';

// Bases
export {
  mockBases,
  baseRegions,
} from './bases';

// Filtros
export {
  mockAvailableLocations,
  mockAvailableUnits,
  type FilterOption,
} from './filters';

// Estatísticas
export {
  mockDashboardStatistics,
  mockUserName,
  type DashboardStatistics,
} from './statistics';
