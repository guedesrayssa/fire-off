'use client';

import { createContext, useContext, useState, ReactNode } from 'react';

export interface SearchLocation {
  placeId: string;
  name: string;
  address: string;
  location: {
    lat: number;
    lng: number;
  };
  types?: string[];
}

interface MapSearchContextType {
  searchLocation: SearchLocation | null;
  setSearchLocation: (location: SearchLocation | null) => void;
}

const MapSearchContext = createContext<MapSearchContextType | undefined>(undefined);

export function MapSearchProvider({ children }: { children: ReactNode }) {
  const [searchLocation, setSearchLocation] = useState<SearchLocation | null>(null);

  return (
    <MapSearchContext.Provider value={{ searchLocation, setSearchLocation }}>
      {children}
    </MapSearchContext.Provider>
  );
}

export function useMapSearch() {
  const context = useContext(MapSearchContext);
  if (context === undefined) {
    throw new Error('useMapSearch must be used within a MapSearchProvider');
  }
  return context;
}
