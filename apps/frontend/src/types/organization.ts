import { GeoPoint } from './geo';

export interface Farm {
  id: number;
  name: string;
  location?: GeoPoint;
  areaHectares?: number;
  registrationCode?: string;
  nucleusId?: number;
}
