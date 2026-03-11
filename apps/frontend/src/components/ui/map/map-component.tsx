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
import { SearchLocationInfoWindow } from './search-location-info-window';
import { useMapFilters } from './map-filters-context';
import { useMapSearch } from '@/contexts/map-search-context';
import { ResourceType, OperationalStatus } from '@/types';
import Image from 'next/image';

export const MapComponent = () => {
  const map = useMap();
  const clusterer = useRef<MarkerClusterer | null>(null);
  const [selectedIncident, setSelectedIncident] = useState<IncidentDisplay | null>(null);
  const [selectedBase, setSelectedBase] = useState<BaseStationDisplay | null>(null);
  const [markers, setMarkers] = useState<{ [key: string]: Marker }>({});
  const { filters } = useMapFilters();
  const { searchLocation, setSearchLocation } = useMapSearch();
  const [showSearchLocation, setShowSearchLocation] = useState(false);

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

  // Efeito para processar localização de pesquisa
  useEffect(() => {
    if (!searchLocation || !map) return;

    const searchLat = searchLocation.location.lat;
    const searchLng = searchLocation.location.lng;

    // Verificar se a localização corresponde a uma base existente (tolerância de ~100m)
    const matchingBase = defaultBases.find(base => {
      const latDiff = Math.abs(base.location.latitude - searchLat);
      const lngDiff = Math.abs(base.location.longitude - searchLng);
      return latDiff < 0.001 && lngDiff < 0.001;
    });

    if (matchingBase) {
      // É uma base - mostrar info window da base
      setSelectedBase(toBaseStationDisplay(matchingBase));
      setSelectedIncident(null);
      setShowSearchLocation(false);
    } else {
      // Verificar se corresponde a um incidente
      const matchingIncident = defaultIncidents.find(incident => {
        const latDiff = Math.abs(incident.centerLocation.latitude - searchLat);
        const lngDiff = Math.abs(incident.centerLocation.longitude - searchLng);
        return latDiff < 0.001 && lngDiff < 0.001;
      });

      if (matchingIncident) {
        // É um incidente - mostrar info window do incidente
        setSelectedIncident(toIncidentDisplay(matchingIncident));
        setSelectedBase(null);
        setShowSearchLocation(false);
      } else {
        // Local genérico - mostrar marcador e info window customizado
        setSelectedBase(null);
        setSelectedIncident(null);
        setShowSearchLocation(true);
      }
    }

    // Mover câmera para a localização
    map.panTo({ lat: searchLat, lng: searchLng });
    map.setZoom(15);
  }, [searchLocation, map]);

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
                setShowSearchLocation(false);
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
              setShowSearchLocation(false);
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

        {/* Marcador de localização de pesquisa */}
        {showSearchLocation && searchLocation && (
          <AdvancedMarker
            key="search-location"
            position={{ lat: searchLocation.location.lat, lng: searchLocation.location.lng }}
            onClick={() => {
              setShowSearchLocation(true);
              setSelectedBase(null);
              setSelectedIncident(null);
            }}
          >
            <div className="relative">
              <svg className="w-12 h-12 text-emerald-500 drop-shadow-lg" fill="currentColor" viewBox="0 0 24 24">
                <path d="M12 2C8.13 2 5 5.13 5 9c0 5.25 7 13 7 13s7-7.75 7-13c0-3.87-3.13-7-7-7zm0 9.5c-1.38 0-2.5-1.12-2.5-2.5s1.12-2.5 2.5-2.5 2.5 1.12 2.5 2.5-1.12 2.5-2.5 2.5z"/>
              </svg>
            </div>
          </AdvancedMarker>
        )}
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

      {showSearchLocation && searchLocation && (
        <SearchLocationInfoWindow 
          location={searchLocation}
          onClose={() => {
            setShowSearchLocation(false);
            setSearchLocation(null);
          }}
        />
      )}
    </div>
  )
};
