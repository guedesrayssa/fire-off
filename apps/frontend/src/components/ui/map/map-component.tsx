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
  defaultResources,
  severityConfig,
  toIncidentDisplay,
  toBaseStationDisplay,
  type IncidentDisplay,
  type BaseStationDisplay,
} from './default-config';
import { OccurrenceInfoWindow } from './occurrence-info-window';
import { BaseInfoWindow } from './base-info-window';
import { useMapFilters } from './map-filters-context';
import { ResourceType, OperationalStatus } from '@/types';
import Image from 'next/image';

export const MapComponent = () => {
  const map = useMap();
  const clusterer = useRef<MarkerClusterer | null>(null);
  const [selectedIncident, setSelectedIncident] = useState<IncidentDisplay | null>(null);
  const [selectedBase, setSelectedBase] = useState<BaseStationDisplay | null>(null);
  const [markers, setMarkers] = useState<{ [key: string]: Marker }>({});
  const { filters } = useMapFilters();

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

  // Função para verificar se uma base deve ser exibida com base nos subfiltros
  const shouldShowBase = (baseId: string): boolean => {
    if (!filters.bases) return false;

    // Verifica se algum subfiltro está ativo
    const anySubfilterActive = 
      filters.basesSubfilters.avioes ||
      filters.basesSubfilters.helicopteros ||
      filters.basesSubfilters.caminhoes ||
      filters.basesSubfilters.quatroXQuatro;

    // Se nenhum subfiltro está ativo, mostra todas as bases
    if (!anySubfilterActive) return true;

    // Se algum subfiltro está ativo, verifica se a base tem os recursos dos tipos selecionados
    const baseResources = defaultResources.filter(
      resource => 
        resource.location?.latitude === defaultBases.find(b => b.id === baseId)?.location.latitude &&
        resource.location?.longitude === defaultBases.find(b => b.id === baseId)?.location.longitude &&
        resource.status === OperationalStatus.AVAILABLE
    );

    const hasAircraft = filters.basesSubfilters.avioes || filters.basesSubfilters.helicopteros;
    const hasTruck = filters.basesSubfilters.caminhoes;
    const has4x4 = filters.basesSubfilters.quatroXQuatro;

    const baseHasAircraft = hasAircraft && baseResources.some(r => r.type === ResourceType.AIRCRAFT);
    const baseHasTruck = hasTruck && baseResources.some(r => r.type === ResourceType.TRUCK);
    const baseHas4x4 = has4x4 && baseResources.some(r => r.type === ResourceType.VEHICLE_4X4);

    return baseHasAircraft || baseHasTruck || baseHas4x4;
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
        {defaultBases
          .filter(base => shouldShowBase(base.id))
          .map((base) => (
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

        {filters.focos && defaultIncidents.map((incident) => (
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
