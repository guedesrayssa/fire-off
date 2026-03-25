import { IncidentResponseDTO, BaseStationResponseDTO, ResourceResponseDTO, ResourceType, OperationalStatus } from '@/types';

export type BaseStationDisplay = {
  base: BaseStationResponseDTO;
  region: string;
  resources: ResourceResponseDTO[];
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

export type IncidentDisplay = {
  incident: IncidentResponseDTO;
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

export type BaseIncidentConnection = {
  id: string;
  baseId: string;
  incidentId: string;
};

export function toBaseStationDisplay(
  base: BaseStationResponseDTO, 
  allResources: ResourceResponseDTO[]
): BaseStationDisplay {
  const resources = allResources.filter(r => r.baseStationId === base.id);
  const region = 'Região Operacional';
  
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

export function toIncidentDisplay(incident: IncidentResponseDTO): IncidentDisplay {
  const now = Date.now();
  const createdAt = new Date(incident.createdAt).getTime();
  const elapsedMinutes = Math.floor((now - createdAt) / (1000 * 60));
  
  const activeTimeFormatted = elapsedMinutes < 60 
    ? `${elapsedMinutes} min`
    : `${Math.floor(elapsedMinutes / 60)}h ${elapsedMinutes % 60}min`;

  return {
    incident,
    activeTimeFormatted,
    resourceCounts: {
        trucks: 0,
        aircraft: 0,
        brigades: 0,
        vehicles: 0
    },
  };
}