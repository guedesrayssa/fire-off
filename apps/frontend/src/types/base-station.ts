export interface BaseStationResponseDTO {
  id: string;
  name: string;
  latitude: number;
  longitude: number;
  createdAt: string;
}

export interface CreateBaseStationRequestDTO {
  name: string;
  latitude: number;
  longitude: number;
}
