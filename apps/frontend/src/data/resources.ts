/**
 * Dados mockados de recursos de combate a incêndio
 * Usado nas páginas: /resources, /map
 */

import { Resource, ResourceType, OperationalStatus } from '@/types';

/**
 * Estados brasileiros (UF)
 */
export type UF = "AC"|"AL"|"AP"|"AM"|"BA"|"CE"|"DF"|"ES"|"GO"|"MA"|"MT"|"MS"|"MG"|
  "PA"|"PB"|"PR"|"PE"|"PI"|"RJ"|"RN"|"RS"|"RO"|"RR"|"SC"|"SP"|"SE"|"TO";

/**
 * @deprecated Use ResourceType do @/types ao invés deste tipo legado.
 * Tipos de recursos no formato antigo (antes da integração com backend).
 */
export type ResourceTypeOld = "PLANE" | "HELICOPTER" | "TRUCK";

/**
 * @deprecated Use OperationalStatus do @/types ao invés deste tipo legado.
 * Status de recursos no formato antigo (antes da integração com backend).
 */
export type ResourceStatus = "IN_USE" | "AVAILABLE" | "MAINTENANCE";

/**
 * @deprecated Use Resource do @/types ao invés desta interface legada.
 * Interface legada de recursos - mantida apenas para compatibilidade com a página /resources.
 * Esta interface será removida quando a página for migrada para usar os tipos do backend.
 */
export interface ResourceLegacy {
  id: string;
  type: ResourceTypeOld;
  uf: UF;
  baseName: string;
  status: ResourceStatus;
}

/**
 * Recursos para a página /resources (formato legado)
 */
export const mockResourcesLegacy: ResourceLegacy[] = [
  { id:"PLN-001", type:"PLANE", uf:"SP", baseName:"Campinas", status:"AVAILABLE" },
  { id:"PLN-002", type:"PLANE", uf:"SP", baseName:"Ribeirão Preto", status:"IN_USE" },
  { id:"PLN-003", type:"PLANE", uf:"MS", baseName:"Campo Grande", status:"AVAILABLE" },
  { id:"PLN-004", type:"PLANE", uf:"MT", baseName:"Cuiabá", status:"MAINTENANCE" },
  { id:"PLN-005", type:"PLANE", uf:"GO", baseName:"Goiânia", status:"IN_USE" },
  { id:"PLN-006", type:"PLANE", uf:"PA", baseName:"Belém", status:"AVAILABLE" },

  { id:"HEL-001", type:"HELICOPTER", uf:"SP", baseName:"São José dos Campos", status:"AVAILABLE" },
  { id:"HEL-002", type:"HELICOPTER", uf:"SP", baseName:"Campinas", status:"IN_USE" },
  { id:"HEL-003", type:"HELICOPTER", uf:"BA", baseName:"Salvador", status:"AVAILABLE" },
  { id:"HEL-004", type:"HELICOPTER", uf:"BA", baseName:"Ilhéus", status:"MAINTENANCE" },
  { id:"HEL-005", type:"HELICOPTER", uf:"MT", baseName:"Sinop", status:"IN_USE" },
  { id:"HEL-006", type:"HELICOPTER", uf:"PA", baseName:"Santarém", status:"AVAILABLE" },

  { id:"TRK-001", type:"TRUCK", uf:"SP", baseName:"Campinas", status:"AVAILABLE" },
  { id:"TRK-002", type:"TRUCK", uf:"SP", baseName:"Sorocaba", status:"IN_USE" },
  { id:"TRK-003", type:"TRUCK", uf:"SP", baseName:"Ribeirão Preto", status:"AVAILABLE" },
  { id:"TRK-004", type:"TRUCK", uf:"SP", baseName:"Bauru", status:"MAINTENANCE" },
  { id:"TRK-005", type:"TRUCK", uf:"MS", baseName:"Campo Grande", status:"IN_USE" },
  { id:"TRK-006", type:"TRUCK", uf:"MS", baseName:"Dourados", status:"AVAILABLE" },
  { id:"TRK-007", type:"TRUCK", uf:"MT", baseName:"Cuiabá", status:"AVAILABLE" },
  { id:"TRK-008", type:"TRUCK", uf:"MT", baseName:"Sinop", status:"IN_USE" },
  { id:"TRK-009", type:"TRUCK", uf:"MT", baseName:"Rondonópolis", status:"AVAILABLE" },
  { id:"TRK-010", type:"TRUCK", uf:"GO", baseName:"Goiânia", status:"MAINTENANCE" },
  { id:"TRK-011", type:"TRUCK", uf:"GO", baseName:"Rio Verde", status:"AVAILABLE" },
  { id:"TRK-012", type:"TRUCK", uf:"GO", baseName:"Anápolis", status:"IN_USE" },
  { id:"TRK-013", type:"TRUCK", uf:"BA", baseName:"Salvador", status:"AVAILABLE" },
  { id:"TRK-014", type:"TRUCK", uf:"BA", baseName:"Feira de Santana", status:"AVAILABLE" },
  { id:"TRK-015", type:"TRUCK", uf:"BA", baseName:"Barreiras", status:"IN_USE" },
  { id:"TRK-016", type:"TRUCK", uf:"PA", baseName:"Belém", status:"AVAILABLE" },
  { id:"TRK-017", type:"TRUCK", uf:"PA", baseName:"Marabá", status:"IN_USE" },
  { id:"TRK-018", type:"TRUCK", uf:"PA", baseName:"Parauapebas", status:"MAINTENANCE" },
  { id:"TRK-019", type:"TRUCK", uf:"MA", baseName:"Imperatriz", status:"AVAILABLE" },
  { id:"TRK-020", type:"TRUCK", uf:"MA", baseName:"São Luís", status:"IN_USE" }
];

/**
 * Recursos para o mapa (formato backend)
 * Distribuídos por bases operacionais
 */
export const mockResources: Resource[] = [
  // Base Alpha
  { id: 'TRK-001', name: 'Caminhão Alpha 1', type: ResourceType.TRUCK, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5459013, longitude: -46.7189684 } },
  { id: 'TRK-002', name: 'Caminhão Alpha 2', type: ResourceType.TRUCK, status: OperationalStatus.ON_SITE, location: { latitude: -23.5459013, longitude: -46.7189684 } },
  { id: 'AIR-001', name: 'Helicóptero Alpha 1', type: ResourceType.AIRCRAFT, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5459013, longitude: -46.7189684 } },
  { id: 'BRG-001', name: 'Brigada Alpha 1', type: ResourceType.BRIGADE, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5459013, longitude: -46.7189684 } },
  { id: 'BRG-002', name: 'Brigada Alpha 2', type: ResourceType.BRIGADE, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5459013, longitude: -46.7189684 } },
  
  // Base Beta
  { id: 'TRK-003', name: 'Caminhão Beta 1', type: ResourceType.TRUCK, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5509013, longitude: -46.7189684 } },
  { id: 'TRK-004', name: 'Caminhão Beta 2', type: ResourceType.TRUCK, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5509013, longitude: -46.7189684 } },
  { id: 'TRK-005', name: 'Caminhão Beta 3', type: ResourceType.TRUCK, status: OperationalStatus.DISPATCHED, location: { latitude: -23.5509013, longitude: -46.7189684 } },
  { id: 'VEH-001', name: 'Veículo 4x4 Beta 1', type: ResourceType.VEHICLE_4X4, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5509013, longitude: -46.7189684 } },
  { id: 'BRG-003', name: 'Brigada Beta 1', type: ResourceType.BRIGADE, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5509013, longitude: -46.7189684 } },
  { id: 'BRG-004', name: 'Brigada Beta 2', type: ResourceType.BRIGADE, status: OperationalStatus.ON_SITE, location: { latitude: -23.5509013, longitude: -46.7189684 } },
  
  // Base Gamma
  { id: 'AIR-002', name: 'Helicóptero Gamma 1', type: ResourceType.AIRCRAFT, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5609013, longitude: -46.7189684 } },
  { id: 'AIR-003', name: 'Avião Gamma 1', type: ResourceType.AIRCRAFT, status: OperationalStatus.MAINTENANCE, location: { latitude: -23.5609013, longitude: -46.7189684 } },
  { id: 'TRK-006', name: 'Caminhão Gamma 1', type: ResourceType.TRUCK, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5609013, longitude: -46.7189684 } },
  { id: 'VEH-002', name: 'Veículo 4x4 Gamma 1', type: ResourceType.VEHICLE_4X4, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5609013, longitude: -46.7189684 } },
  { id: 'BRG-005', name: 'Brigada Gamma 1', type: ResourceType.BRIGADE, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5609013, longitude: -46.7189684 } },
  
  // Base Delta
  { id: 'TRK-007', name: 'Caminhão Delta 1', type: ResourceType.TRUCK, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5409013, longitude: -46.7289684 } },
  { id: 'TRK-008', name: 'Caminhão Delta 2', type: ResourceType.TRUCK, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5409013, longitude: -46.7289684 } },
  { id: 'BRG-006', name: 'Brigada Delta 1', type: ResourceType.BRIGADE, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5409013, longitude: -46.7289684 } },
  { id: 'BRG-007', name: 'Brigada Delta 2', type: ResourceType.BRIGADE, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5409013, longitude: -46.7289684 } },
  { id: 'BRG-008', name: 'Brigada Delta 3', type: ResourceType.BRIGADE, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5409013, longitude: -46.7289684 } },
  
  // Base Epsilon
  { id: 'TRK-009', name: 'Caminhão Epsilon 1', type: ResourceType.TRUCK, status: OperationalStatus.ON_SITE, location: { latitude: -23.5659013, longitude: -46.7289684 } },
  { id: 'TRK-010', name: 'Caminhão Epsilon 2', type: ResourceType.TRUCK, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5659013, longitude: -46.7289684 } },
  { id: 'AIR-004', name: 'Helicóptero Epsilon 1', type: ResourceType.AIRCRAFT, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5659013, longitude: -46.7289684 } },
  { id: 'VEH-003', name: 'Veículo 4x4 Epsilon 1', type: ResourceType.VEHICLE_4X4, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5659013, longitude: -46.7289684 } },
  { id: 'VEH-004', name: 'Veículo 4x4 Epsilon 2', type: ResourceType.VEHICLE_4X4, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5659013, longitude: -46.7289684 } },
  
  // Base Zeta
  { id: 'TRK-011', name: 'Caminhão Zeta 1', type: ResourceType.TRUCK, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5409013, longitude: -46.7389684 } },
  { id: 'BRG-009', name: 'Brigada Zeta 1', type: ResourceType.BRIGADE, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5409013, longitude: -46.7389684 } },
  { id: 'BRG-010', name: 'Brigada Zeta 2', type: ResourceType.BRIGADE, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5409013, longitude: -46.7389684 } },
  
  // Base Eta
  { id: 'TRK-012', name: 'Caminhão Eta 1', type: ResourceType.TRUCK, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5509013, longitude: -46.7489684 } },
  { id: 'TRK-013', name: 'Caminhão Eta 2', type: ResourceType.TRUCK, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5509013, longitude: -46.7489684 } },
  { id: 'AIR-005', name: 'Helicóptero Eta 1', type: ResourceType.AIRCRAFT, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5509013, longitude: -46.7489684 } },
  { id: 'BRG-011', name: 'Brigada Eta 1', type: ResourceType.BRIGADE, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5509013, longitude: -46.7489684 } },
  
  // Base Theta
  { id: 'TRK-014', name: 'Caminhão Theta 1', type: ResourceType.TRUCK, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5609013, longitude: -46.7489684 } },
  { id: 'VEH-005', name: 'Veículo 4x4 Theta 1', type: ResourceType.VEHICLE_4X4, status: OperationalStatus.DISPATCHED, location: { latitude: -23.5609013, longitude: -46.7489684 } },
  { id: 'BRG-012', name: 'Brigada Theta 1', type: ResourceType.BRIGADE, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5609013, longitude: -46.7489684 } },
  { id: 'BRG-013', name: 'Brigada Theta 2', type: ResourceType.BRIGADE, status: OperationalStatus.AVAILABLE, location: { latitude: -23.5609013, longitude: -46.7489684 } },
];
