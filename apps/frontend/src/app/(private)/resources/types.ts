/**
 * DEPRECATED: Use os tipos do diretório @/types ao invés deste arquivo.
 * Este arquivo está mantido apenas para compatibilidade retroativa.
 */

import { ResourceType, OperationalStatus, Resource } from '@/types';

/**
 * @deprecated Use ResourceType do @/types
 */
export type ResourceTypeOld = "PLANE" | "HELICOPTER" | "TRUCK";

/**
 * @deprecated Use OperationalStatus do @/types
 */
export type ResourceStatus = "IN_USE" | "AVAILABLE" | "MAINTENANCE";

/**
 * @deprecated Tipo legado - use tipos adequados do @/types
 */
export type UF = "AC"|"AL"|"AP"|"AM"|"BA"|"CE"|"DF"|"ES"|"GO"|"MA"|"MT"|"MS"|"MG"|
  "PA"|"PB"|"PR"|"PE"|"PI"|"RJ"|"RN"|"RS"|"RO"|"RR"|"SC"|"SP"|"SE"|"TO";

/**
 * @deprecated Use Resource do @/types
 * Tipo legado para recursos - use o novo tipo Resource do @/types
 */
export type ResourceOld = {
  id: string;
  type: ResourceTypeOld;
  uf: UF;
  baseName: string;
  status: ResourceStatus;
};

// Re-exporta os novos tipos para facilitar migração
export { ResourceType, OperationalStatus, type Resource };

