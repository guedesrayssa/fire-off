'use client'

import { useEffect, useRef, useState } from 'react';
import { Map, AdvancedMarker, useMap } from '@vis.gl/react-google-maps';
import { MarkerClusterer, type Marker } from '@googlemaps/markerclusterer';
import { CustomMarkerClustererRenderer } from './marker-clusterer';
import { 
  defaultMapCenter, 
  defaultMapContainerStyle, 
  defaultRestrictions,
  defaultIncidents,
  defaultBases,
  severityConfig,
  toIncidentDisplay,
  toBaseStationDisplay,
  type IncidentDisplay,
  type BaseStationDisplay,
} from './default-config';
import { OccurrenceInfoWindow } from './occurrence-info-window';
import { BaseInfoWindow } from './base-info-window';
import Image from 'next/image';

export const MapComponent = () => {
  const map = useMap();
  const clusterer = useRef<MarkerClusterer | null>(null);
  const [selectedIncident, setSelectedIncident] = useState<IncidentDisplay | null>(null);
  const [selectedBase, setSelectedBase] = useState<BaseStationDisplay | null>(null);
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
        mapTypeId="satellite"
        disableDefaultUI={true}
        zoomControl={true}
        mapTypeControl={false}
        fullscreenControl={false}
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
            position={{ lat: base.location.latitude, lng: base.location.longitude }}
            onClick={() => {
              setSelectedBase(toBaseStationDisplay(base));
              setSelectedIncident(null); // Fecha a janela de ocorrências ao abrir a de bases
            }}
            ref={marker => setMarkerRef(marker, `base-${base.id}`)}
          >
            <Image 
              src='/map-elements/markers/base.svg' 
              alt={base.name || `Base ${base.id}`} 
              width={48} 
              height={48} 
            />
          </AdvancedMarker>
        ))}

        {defaultIncidents.map((incident) => (
          <AdvancedMarker
            key={`incident-${incident.id}`}
            position={{ lat: incident.centerLocation.latitude, lng: incident.centerLocation.longitude }}
            onClick={() => {
              setSelectedIncident(toIncidentDisplay(incident));
              setSelectedBase(null); // Fecha a janela de bases ao abrir a de ocorrências
            }}
            ref={marker => setMarkerRef(marker, `incident-${incident.id}`)}
          >
            <Image 
              src={severityConfig[incident.level as keyof typeof severityConfig].icon}
              alt={`Ocorrência ${incident.id} - Nível ${incident.level}`} 
              width={48} 
              height={48} 
            />
          </AdvancedMarker>
        ))}
      </Map>

      {selectedBase && (
        <BaseInfoWindow 
          baseDisplay={selectedBase}
          onClose={() => setSelectedBase(null)}
        />
      )}

      {selectedIncident && (
        <OccurrenceInfoWindow 
          incidentDisplay={selectedIncident}
          headerColor={severityConfig[selectedIncident.incident.level as keyof typeof severityConfig].color}
          onClose={() => setSelectedIncident(null)}
          onViewDetails={() => {
            console.log('Ver detalhes da ocorrência', selectedIncident.incident.id);
            // Adicione lógica para ver detalhes aqui
          }}
        />
      )}
    </div>
  )
};
