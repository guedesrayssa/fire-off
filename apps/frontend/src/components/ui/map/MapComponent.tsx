'use client'

import { GoogleMap, MarkerF, InfoWindowF } from "@react-google-maps/api";
import { useState } from "react";

export const defaultMapContainerStyle = {
  width: '100%',
  height: '100%',
  borderRadius: '15px 0px 0px 15px',
};

export const defaultMapCenter = {
  lat: -23.5559013,
  lng: -46.7339684
};

export const defaultMapZoom = 18;

export const defaultMapOptions = {
  tilt: 0,
  minZoom: 3,
  streetViewControl: false,
  tiltInteractionEnabled: false,
  keyboardShortcuts: false,
  rotateControl: false,

  zoomControl: true,
  mapTypeControl: true,
  fullscreenControl: true,
  disableDefaultUI: true,

  gestureHandling: 'auto',
  mapTypeId: 'satellite',

  restriction: {
    strictBounds: true,
    latLngBounds: {
      north: 85,
      south: -85,
      west: -180,
      east: 180
    },
  }
};

export const MapComponent = () => {
  const [selectedLocation, setSelectedLocation] = useState<any | null>(null);

  return (
    <div className="w-full h-full">
      <GoogleMap
        mapContainerStyle={defaultMapContainerStyle}
        center={defaultMapCenter}
        zoom={defaultMapZoom}
        options={defaultMapOptions}
      >
        <MarkerF
          position={{ lat: -23.5559013, lng: -46.7339684 }}
          onClick={e => setSelectedLocation(e)}
        />
        {selectedLocation && (
          <InfoWindowF
            anchor={selectedLocation}
            position={selectedLocation.latLng}
            zIndex={1}
            onCloseClick={() => setSelectedLocation(null)}
          >
            <div>
              <p>Testando</p>
            </div>
          </InfoWindowF>
        )}
      </GoogleMap>
    </div>
  )
};
