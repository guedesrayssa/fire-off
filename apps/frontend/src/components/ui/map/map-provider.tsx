"use client";

import { APIProvider } from '@vis.gl/react-google-maps';
import { MapComponent } from './map-component';
import { ReactNode } from 'react';

const GOOGLE_MAPS_API_KEY = process.env.NEXT_PUBLIC_GOOGLE_MAPS_API_KEY || '';

// Componente que renderiza apenas o mapa
export function MapProvider() {
  return <MapComponent />;
}

// Provider da API do Google Maps que deve envolver toda a página
export function GoogleMapsAPIProvider({ children }: { children: ReactNode }) {
  return (
    <APIProvider apiKey={GOOGLE_MAPS_API_KEY}>
      {children}
    </APIProvider>
  );
}
