import { GeoPoint } from './geo';

/**
 * Fazenda - Propriedade individual onde ocorrências podem acontecer.
 * Corresponde a Farm.java no backend.
 */
export interface Farm {
  id: number;
  name: string;
  location?: GeoPoint;
  areaHectares?: number;
  registrationCode?: string;
  nucleusId?: number;
}
