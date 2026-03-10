'use client'

import { useEffect, useRef, useState } from 'react';
import { Map, AdvancedMarker, useMap } from '@vis.gl/react-google-maps';
import { MarkerClusterer, type Marker } from '@googlemaps/markerclusterer';
import { CustomMarkerClustererRenderer } from './marker-clusterer';
import { 
  defaultMapCenter, 
  defaultMapContainerStyle, 
  defaultRestrictions,
  defaultOccurrences,
  defaultBases,
  severityConfig,
  type OccurrenceInfo 
} from './default-config';
import { OccurrenceInfoWindow } from './occurrence-info-window';
import Image from 'next/image';

export const MapComponent = () => {
  const map = useMap();
  const clusterer = useRef<MarkerClusterer | null>(null);
  const [selectedOccurrence, setSelectedOccurrence] = useState<OccurrenceInfo | null>(null);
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
    <div className="w-full h-full relative" style={defaultMapContainerStyle}>
      <Map
        mapId="fireoff-map"
        defaultZoom={13}
        defaultCenter={defaultMapCenter}
        defaultMapTypeId="satellite"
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
        {defaultBases.map((base) => (
          <AdvancedMarker
            key={`base-${base.id}`}
            position={{ lat: base.lat, lng: base.lng }}
            ref={marker => setMarkerRef(marker, `base-${base.id}`)}
          >
            <Image 
              src='/map-elements/markers/base.svg' 
              alt={base.name} 
              width={48} 
              height={48} 
            />
          </AdvancedMarker>
        ))}

        {defaultOccurrences.map((occurrence) => (
          <AdvancedMarker
            key={`occurrence-${occurrence.id}`}
            position={{ lat: occurrence.lat, lng: occurrence.lng }}
            onClick={() => setSelectedOccurrence(occurrence)}
            ref={marker => setMarkerRef(marker, `occurrence-${occurrence.id}`)}
          >
            <Image 
              src={severityConfig[occurrence.nivelSeveridade].icon}
              alt={`Ocorrência ${occurrence.id} - Nível ${occurrence.nivelSeveridade}`} 
              width={48} 
              height={48} 
            />
          </AdvancedMarker>
        ))}
      </Map>

      {selectedOccurrence && (
        <OccurrenceInfoWindow 
          occurrence={selectedOccurrence}
          headerColor={severityConfig[selectedOccurrence.nivelSeveridade].color}
          onClose={() => setSelectedOccurrence(null)}
          onViewDetails={() => {
            console.log('Ver detalhes da ocorrência', selectedOccurrence.id);
            // Adicione lógica para ver detalhes aqui
          }}
        />
      )}
    </div>
  )
};
