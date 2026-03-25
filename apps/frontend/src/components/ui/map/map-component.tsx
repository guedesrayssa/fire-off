'use client';

import { useEffect, useRef, useState } from 'react';
import { useRouter } from 'next/navigation';
import { Map, AdvancedMarker, useMap, Pin } from '@vis.gl/react-google-maps';
import { MarkerClusterer, type Marker } from '@googlemaps/markerclusterer';
import { CustomMarkerClustererRenderer } from './marker-clusterer';
import {
  defaultMapCenter,
  defaultMapContainerStyle,
  defaultRestrictions,
  defaultIncidents,
  defaultBases,
  defaultResources,
  defaultBaseIncidentConnections,
  severityConfig,
  toIncidentDisplay,
  toBaseStationDisplay,
  type IncidentDisplay,
  type BaseStationDisplay,
} from './default-config';
import { IncidentInfoWindow } from './incident-info-window';
import { BaseInfoWindow } from './base-info-window';
import { SearchLocationInfoWindow } from './search-location-info-window';
import { useMapFilters } from './map-filters-context';
import { useMapSearch } from '@/contexts/map-search-context';
import { ResourceType, OperationalStatus } from '@/types';
import Image from 'next/image';

export const MapComponent = () => {
  const router = useRouter();
  const map = useMap();
  const clusterer = useRef<MarkerClusterer | null>(null);
  const connectionLines = useRef<google.maps.Polyline[]>([]);
  const [selectedIncident, setSelectedIncident] =
    useState<IncidentDisplay | null>(null);
  const [selectedBase, setSelectedBase] = useState<BaseStationDisplay | null>(
    null,
  );
  const [markers, setMarkers] = useState<{ [key: string]: Marker }>({});
  const { filters } = useMapFilters();
  const { searchLocation, setSearchLocation } = useMapSearch();
  const [showSearchLocation, setShowSearchLocation] = useState(false);

  const setMarkerRef = (marker: Marker | null, key: string) => {
    if (marker && markers[key]) return;
    if (!marker && !markers[key]) return;

    setMarkers((prev) => {
      if (marker) {
        return { ...prev, [key]: marker };
      } else {
        const newMarkers = { ...prev };
        delete newMarkers[key];
        return newMarkers;
      }
    });
  };

  const shouldShowBase = (baseId: string): boolean => {
    if (!filters.bases) return false;

    const anySubfilterActive =
      filters.basesSubfilters.avioes ||
      filters.basesSubfilters.helicopteros ||
      filters.basesSubfilters.caminhoes ||
      filters.basesSubfilters.quatroXQuatro;

    if (!anySubfilterActive) return true;

    const baseResources = defaultResources.filter(
      (resource) =>
        resource.location?.latitude ===
          defaultBases.find((b) => b.id === baseId)?.location.latitude &&
        resource.location?.longitude ===
          defaultBases.find((b) => b.id === baseId)?.location.longitude &&
        resource.status === OperationalStatus.AVAILABLE,
    );

    const hasAircraft =
      filters.basesSubfilters.avioes || filters.basesSubfilters.helicopteros;
    const hasTruck = filters.basesSubfilters.caminhoes;
    const has4x4 = filters.basesSubfilters.quatroXQuatro;

    const baseHasAircraft =
      hasAircraft &&
      baseResources.some((r) => r.type === ResourceType.AIRCRAFT);
    const baseHasTruck =
      hasTruck && baseResources.some((r) => r.type === ResourceType.TRUCK);
    const baseHas4x4 =
      has4x4 && baseResources.some((r) => r.type === ResourceType.VEHICLE_4X4);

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

  useEffect(() => {
    if (!map) return;

    connectionLines.current.forEach((line) => line.setMap(null));
    connectionLines.current = [];

    const nextLines = defaultBaseIncidentConnections
      .map((connection) => {
        const base = defaultBases.find((item) => item.id === connection.baseId);
        const incident = defaultIncidents.find(
          (item) => item.id === connection.incidentId,
        );

        if (!base || !incident) return null;
        if (!filters.focos) return null;
        if (!shouldShowBase(base.id)) return null;

        const incidentColor =
          severityConfig[incident.level as keyof typeof severityConfig].color;

        return new google.maps.Polyline({
          map,
          geodesic: true,
          path: [
            { lat: base.location.latitude, lng: base.location.longitude },
            {
              lat: incident.centerLocation.latitude,
              lng: incident.centerLocation.longitude,
            },
          ],
          strokeColor: incidentColor,
          strokeOpacity: 0.9,
          strokeWeight: 7,
          clickable: false,
          zIndex: 1,
        });
      })
      .filter((line): line is google.maps.Polyline => line !== null);

    connectionLines.current = nextLines;

    return () => {
      connectionLines.current.forEach((line) => line.setMap(null));
      connectionLines.current = [];
    };
  }, [map, filters]);

  useEffect(() => {
    if (!searchLocation || !map) return;

    const searchLat = searchLocation.location.lat;
    const searchLng = searchLocation.location.lng;

    const matchingBase = defaultBases.find((base) => {
      const latDiff = Math.abs(base.location.latitude - searchLat);
      const lngDiff = Math.abs(base.location.longitude - searchLng);
      return latDiff < 0.001 && lngDiff < 0.001;
    });

    if (matchingBase) {
      setSelectedBase(toBaseStationDisplay(matchingBase));
      setSelectedIncident(null);
      setShowSearchLocation(false);
    } else {
      const matchingIncident = defaultIncidents.find((incident) => {
        const latDiff = Math.abs(incident.centerLocation.latitude - searchLat);
        const lngDiff = Math.abs(incident.centerLocation.longitude - searchLng);
        return latDiff < 0.001 && lngDiff < 0.001;
      });

      if (matchingIncident) {
        setSelectedIncident(toIncidentDisplay(matchingIncident));
        setSelectedBase(null);
        setShowSearchLocation(false);
      } else {
        setSelectedBase(null);
        setSelectedIncident(null);
        setShowSearchLocation(true);
      }
    }

    map.panTo({ lat: searchLat, lng: searchLng });
    map.setZoom(15);
  }, [searchLocation, map]);

  return (
    <div className="w-full h-full relative" style={defaultMapContainerStyle}>
      <Map
        mapId="fireoff-map"
        defaultZoom={15}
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
          .filter((base) => shouldShowBase(base.id))
          .map((base) => (
            <AdvancedMarker
              key={`base-${base.id}`}
              position={{
                lat: base.location.latitude,
                lng: base.location.longitude,
              }}
              onClick={() => {
                setSelectedBase(toBaseStationDisplay(base));
                setSelectedIncident(null);
                setShowSearchLocation(false);
              }}
              ref={(marker) => setMarkerRef(marker, `base-${base.id}`)}
            >
              <Image
                src="/map-elements/markers/base.svg"
                alt={base.name || `Base ${base.id}`}
                width={48}
                height={48}
              />
            </AdvancedMarker>
          ))}

        {filters.focos &&
          defaultIncidents.map((incident) => (
            <AdvancedMarker
              key={`incident-${incident.id}`}
              position={{
                lat: incident.centerLocation.latitude,
                lng: incident.centerLocation.longitude,
              }}
              onClick={() => {
                setSelectedIncident(toIncidentDisplay(incident));
                setSelectedBase(null);
                setShowSearchLocation(false);
              }}
              ref={(marker) => setMarkerRef(marker, `incident-${incident.id}`)}
            >
              <Image
                src={
                  severityConfig[incident.level as keyof typeof severityConfig]
                    .icon
                }
                alt={`Ocorrência ${incident.id} - Nível ${incident.level}`}
                width={48}
                height={48}
              />
            </AdvancedMarker>
          ))}

        {showSearchLocation && searchLocation && (
          <AdvancedMarker
            key="search-location"
            position={{
              lat: searchLocation.location.lat,
              lng: searchLocation.location.lng,
            }}
            onClick={() => {
              setShowSearchLocation(true);
              setSelectedBase(null);
              setSelectedIncident(null);
            }}
          >
            <Pin />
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
        <IncidentInfoWindow
          incidentDisplay={selectedIncident}
          headerColor={
            severityConfig[
              selectedIncident.incident.level as keyof typeof severityConfig
            ].color
          }
          onClose={() => setSelectedIncident(null)}
          onViewDetails={() => {
            router.push(`/occurrences/${selectedIncident.incident.id}`);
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
  );
};
