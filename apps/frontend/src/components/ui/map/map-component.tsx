'use client'

import { useEffect, useRef, useState } from 'react';
import { Map, AdvancedMarker, useMap } from '@vis.gl/react-google-maps';
import { MarkerClusterer, type Marker } from '@googlemaps/markerclusterer';
import { CustomMarkerClustererRenderer } from './marker-clusterer';
import { defaultMapCenter, defaultMapContainerStyle, defaultRestrictions } from './default-config';
import { OccurrenceInfoWindow, type OccurrenceInfo } from './occurrence-info-window';
import Image from 'next/image';

const occurrences: OccurrenceInfo[] = [
  { 
    id: 64328, 
    estado: 'SP', 
    nivelSeveridade: 4, 
    fazenda: 'Fazenda Boa Vista', 
    tempoAtividade: '10 min',
    recursos: { caminhoes: 5, avioes: 2 },
    basesSugeridas: [
      { nome: 'Base #XXXX', distancia: '5 Km' },
      { nome: 'Base #XXXX', distancia: '8 Km' }
    ],
    lat: -23.5559013, 
    lng: -46.7339684 
  },
  { 
    id: 64329, 
    estado: 'SP', 
    nivelSeveridade: 3, 
    fazenda: 'Fazenda Central', 
    tempoAtividade: '5 min',
    recursos: { caminhoes: 3, avioes: 1 },
    basesSugeridas: [
      { nome: 'Base #YYYY', distancia: '3 Km' },
      { nome: 'Base #ZZZZ', distancia: '6 Km' }
    ],
    lat: -23.5509013, 
    lng: -46.7289684 
  },
  { 
    id: 64330, 
    estado: 'SP', 
    nivelSeveridade: 5, 
    fazenda: 'Fazenda Sul', 
    tempoAtividade: '15 min',
    recursos: { caminhoes: 7, avioes: 3 },
    basesSugeridas: [
      { nome: 'Base #AAAA', distancia: '4 Km' },
      { nome: 'Base #BBBB', distancia: '7 Km' }
    ],
    lat: -23.5609013, 
    lng: -46.7389684 
  },
  { 
    id: 64331, 
    estado: 'SP', 
    nivelSeveridade: 2, 
    fazenda: 'Fazenda Leste', 
    tempoAtividade: '8 min',
    recursos: { caminhoes: 2, avioes: 1 },
    basesSugeridas: [
      { nome: 'Base #CCCC', distancia: '2 Km' },
      { nome: 'Base #DDDD', distancia: '5 Km' }
    ],
    lat: -23.5559013, 
    lng: -46.7239684 
  },
  { 
    id: 64332, 
    estado: 'SP', 
    nivelSeveridade: 4, 
    fazenda: 'Fazenda Oeste', 
    tempoAtividade: '12 min',
    recursos: { caminhoes: 4, avioes: 2 },
    basesSugeridas: [
      { nome: 'Base #EEEE', distancia: '6 Km' },
      { nome: 'Base #FFFF', distancia: '9 Km' }
    ],
    lat: -23.5559013, 
    lng: -46.7439684 
  },
];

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
        {occurrences.map((ocorrencia) => (
          <AdvancedMarker
            key={ocorrencia.id}
            position={{ lat: ocorrencia.lat, lng: ocorrencia.lng }}
            onClick={() => setSelectedOccurrence(ocorrencia)}
            ref={marker => setMarkerRef(marker, `ocorrencia-${ocorrencia.id}`)}
          >
            <Image src='/map-elements/markers/fire-level-04.svg' alt={`Ocorrência ${ocorrencia.id}`} width={48} height={48} />
          </AdvancedMarker>
        ))}
      </Map>

      {/* Info Window */}
      {selectedOccurrence && (
        <OccurrenceInfoWindow 
          occurrence={selectedOccurrence}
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
