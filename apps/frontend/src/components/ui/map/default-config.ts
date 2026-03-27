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
      [ResourceType.AIRPLANE]: {
        total: resources.filter(r => r.type === ResourceType.AIRPLANE).length,
        available: resources.filter(r => r.type === ResourceType.AIRPLANE && r.status === OperationalStatus.AVAILABLE).length,
      },
      [ResourceType.HELICOPTER]: {
        total: resources.filter(r => r.type === ResourceType.HELICOPTER).length,
        available: resources.filter(r => r.type === ResourceType.HELICOPTER && r.status === OperationalStatus.AVAILABLE).length,
      },
      [ResourceType.WATER_TRUCK]: {
        total: resources.filter(r => r.type === ResourceType.WATER_TRUCK).length,
        available: resources.filter(r => r.type === ResourceType.WATER_TRUCK && r.status === OperationalStatus.AVAILABLE).length,
      },
      [ResourceType.VEHICLE_4X2]: {
        total: resources.filter(r => r.type === ResourceType.VEHICLE_4X2).length,
        available: resources.filter(r => r.type === ResourceType.VEHICLE_4X2 && r.status === OperationalStatus.AVAILABLE).length,
      },
      [ResourceType.UTILITY_VEHICLE]: {
        total: resources.filter(r => r.type === ResourceType.UTILITY_VEHICLE).length,
        available: resources.filter(r => r.type === ResourceType.UTILITY_VEHICLE && r.status === OperationalStatus.AVAILABLE).length,
      },
      [ResourceType.VEHICLE_4X4]: {
        total: resources.filter(r => r.type === ResourceType.VEHICLE_4X4).length,
        available: resources.filter(r => r.type === ResourceType.VEHICLE_4X4 && r.status === OperationalStatus.AVAILABLE).length,
      },
    },
  };

  const hasAircraft = resourceSummary.byType[ResourceType.AIRPLANE].total > 0 || resourceSummary.byType[ResourceType.HELICOPTER].total > 0;
  const hasTruck = resourceSummary.byType[ResourceType.WATER_TRUCK].total > 0;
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