export interface GeoPoint {
  latitude: number;
  longitude: number;
  altitude?: number;
}

export const geoPointToLatLng = (point: GeoPoint) => ({
  lat: point.latitude,
  lng: point.longitude,
});
