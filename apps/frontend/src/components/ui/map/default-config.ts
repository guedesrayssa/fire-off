import { Incident, BaseStation, IncidentStatus, ResourceType } from '@/types';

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

// Ocorrências de exemplo usando a estrutura do backend
export const defaultIncidents: Incident[] = [
  {
    id: 64328,
    farm: { id: 1, name: 'Fazenda Verde' },
    centerLocation: { latitude: -23.5459013, longitude: -46.7239684 },
    currentStatus: IncidentStatus.OPEN,
    level: 1,
    riskFactor: 0.3,
    estimatedAreaHectares: 2.5,
    createdAt: new Date(Date.now() - 5 * 60 * 1000).toISOString(),
    resourceDemands: {
      [ResourceType.TRUCK]: 1,
      [ResourceType.AIRCRAFT]: 0,
      [ResourceType.BRIGADE]: 2,
      [ResourceType.VEHICLE_4X4]: 0,
    },
  },
  {
    id: 64329,
    farm: { id: 2, name: 'Fazenda Leste' },
    centerLocation: { latitude: -23.5559013, longitude: -46.7239684 },
    currentStatus: IncidentStatus.IN_PROGRESS,
    level: 2,
    riskFactor: 0.45,
    estimatedAreaHectares: 5.0,
    createdAt: new Date(Date.now() - 8 * 60 * 1000).toISOString(),
    resourceDemands: {
      [ResourceType.TRUCK]: 2,
      [ResourceType.AIRCRAFT]: 1,
      [ResourceType.BRIGADE]: 3,
      [ResourceType.VEHICLE_4X4]: 1,
    },
  },
  {
    id: 64330,
    farm: { id: 3, name: 'Fazenda Central' },
    centerLocation: { latitude: -23.5509013, longitude: -46.7289684 },
    currentStatus: IncidentStatus.IN_PROGRESS,
    level: 3,
    riskFactor: 0.62,
    estimatedAreaHectares: 10.5,
    createdAt: new Date(Date.now() - 12 * 60 * 1000).toISOString(),
    resourceDemands: {
      [ResourceType.TRUCK]: 3,
      [ResourceType.AIRCRAFT]: 1,
      [ResourceType.BRIGADE]: 5,
      [ResourceType.VEHICLE_4X4]: 2,
    },
  },
  {
    id: 64331,
    farm: { id: 4, name: 'Fazenda Boa Vista' },
    centerLocation: { latitude: -23.5559013, longitude: -46.7339684 },
    currentStatus: IncidentStatus.WAITING_OPERATOR,
    level: 4,
    riskFactor: 0.78,
    estimatedAreaHectares: 18.0,
    createdAt: new Date(Date.now() - 18 * 60 * 1000).toISOString(),
    resourceDemands: {
      [ResourceType.TRUCK]: 5,
      [ResourceType.AIRCRAFT]: 2,
      [ResourceType.BRIGADE]: 8,
      [ResourceType.VEHICLE_4X4]: 3,
    },
  },
  {
    id: 64332,
    farm: { id: 5, name: 'Fazenda Sul' },
    centerLocation: { latitude: -23.5609013, longitude: -46.7389684 },
    currentStatus: IncidentStatus.IN_PROGRESS,
    level: 5,
    riskFactor: 0.95,
    estimatedAreaHectares: 35.0,
    createdAt: new Date(Date.now() - 25 * 60 * 1000).toISOString(),
    resourceDemands: {
      [ResourceType.TRUCK]: 7,
      [ResourceType.AIRCRAFT]: 3,
      [ResourceType.BRIGADE]: 12,
      [ResourceType.VEHICLE_4X4]: 4,
    },
  },
  {
    id: 64333,
    farm: { id: 6, name: 'Fazenda Oeste' },
    centerLocation: { latitude: -23.5559013, longitude: -46.7439684 },
    currentStatus: IncidentStatus.IN_PROGRESS,
    level: 3,
    riskFactor: 0.58,
    estimatedAreaHectares: 8.5,
    createdAt: new Date(Date.now() - 15 * 60 * 1000).toISOString(),
    resourceDemands: {
      [ResourceType.TRUCK]: 4,
      [ResourceType.AIRCRAFT]: 2,
      [ResourceType.BRIGADE]: 6,
      [ResourceType.VEHICLE_4X4]: 2,
    },
  },
  {
    id: 64334,
    farm: { id: 7, name: 'Fazenda Norte' },
    centerLocation: { latitude: -23.5459013, longitude: -46.7339684 },
    currentStatus: IncidentStatus.OPEN,
    level: 2,
    riskFactor: 0.42,
    estimatedAreaHectares: 4.0,
    createdAt: new Date(Date.now() - 7 * 60 * 1000).toISOString(),
    resourceDemands: {
      [ResourceType.TRUCK]: 2,
      [ResourceType.AIRCRAFT]: 1,
      [ResourceType.BRIGADE]: 3,
      [ResourceType.VEHICLE_4X4]: 1,
    },
  },
  {
    id: 64335,
    farm: { id: 8, name: 'Fazenda Sudeste' },
    centerLocation: { latitude: -23.5609013, longitude: -46.7239684 },
    currentStatus: IncidentStatus.IN_PROGRESS,
    level: 4,
    riskFactor: 0.82,
    estimatedAreaHectares: 22.0,
    createdAt: new Date(Date.now() - 20 * 60 * 1000).toISOString(),
    resourceDemands: {
      [ResourceType.TRUCK]: 6,
      [ResourceType.AIRCRAFT]: 2,
      [ResourceType.BRIGADE]: 9,
      [ResourceType.VEHICLE_4X4]: 3,
    },
  },
];

// Bases de exemplo usando a estrutura do backend
export const defaultBases: BaseStation[] = [
  { id: '1', name: 'Base Alpha', location: { latitude: -23.5459013, longitude: -46.7189684 } },
  { id: '2', name: 'Base Beta', location: { latitude: -23.5509013, longitude: -46.7189684 } },
  { id: '3', name: 'Base Gamma', location: { latitude: -23.5609013, longitude: -46.7189684 } },
  { id: '4', name: 'Base Delta', location: { latitude: -23.5409013, longitude: -46.7289684 } },
  { id: '5', name: 'Base Epsilon', location: { latitude: -23.5659013, longitude: -46.7289684 } },
  { id: '6', name: 'Base Zeta', location: { latitude: -23.5409013, longitude: -46.7389684 } },
  { id: '7', name: 'Base Eta', location: { latitude: -23.5509013, longitude: -46.7489684 } },
  { id: '8', name: 'Base Theta', location: { latitude: -23.5609013, longitude: -46.7489684 } },
];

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