'use client'

import { useEffect, useRef, useState } from 'react';
import { Map, AdvancedMarker, useMap } from '@vis.gl/react-google-maps';
import { MarkerClusterer, type Marker } from '@googlemaps/markerclusterer';
import { CustomMarkerClustererRenderer } from './marker-clusterer';
import { defaultMapCenter, defaultMapContainerStyle, defaultRestrictions } from './default-config';
import Image from 'next/image';

const bases = [
  { id: 1, name: 'Base Central', lat: -23.5559013, lng: -46.7339684 },
  { id: 2, name: 'Base Norte', lat: -23.5509013, lng: -46.7289684 },
  { id: 3, name: 'Base Sul', lat: -23.5609013, lng: -46.7389684 },
  { id: 4, name: 'Base Leste', lat: -23.5559013, lng: -46.7239684 },
  { id: 5, name: 'Base Oeste', lat: -23.5559013, lng: -46.7439684 },
  { id: 6, name: 'Base Nordeste', lat: -23.5509013, lng: -46.7239684 },
  { id: 7, name: 'Base Noroeste', lat: -23.5509013, lng: -46.7439684 },
  { id: 8, name: 'Base Sudeste', lat: -23.5609013, lng: -46.7239684 },
  { id: 9, name: 'Base Sudoeste', lat: -23.5609013, lng: -46.7439684 },
  { id: 10, name: 'Base Próxima 1', lat: -23.5529013, lng: -46.7309684 },
  { id: 11, name: 'Base Próxima 2', lat: -23.5579013, lng: -46.7369684 },
  { id: 12, name: 'Base Próxima 3', lat: -23.5549013, lng: -46.7259684 },
  { id: 13, name: 'Base Próxima 4', lat: -23.5589013, lng: -46.7419684 },
  { id: 14, name: 'Base Próxima 5', lat: -23.5519013, lng: -46.7329684 },
  { id: 15, name: 'Base Próxima 6', lat: -23.5599013, lng: -46.7349684 },
]

export const MapComponent = () => {
  const map = useMap();
  const clusterer = useRef<MarkerClusterer | null>(null);
  const [selectedLocation, setSelectedLocation] = useState<{ lat: number, lng: number } | null>(null);
  const [markers, setMarkers] = useState<{ [key: string]: Marker }>({});

  const setMarkerRef = (marker: Marker | null, key: string) => {
    if (marker && markers[key]) return;
    if (!marker && !markers[key]) return;

    setMarkers(prev => {
      if (marker) {
        return { ...prev, [key]: marker };
      } else {
        const newMarkers = { ...prev };
        delete newMarkers[key];
        return newMarkers;
      }
    });
  };

  useEffect(() => {
    if (!map) return;
    if (!clusterer.current) {
      clusterer.current = new MarkerClusterer({ 
        map,
        renderer: new CustomMarkerClustererRenderer(),
      });
    }
  }, [map]);

  useEffect(() => {
    clusterer.current?.clearMarkers();
    clusterer.current?.addMarkers(Object.values(markers));
  }, [markers]);

  return (
    <div className="w-full h-full" style={defaultMapContainerStyle}>
      <Map
        mapId="fireoff-map"
        defaultZoom={13}
        defaultCenter={defaultMapCenter}
        mapTypeId="satellite"
        disableDefaultUI={true}
        zoomControl={true}
        mapTypeControl={true}
        fullscreenControl={true}
        streetViewControl={false}
        keyboardShortcuts={false}
        rotateControl={false}
        gestureHandling="auto"
        minZoom={3}
        defaultTilt={0}
        restriction={defaultRestrictions}
      >
        {bases.map((base) => (
          <AdvancedMarker
            key={base.id}
            position={{ lat: base.lat, lng: base.lng }}
            onClick={() => setSelectedLocation({ lat: base.lat, lng: base.lng })}
            ref={marker => setMarkerRef(marker, `base-${base.id}`)}
          >
            <Image src='/map-elements/markers/base.svg' alt={base.name} width={48} height={48} />
          </AdvancedMarker>
        ))}
      </Map>
    </div>
  )
};
