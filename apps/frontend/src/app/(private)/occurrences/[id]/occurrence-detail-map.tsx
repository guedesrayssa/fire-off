'use client';

import { AdvancedMarker, Map, useMap } from '@vis.gl/react-google-maps';
import { useEffect } from 'react';
import type {
  BaseHighlight,
  OccurrenceDetailRecord,
  ResourceAssignment,
} from './detail-utils';
import { defaultRestrictions } from '@/components/ui/map';

type OccurrenceDetailMapProps = {
  occurrence: OccurrenceDetailRecord;
  bases: BaseHighlight[];
  resources: ResourceAssignment[];
};

function FitBounds({
  occurrence,
  bases,
  resources,
}: OccurrenceDetailMapProps) {
  const map = useMap();

  useEffect(() => {
    if (!map || typeof google === 'undefined') {
      return;
    }

    const bounds = new google.maps.LatLngBounds();
    bounds.extend(occurrence.location);

    for (const base of bases) {
      bounds.extend(base.location);
    }

    for (const resource of resources) {
      if (resource.location) {
        bounds.extend(resource.location);
      }
    }

    map.fitBounds(bounds, 80);

    if (bases.length === 0 && resources.length === 0) {
      map.setCenter(occurrence.location);
      map.setZoom(11);
    }
  }, [map, occurrence, bases, resources]);

  return null;
}

function MarkerBadge({
  label,
  className,
}: {
  label: string;
  className: string;
}) {
  return (
    <div
      className={`flex h-10 min-w-10 items-center justify-center rounded-full border px-2 text-[0.72rem] font-bold shadow-lg ${className}`}
    >
      {label}
    </div>
  );
}

export function OccurrenceDetailMap({
  occurrence,
  bases,
  resources,
}: OccurrenceDetailMapProps) {
  return (
    <div className="h-[25rem] w-full overflow-hidden rounded-[1.2rem] border border-white/8 bg-[#16202C]">
      <Map
        mapId="occurrence-detail-map"
        defaultCenter={occurrence.location}
        defaultZoom={11}
        mapTypeId="satellite"
        disableDefaultUI={true}
        zoomControl={true}
        gestureHandling="greedy"
        restriction={defaultRestrictions}
      >
        <FitBounds
          occurrence={occurrence}
          bases={bases}
          resources={resources}
        />

        <AdvancedMarker position={occurrence.location}>
          <MarkerBadge
            label="OC"
            className="border-[#ff6363] bg-[#701f27] text-white"
          />
        </AdvancedMarker>

        {bases.map((base) => (
          <AdvancedMarker key={`base-${base.id}`} position={base.location}>
            <MarkerBadge
              label="BA"
              className={`${
                base.hasAllocated
                  ? 'border-[#3AFF8F] bg-[#0D3C2A] text-[#D2FFE4]'
                  : 'border-[#53B7FF] bg-[#1D324A] text-[#D6EEFF]'
              }`}
            />
          </AdvancedMarker>
        ))}

        {resources.map((resource) =>
          resource.location ? (
            <AdvancedMarker
              key={`resource-${resource.id}`}
              position={resource.location}
            >
              <MarkerBadge
                label={resource.source === 'allocated' ? 'AL' : 'SG'}
                className={`${
                  resource.source === 'allocated'
                    ? 'border-[#3AFF8F] bg-[#124530] text-[#D8FFE7]'
                    : 'border-[#FFC857] bg-[#4A3611] text-[#FFF1CC]'
                }`}
              />
            </AdvancedMarker>
          ) : null,
        )}
      </Map>
    </div>
  );
}
