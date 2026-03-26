export interface ProductiveUnitResponseDTO {
  id: string;
  name: string;
  code: string;
  latitude: number;
  longitude: number;
  areaHectares: number;
  createdAt: string;
}

export interface CreateProductiveUnitRequestDTO {
  name: string;
  code: string;
  latitude: number;
  longitude: number;
  areaHectares: number;
}
