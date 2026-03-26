"use client";

import { useEffect, useRef, useState } from "react";
import { useRouter } from "next/navigation";
import { Map, AdvancedMarker, useMap, Pin } from "@vis.gl/react-google-maps";
import { MarkerClusterer, type Marker } from "@googlemaps/markerclusterer";
import { CustomMarkerClustererRenderer } from "./marker-clusterer";
import {
  defaultMapCenter,
  defaultMapContainerStyle,
  defaultRestrictions,
  severityConfig,
  toIncidentDisplay,
  toBaseStationDisplay,
  type IncidentDisplay,
  type BaseStationDisplay,
} from "./default-config";
import { incidentService } from "@/services/incident.service";
import { baseService } from "@/services/base.service";
import { resourceService } from "@/services/resource.service";
import {
  IncidentResponseDTO,
  BaseStationResponseDTO,
  ResourceResponseDTO,
} from "@/types";
import { IncidentInfoWindow } from "./incident-info-window";
import { BaseInfoWindow } from "./base-info-window";
import { SearchLocationInfoWindow } from "./search-location-info-window";
import { useMapFilters } from "./map-filters-context";
import { useMapSearch } from "@/contexts/map-search-context";
import { ResourceType, OperationalStatus } from "@/types";
import Image from "next/image";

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

  const [incidents, setIncidents] = useState<IncidentResponseDTO[]>([]);
  const [bases, setBases] = useState<BaseStationResponseDTO[]>([]);
  const [resources, setResources] = useState<ResourceResponseDTO[]>([]);

  useEffect(() => {
    async function fetchMapData() {
      try {
        const [activeIncidents, allBases, allResources] = await Promise.all([
          incidentService.findAllActive(),
          baseService.findAll(),
          resourceService.findAll(),
        ]);
        setIncidents(activeIncidents);
        setBases(allBases);
        setResources(allResources);
      } catch (err) {
        console.error("Falha ao carregar dados do mapa:", err);
      }
    }
    fetchMapData();
  }, []);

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

    const baseResources = resources.filter(
      (resource) =>
        resource.baseStationId === baseId &&
        resource.status === OperationalStatus.AVAILABLE,
    );

    const hasAircraft =
      filters.basesSubfilters.avioes || filters.basesSubfilters.helicopteros;
    const hasTruck = filters.basesSubfilters.caminhoes;
    const has4x4 = filters.basesSubfilters.quatroXQuatro;

    const baseHasAircraft =
      hasAircraft &&
      baseResources.some((r) => r.type === ResourceType.AIRPLANE || r.type === ResourceType.HELICOPTER);
    const baseHasTruck =
      hasTruck && baseResources.some((r) => r.type === ResourceType.WATER_TRUCK);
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

    const nextLines: google.maps.Polyline[] = [];
    incidents.forEach((incident) => {});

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

    const matchingBase = bases.find((base) => {
      const latDiff = Math.abs((base.latitude || 0) - searchLat);
      const lngDiff = Math.abs((base.longitude || 0) - searchLng);
      return latDiff < 0.001 && lngDiff < 0.001;
    });

    if (matchingBase) {
      setSelectedBase(toBaseStationDisplay(matchingBase, resources));
      setSelectedIncident(null);
      setShowSearchLocation(false);
    } else {
      const matchingIncident = incidents.find((incident) => {
        const latDiff = Math.abs(incident.latitude - searchLat);
        const lngDiff = Math.abs(incident.longitude - searchLng);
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
        {bases
          .filter((base) => shouldShowBase(base.id))
          .map((base) => (
            <AdvancedMarker
              key={`base-${base.id}`}
              position={{
                lat: base.latitude || 0,
                lng: base.longitude || 0,
              }}
              onClick={() => {
                setSelectedBase(toBaseStationDisplay(base, resources));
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
          incidents.map((incident) => (
            <AdvancedMarker
              key={`incident-${incident.id}`}
              position={{
                lat: incident.latitude,
                lng: incident.longitude,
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
                    .icon || severityConfig[1].icon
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
            router.push(`/incidents/${selectedIncident.incident.id}`);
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
