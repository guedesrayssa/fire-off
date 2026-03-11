/**
 * Ponto geográfico com latitude, longitude e altitude opcional.
 * Corresponde a GeoPoint.java no backend.
 */
export interface GeoPoint {
  latitude: number;
  longitude: number;
  altitude?: number;
}

/**
 * Converte GeoPoint para formato usado pelo Google Maps
 */
export const geoPointToLatLng = (point: GeoPoint) => ({
  lat: point.latitude,
  lng: point.longitude,
});
