'use client';

import { createContext, useContext, useState, ReactNode } from 'react';

export interface MapFiltersState {
  focos: boolean;
  recursosDisponiveis: boolean;
  recursosEmUso: boolean;
  bases: boolean;
  basesSubfilters: {
    avioes: boolean;
    helicopteros: boolean;
    caminhoes: boolean;
    quatroXQuatro: boolean;
  };
  fazendas: boolean;
  ups: boolean;
}

interface MapFiltersContextValue {
  filters: MapFiltersState;
  updateFilter: (key: keyof MapFiltersState, value: boolean) => void;
  updateBaseSubfilter: (key: keyof MapFiltersState['basesSubfilters'], value: boolean) => void;
}

const MapFiltersContext = createContext<MapFiltersContextValue | undefined>(undefined);

export function MapFiltersProvider({ children }: { children: ReactNode }) {
  const [filters, setFilters] = useState<MapFiltersState>({
    focos: true,
    recursosDisponiveis: true,
    recursosEmUso: false,
    bases: true,
    basesSubfilters: {
      avioes: true,
      helicopteros: true,
      caminhoes: true,
      quatroXQuatro: true,
    },
    fazendas: false,
    ups: false,
  });

  const updateFilter = (key: keyof MapFiltersState, value: boolean) => {
    setFilters(prev => ({
      ...prev,
      [key]: value,
    }));
  };

  const updateBaseSubfilter = (key: keyof MapFiltersState['basesSubfilters'], value: boolean) => {
    setFilters(prev => ({
      ...prev,
      basesSubfilters: {
        ...prev.basesSubfilters,
        [key]: value,
      },
    }));
  };

  return (
    <MapFiltersContext.Provider value={{ filters, updateFilter, updateBaseSubfilter }}>
      {children}
    </MapFiltersContext.Provider>
  );
}

export function useMapFilters() {
  const context = useContext(MapFiltersContext);
  if (!context) {
    throw new Error('useMapFilters must be used within MapFiltersProvider');
  }
  return context;
}
