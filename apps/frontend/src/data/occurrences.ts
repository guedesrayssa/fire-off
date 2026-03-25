import { Incident, IncidentStatus, ResourceType } from '@/types';

export interface OccurrenceTableRow {
  id: string;
  estado: string;
  grauSeveridade: string;
  severidade?: number;
  capacidadeAtendida?: number; 
  recursosAlocados: string;
  tempoAtividade: string;
}

export interface MockOccurrence {
  id: string;
  farm: string;
  centerLocation: { lat: number; lng: number };
  currentStatus: IncidentStatus;
  level: number;
  riskFactor: number;
  estimatedAreaHectares: number;
  resourceDemands: Record<string, number>;
  statusHistory: IncidentStatus[];
  commentsCount: number;
  attachmentsCount: number;
  allocatedResourceIds?: string[];
  suggestionResourceIds?: string[];
  suggestionUpdatedAt?: string;
}

export const mockIncidents: Incident[] = [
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

export const mockKanbanOccurrences: MockOccurrence[] = [
  {
    id: '#92372',
    level: 2,
    farm: 'Fazenda Boa Vista',
    centerLocation: { lat: -23.5505, lng: -46.6333 },
    currentStatus: IncidentStatus.OPEN,
    riskFactor: 0.8,
    estimatedAreaHectares: 15.5,
    resourceDemands: { Aeronave: 1, Caminhões: 2, '4x4': 1 },
    statusHistory: [IncidentStatus.OPEN],
    commentsCount: 2,
    attachmentsCount: 4,
  },
  {
    id: '#92373',
    level: 3,
    farm: 'Fazenda Rio Preto',
    centerLocation: { lat: -22.9068, lng: -43.1729 },
    currentStatus: IncidentStatus.OPEN,
    riskFactor: 1.2,
    estimatedAreaHectares: 45.0,
    resourceDemands: { Aeronave: 1, Caminhões: 2, '4x4': 1 },
    statusHistory: [IncidentStatus.OPEN],
    commentsCount: 0,
    attachmentsCount: 1,
  },
  {
    id: '#92374',
    level: 5,
    farm: 'Fazenda Vale Verde',
    centerLocation: { lat: -15.7942, lng: -47.8822 },
    currentStatus: IncidentStatus.IN_PROGRESS,
    riskFactor: 3.5,
    estimatedAreaHectares: 120.0,
    resourceDemands: { Helicóptero: 2, '4x4': 1 },
    statusHistory: [IncidentStatus.OPEN, IncidentStatus.IN_PROGRESS],
    commentsCount: 2,
    attachmentsCount: 4,
  },
];

export const mockUnattendedOccurrences: OccurrenceTableRow[] = [
  {
    id: '#1238291',
    estado: 'SP',
    grauSeveridade: '5 AV, 2 TE',
    severidade: 5,
    capacidadeAtendida: 1.0,
    recursosAlocados: '5 AV, 2 TE',
    tempoAtividade: '15 min',
  },
  {
    id: '#627482',
    estado: 'MS',
    grauSeveridade: '3 HE, 3 TE',
    severidade: 5,
    capacidadeAtendida: 1.0,
    recursosAlocados: '3 HE, 3 TE',
    tempoAtividade: '25 min',
  },
  {
    id: '#732839',
    estado: 'SP',
    grauSeveridade: '3 HE, 3 TE',
    severidade: 5,
    capacidadeAtendida: 1.0,
    recursosAlocados: '3 HE, 3 TE',
    tempoAtividade: '09 min',
  },
  {
    id: '#920183',
    estado: 'MS',
    grauSeveridade: '3 HE, 3 TE',
    severidade: 4,
    capacidadeAtendida: 0.6,
    recursosAlocados: '3 HE, 3 TE',
    tempoAtividade: '11 min',
  },
  {
    id: '#937288',
    estado: 'SP',
    grauSeveridade: '3 HE, 3 TE',
    severidade: 3,
    capacidadeAtendida: 0.3,
    recursosAlocados: '3 HE, 3 TE',
    tempoAtividade: '22 min',
  },
  {
    id: '#1382134',
    estado: 'SP',
    grauSeveridade: '3 HE, 3 TE',
    severidade: 3,
    capacidadeAtendida: 0.0,
    recursosAlocados: '3 HE, 3 TE',
    tempoAtividade: '04 min',
  },
  {
    id: '#845672',
    estado: 'RJ',
    grauSeveridade: '4 AV, 1 TE',
    severidade: 4,
    capacidadeAtendida: 0.8,
    recursosAlocados: '4 AV, 1 TE',
    tempoAtividade: '18 min',
  },
  {
    id: '#293847',
    estado: 'MG',
    grauSeveridade: '2 HE, 2 TE',
    severidade: 2,
    capacidadeAtendida: 1.0,
    recursosAlocados: '2 HE, 2 TE',
    tempoAtividade: '06 min',
  },
  {
    id: '#567234',
    estado: 'SP',
    grauSeveridade: '6 AV, 3 TE',
    severidade: 5,
    capacidadeAtendida: 0.5,
    recursosAlocados: '6 AV, 3 TE',
    tempoAtividade: '31 min',
  },
  {
    id: '#129384',
    estado: 'BA',
    grauSeveridade: '3 HE, 2 TE',
    severidade: 3,
    capacidadeAtendida: 1.0,
    recursosAlocados: '3 HE, 2 TE',
    tempoAtividade: '12 min',
  },
];

export const mockOngoingOccurrences: OccurrenceTableRow[] = [
  {
    id: '#2847562',
    estado: 'PR',
    grauSeveridade: '4 AV, 2 TE',
    severidade: 4,
    recursosAlocados: '4 AV, 2 TE',
    tempoAtividade: '42 min',
  },
  {
    id: '#1567234',
    estado: 'SP',
    grauSeveridade: '5 HE, 4 TE',
    severidade: 5,
    recursosAlocados: '5 HE, 4 TE',
    tempoAtividade: '1h 05 min',
  },
  {
    id: '#9823451',
    estado: 'RS',
    grauSeveridade: '2 AV, 1 TE',
    severidade: 2,
    recursosAlocados: '2 AV, 1 TE',
    tempoAtividade: '28 min',
  },
  {
    id: '#4728193',
    estado: 'MG',
    grauSeveridade: '3 HE, 3 TE',
    severidade: 3,
    recursosAlocados: '3 HE, 3 TE',
    tempoAtividade: '37 min',
  },
  {
    id: '#3829471',
    estado: 'SC',
    grauSeveridade: '4 AV, 2 TE',
    severidade: 4,
    recursosAlocados: '4 AV, 2 TE',
    tempoAtividade: '52 min',
  },
  {
    id: '#7192834',
    estado: 'RJ',
    grauSeveridade: '6 HE, 5 TE',
    severidade: 5,
    recursosAlocados: '6 HE, 5 TE',
    tempoAtividade: '1h 23 min',
  },
  {
    id: '#5628374',
    estado: 'SP',
    grauSeveridade: '3 AV, 2 TE',
    severidade: 3,
    recursosAlocados: '3 AV, 2 TE',
    tempoAtividade: '45 min',
  },
  {
    id: '#9283746',
    estado: 'GO',
    grauSeveridade: '2 HE, 2 TE',
    severidade: 2,
    recursosAlocados: '2 HE, 2 TE',
    tempoAtividade: '33 min',
  },
];
