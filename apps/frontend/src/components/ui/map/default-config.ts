import { Incident, BaseStation, ResourceType, Resource, OperationalStatus } from '@/types';
import { mockIncidents, mockResources, mockBases, baseRegions } from '@/data';

/**
 * Tipo auxiliar para exibição de bases no mapa
 */
export type BaseStationDisplay = {
  base: BaseStation;
  region: string;
  resources: Resource[];
  resourceSummary: {
    total: number;
    available: number;
    inUse: number;
    byType: {
      [key in ResourceType]: {
        total: number;
        available: number;
      };
    };
  };
  coverageRadiusKm: number;
};

export const defaultMapContainerStyle = {
  width: '100%',
  height: '100%',
  borderRadius: '15px 0px 0px 15px',
};

export const defaultMapCenter = {
  lat: -23.5559013,
  lng: -46.7339684
};

export const defaultRestrictions = {
  latLngBounds: {
    north: 85,
    south: -85,
    west: -180,
    east: 180
  },
  strictBounds: true
};

// Mapeamento de níveis de severidade para ícones e cores
export const severityConfig = {
  1: {
    icon: '/map-elements/markers/fire-level-01.svg',
    color: '#0AB9FF',
  },
  2: {
    icon: '/map-elements/markers/fire-level-02.svg',
    color: '#8CFF6C',
  },
  3: {
    icon: '/map-elements/markers/fire-level-03.svg',
    color: '#FFE60A',
  },
  4: {
    icon: '/map-elements/markers/fire-level-04.svg',
    color: '#FF740A',
  },
  5: {
    icon: '/map-elements/markers/fire-level-05.svg',
    color: '#FF0A0A',
  },
} as const;

/**
 * Tipo auxiliar para exibição de ocorrências no mapa
 * Inclui campos calculados e formatados para a UI
 */
export type IncidentDisplay = {
  incident: Incident;
  // Campos calculados para UI
  activeTimeFormatted: string;
  resourceCounts: {
    trucks: number;
    aircraft: number;
    brigades: number;
    vehicles: number;
  };
  suggestedBases?: Array<{
    name: string;
    distance: string;
  }>;
};

/**
 * Conexão entre base e ocorrência para visualização de despacho no mapa.
 */
export type BaseIncidentConnection = {
  id: string;
  baseId: string;
  incidentId: number;
};

// Re-exportar dados mockados centralizados
export const defaultIncidents = mockIncidents;
export const defaultBases = mockBases;
export const defaultResources = mockResources;
export { baseRegions };

// Mocks de despacho base -> ocorrência (linha reta no mapa)
export const defaultBaseIncidentConnections: BaseIncidentConnection[] = [
  { id: 'conn-1', baseId: '1', incidentId: 64328 },
  { id: 'conn-2', baseId: '2', incidentId: 64329 },
  { id: 'conn-3', baseId: '4', incidentId: 64331 },
  { id: 'conn-4', baseId: '7', incidentId: 64334 },
  { id: 'conn-5', baseId: '8', incidentId: 64335 },
];

/**
 * Agrupa recursos por base
 */
function getResourcesByBase(baseId: string): Resource[] {
  return defaultResources.filter(resource => {
    const baseLocation = defaultBases.find(b => b.id === baseId)?.location;
    if (!baseLocation || !resource.location) return false;
    
    // Compara localização (recursos na mesma posição da base)
    return Math.abs(resource.location.latitude - baseLocation.latitude) < 0.0001 &&
           Math.abs(resource.location.longitude - baseLocation.longitude) < 0.0001;
  });
}

/**
 * Converte uma BaseStation em BaseStationDisplay com recursos e métricas calculadas
 */
export function toBaseStationDisplay(base: BaseStation): BaseStationDisplay {
  const resources = getResourcesByBase(base.id);
  const region = baseRegions[base.id] || 'São Paulo - SP';
  
  // Calcula sumário de recursos
  const resourceSummary = {
    total: resources.length,
    available: resources.filter(r => r.status === OperationalStatus.AVAILABLE).length,
    inUse: resources.filter(r => 
      r.status === OperationalStatus.DISPATCHED || 
      r.status === OperationalStatus.ON_SITE ||
      r.status === OperationalStatus.RETURNING
    ).length,
    byType: {
      [ResourceType.TRUCK]: {
        total: resources.filter(r => r.type === ResourceType.TRUCK).length,
        available: resources.filter(r => r.type === ResourceType.TRUCK && r.status === OperationalStatus.AVAILABLE).length,
      },
      [ResourceType.AIRCRAFT]: {
        total: resources.filter(r => r.type === ResourceType.AIRCRAFT).length,
        available: resources.filter(r => r.type === ResourceType.AIRCRAFT && r.status === OperationalStatus.AVAILABLE).length,
      },
      [ResourceType.BRIGADE]: {
        total: resources.filter(r => r.type === ResourceType.BRIGADE).length,
        available: resources.filter(r => r.type === ResourceType.BRIGADE && r.status === OperationalStatus.AVAILABLE).length,
      },
      [ResourceType.VEHICLE_4X4]: {
        total: resources.filter(r => r.type === ResourceType.VEHICLE_4X4).length,
        available: resources.filter(r => r.type === ResourceType.VEHICLE_4X4 && r.status === OperationalStatus.AVAILABLE).length,
      },
    },
  };

  // Raio de cobertura aproximado baseado no recurso mais rápido
  const hasAircraft = resourceSummary.byType[ResourceType.AIRCRAFT].total > 0;
  const hasTruck = resourceSummary.byType[ResourceType.TRUCK].total > 0;
  const coverageRadiusKm = hasAircraft ? 150 : hasTruck ? 50 : 30;

  return {
    base,
    region,
    resources,
    resourceSummary,
    coverageRadiusKm,
  };
}

/**
 * Converte um Incident em IncidentDisplay com campos calculados para UI
 */
export function toIncidentDisplay(incident: Incident): IncidentDisplay {
  const now = Date.now();
  const createdAt = new Date(incident.createdAt).getTime();
  const elapsedMinutes = Math.floor((now - createdAt) / (1000 * 60));
  
  const activeTimeFormatted = elapsedMinutes < 60 
    ? `${elapsedMinutes} min`
    : `${Math.floor(elapsedMinutes / 60)}h ${elapsedMinutes % 60}min`;

  const resourceCounts = {
    trucks: incident.resourceDemands?.[ResourceType.TRUCK] || 0,
    aircraft: incident.resourceDemands?.[ResourceType.AIRCRAFT] || 0,
    brigades: incident.resourceDemands?.[ResourceType.BRIGADE] || 0,
    vehicles: incident.resourceDemands?.[ResourceType.VEHICLE_4X4] || 0,
  };

  return {
    incident,
    activeTimeFormatted,
    resourceCounts,
  };
}