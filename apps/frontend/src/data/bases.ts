/**
 * Dados mockados de bases operacionais
 * Usado na página: /map
 */

import { BaseStation } from '@/types';

/**
 * Bases operacionais de combate a incêndio
 */
export const mockBases: BaseStation[] = [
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
 * Mapeamento de regiões das bases
 */
export const baseRegions: Record<string, string> = {
  '1': 'São Paulo - SP',
  '2': 'São Paulo - SP',
  '3': 'São Paulo - SP',
  '4': 'São Paulo - SP',
  '5': 'São Paulo - SP',
  '6': 'São Paulo - SP',
  '7': 'São Paulo - SP',
  '8': 'São Paulo - SP',
};
