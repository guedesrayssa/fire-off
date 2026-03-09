export type IncidentStatus = 'OPEN' | 'IN_PROGRESS' | 'RESOLVED';

export type MockOccurrence = {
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
};

export const mockKanbanData: MockOccurrence[] = [
  {
    id: '#92372',
    level: 2,
    farm: 'Fazenda Boa Vista',
    centerLocation: { lat: -23.5505, lng: -46.6333 },
    currentStatus: 'OPEN',
    riskFactor: 0.8,
    estimatedAreaHectares: 15.5,
    resourceDemands: { Aeronave: 1, Caminhões: 2, '4x4': 1 },
    statusHistory: ['OPEN'],
    commentsCount: 2,
    attachmentsCount: 4,
  },
  {
    id: '#92373',
    level: 3,
    farm: 'Fazenda Rio Preto',
    centerLocation: { lat: -22.9068, lng: -43.1729 },
    currentStatus: 'OPEN',
    riskFactor: 1.2,
    estimatedAreaHectares: 45.0,
    resourceDemands: { Aeronave: 1, Caminhões: 2, '4x4': 1 },
    statusHistory: ['OPEN'],
    commentsCount: 0,
    attachmentsCount: 1,
  },
  {
    id: '#92374',
    level: 5,
    farm: 'Fazenda Vale Verde',
    centerLocation: { lat: -15.7942, lng: -47.8822 },
    currentStatus: 'IN_PROGRESS',
    riskFactor: 3.5,
    estimatedAreaHectares: 120.0,
    resourceDemands: { Helicóptero: 2, '4x4': 1 },
    statusHistory: ['OPEN', 'IN_PROGRESS'],
    commentsCount: 2,
    attachmentsCount: 4,
  },
];
