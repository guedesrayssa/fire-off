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

export type OccurrenceInfo = {
  id: number;
  estado: string;
  nivelSeveridade: 1 | 2 | 3 | 4 | 5;
  fazenda: string;
  tempoAtividade: string;
  recursos: {
    caminhoes: number;
    avioes: number;
  };
  basesSugeridas: {
    nome: string;
    distancia: string;
  }[];
  lat: number;
  lng: number;
};

export type BaseInfo = {
  id: number;
  name: string;
  lat: number;
  lng: number;
};

// Ocorrências de exemplo (níveis 1 a 5)
export const defaultOccurrences: OccurrenceInfo[] = [
  { 
    id: 64328, 
    estado: 'SP', 
    nivelSeveridade: 1, 
    fazenda: 'Fazenda Verde', 
    tempoAtividade: '5 min',
    recursos: { caminhoes: 1, avioes: 0 },
    basesSugeridas: [
      { nome: 'Base Alpha', distancia: '3 Km' },
      { nome: 'Base Beta', distancia: '5 Km' }
    ],
    lat: -23.5459013, 
    lng: -46.7239684 
  },
  { 
    id: 64329, 
    estado: 'SP', 
    nivelSeveridade: 2, 
    fazenda: 'Fazenda Leste', 
    tempoAtividade: '8 min',
    recursos: { caminhoes: 2, avioes: 1 },
    basesSugeridas: [
      { nome: 'Base Gamma', distancia: '4 Km' },
      { nome: 'Base Delta', distancia: '6 Km' }
    ],
    lat: -23.5559013, 
    lng: -46.7239684 
  },
  { 
    id: 64330, 
    estado: 'SP', 
    nivelSeveridade: 3, 
    fazenda: 'Fazenda Central', 
    tempoAtividade: '12 min',
    recursos: { caminhoes: 3, avioes: 1 },
    basesSugeridas: [
      { nome: 'Base Epsilon', distancia: '2 Km' },
      { nome: 'Base Zeta', distancia: '7 Km' }
    ],
    lat: -23.5509013, 
    lng: -46.7289684 
  },
  { 
    id: 64331, 
    estado: 'SP', 
    nivelSeveridade: 4, 
    fazenda: 'Fazenda Boa Vista', 
    tempoAtividade: '18 min',
    recursos: { caminhoes: 5, avioes: 2 },
    basesSugeridas: [
      { nome: 'Base Eta', distancia: '5 Km' },
      { nome: 'Base Theta', distancia: '8 Km' }
    ],
    lat: -23.5559013, 
    lng: -46.7339684 
  },
  { 
    id: 64332, 
    estado: 'SP', 
    nivelSeveridade: 5, 
    fazenda: 'Fazenda Sul', 
    tempoAtividade: '25 min',
    recursos: { caminhoes: 7, avioes: 3 },
    basesSugeridas: [
      { nome: 'Base Iota', distancia: '4 Km' },
      { nome: 'Base Kappa', distancia: '9 Km' }
    ],
    lat: -23.5609013, 
    lng: -46.7389684 
  },
  { 
    id: 64333, 
    estado: 'SP', 
    nivelSeveridade: 3, 
    fazenda: 'Fazenda Oeste', 
    tempoAtividade: '15 min',
    recursos: { caminhoes: 4, avioes: 2 },
    basesSugeridas: [
      { nome: 'Base Lambda', distancia: '6 Km' },
      { nome: 'Base Mu', distancia: '10 Km' }
    ],
    lat: -23.5559013, 
    lng: -46.7439684 
  },
  { 
    id: 64334, 
    estado: 'SP', 
    nivelSeveridade: 2, 
    fazenda: 'Fazenda Norte', 
    tempoAtividade: '7 min',
    recursos: { caminhoes: 2, avioes: 1 },
    basesSugeridas: [
      { nome: 'Base Nu', distancia: '3 Km' },
      { nome: 'Base Xi', distancia: '5 Km' }
    ],
    lat: -23.5459013, 
    lng: -46.7339684 
  },
  { 
    id: 64335, 
    estado: 'SP', 
    nivelSeveridade: 4, 
    fazenda: 'Fazenda Sudeste', 
    tempoAtividade: '20 min',
    recursos: { caminhoes: 6, avioes: 2 },
    basesSugeridas: [
      { nome: 'Base Omicron', distancia: '7 Km' },
      { nome: 'Base Pi', distancia: '11 Km' }
    ],
    lat: -23.5609013, 
    lng: -46.7239684 
  },
];

// Bases de exemplo
export const defaultBases: BaseInfo[] = [
  { id: 1, name: 'Base Alpha', lat: -23.5459013, lng: -46.7189684 },
  { id: 2, name: 'Base Beta', lat: -23.5509013, lng: -46.7189684 },
  { id: 3, name: 'Base Gamma', lat: -23.5609013, lng: -46.7189684 },
  { id: 4, name: 'Base Delta', lat: -23.5409013, lng: -46.7289684 },
  { id: 5, name: 'Base Epsilon', lat: -23.5659013, lng: -46.7289684 },
  { id: 6, name: 'Base Zeta', lat: -23.5409013, lng: -46.7389684 },
  { id: 7, name: 'Base Eta', lat: -23.5509013, lng: -46.7489684 },
  { id: 8, name: 'Base Theta', lat: -23.5609013, lng: -46.7489684 },
];