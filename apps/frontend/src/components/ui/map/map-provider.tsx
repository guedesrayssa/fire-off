import { APIProvider } from '@vis.gl/react-google-maps';
import { MapComponent } from './map-component';

const GOOGLE_MAPS_API_KEY = process.env.NEXT_PUBLIC_GOOGLE_MAPS_API_KEY || '';

export function MapProvider() {
  return (
    <APIProvider apiKey={GOOGLE_MAPS_API_KEY}>
      <MapComponent />
    </APIProvider>
  )
}