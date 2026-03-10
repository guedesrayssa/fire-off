'use client';

import { createContext, useContext, useState, useEffect, ReactNode } from 'react';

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

const FILTERS_STORAGE_KEY = 'map-filters-state';

const defaultFilters: MapFiltersState = {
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
};

export function MapFiltersProvider({ children }: { children: ReactNode }) {
  const [filters, setFilters] = useState<MapFiltersState>(defaultFilters);
  const [isInitialized, setIsInitialized] = useState(false);

  // Carregar estado do localStorage na montagem
  useEffect(() => {
    try {
      const savedFilters = localStorage.getItem(FILTERS_STORAGE_KEY);
      
      if (savedFilters) {
        const parsed = JSON.parse(savedFilters);
        setFilters(parsed);
      }
    } catch (error) {
      console.error('Error loading filters from localStorage:', error);
    } finally {
      setIsInitialized(true);
    }
  }, []);

  // Salvar filtros no localStorage quando mudarem
  useEffect(() => {
    if (!isInitialized) return;
    
    try {
      localStorage.setItem(FILTERS_STORAGE_KEY, JSON.stringify(filters));
    } catch (error) {
      console.error('Error saving filters to localStorage:', error);
    }
  }, [filters, isInitialized]);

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
