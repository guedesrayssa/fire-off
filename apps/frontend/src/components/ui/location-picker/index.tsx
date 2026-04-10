"use client";

import { AdvancedMarker, Map, type MapMouseEvent } from "@vis.gl/react-google-maps";
import { useState } from "react";
import { Icon } from "@/components/ui/icon";
import { defaultMapCenter, defaultRestrictions } from "@/components/ui/map/default-config";
import type { GeoPoint } from "@/types";

export type BaseMapOption = {
  id: string;
  name: string;
  location: GeoPoint;
};

export type LocationPickerProps = {
  mapId: string;
  selectedLocation?: GeoPoint;
  onSelectLocation: (location: GeoPoint) => void;
  markerColor?: "emerald" | "amber" | "red";
  // Props for resources page with base selection
  bases?: BaseMapOption[];
  selectedBaseId?: string;
  onSelectBase?: (baseId: string) => void;
};

type InputMode = "choice" | "map" | "coordinates";

function parseCoordinate(value: string): number | null {
  const normalized = value.replace(",", ".");
  const num = parseFloat(normalized);
  if (isNaN(num)) return null;
  return num;
}

function isValidLatitude(lat: number): boolean {
  return lat >= -90 && lat <= 90;
}

function isValidLongitude(lng: number): boolean {
  return lng >= -180 && lng <= 180;
}

function formatPoint(point?: GeoPoint) {
  if (!point) return "Nenhuma localizacao selecionada";
  return `${point.latitude.toFixed(5)}, ${point.longitude.toFixed(5)}`;
}

const fieldClassName =
  "w-full rounded-3xl border border-gray-700/50 bg-[#202C3F] px-4 py-3 text-sm text-gray-200 placeholder:text-gray-400 focus:border-emerald-500/50 focus:outline-none focus:ring-1 focus:ring-emerald-500/50";

export function LocationPicker({
  mapId,
  selectedLocation,
  onSelectLocation,
  markerColor = "emerald",
  bases,
  selectedBaseId,
  onSelectBase,
}: LocationPickerProps) {
  const [mode, setMode] = useState<InputMode>("choice");
  const [latInput, setLatInput] = useState(selectedLocation?.latitude.toString() ?? "");
  const [lngInput, setLngInput] = useState(selectedLocation?.longitude.toString() ?? "");
  const [coordError, setCoordError] = useState("");

  const markerColorClass = {
    emerald: "bg-emerald-500",
    amber: "bg-amber-500",
    red: "bg-red-500",
  }[markerColor];

  function handleMapClick(event: MapMouseEvent) {
    if (!event.detail.latLng) return;

    const location = {
      latitude: event.detail.latLng.lat,
      longitude: event.detail.latLng.lng,
    };
    onSelectLocation(location);
    setLatInput(location.latitude.toString());
    setLngInput(location.longitude.toString());
  }

  function handleCoordinateChange(latStr: string, lngStr: string) {
    setLatInput(latStr);
    setLngInput(lngStr);
    setCoordError("");

    const lat = parseCoordinate(latStr);
    const lng = parseCoordinate(lngStr);

    if (lat === null && latStr.trim() !== "") {
      setCoordError("Latitude invalida");
      return;
    }
    if (lng === null && lngStr.trim() !== "") {
      setCoordError("Longitude invalida");
      return;
    }

    if (lat !== null && !isValidLatitude(lat)) {
      setCoordError("Latitude deve estar entre -90 e 90");
      return;
    }
    if (lng !== null && !isValidLongitude(lng)) {
      setCoordError("Longitude deve estar entre -180 e 180");
      return;
    }

    if (lat !== null && lng !== null) {
      onSelectLocation({ latitude: lat, longitude: lng });
    }
  }

  function switchToMode(newMode: InputMode) {
    if (selectedLocation) {
      setLatInput(selectedLocation.latitude.toString());
      setLngInput(selectedLocation.longitude.toString());
    }
    setCoordError("");
    setMode(newMode);
  }

  if (mode === "choice") {
    return (
      <div className="mt-5 rounded-[18px] border border-white/10 bg-[#182334] p-8">
        <p className="text-center text-sm font-medium text-white/75">
          Como voce prefere preencher a localizacao?
        </p>

        <div className="mt-6 flex flex-col items-center justify-center gap-4 sm:flex-row">
          <button
            type="button"
            onClick={() => setMode("map")}
            className="flex w-full max-w-[200px] flex-col items-center gap-3 rounded-2xl border border-white/10 bg-[#243247] px-6 py-5 transition-all hover:border-emerald-500/40 hover:bg-emerald-500/10"
          >
            <Icon name="MapMarker1Solid" size={32} className="text-emerald-400" />
            <span className="text-sm font-semibold text-white">Selecionar no Mapa</span>
          </button>

          <button
            type="button"
            onClick={() => setMode("coordinates")}
            className="flex w-full max-w-[200px] flex-col items-center gap-3 rounded-2xl border border-white/10 bg-[#243247] px-6 py-5 transition-all hover:border-emerald-500/40 hover:bg-emerald-500/10"
          >
            <Icon name="PenToSquareSolid" size={32} className="text-emerald-400" />
            <span className="text-sm font-semibold text-white">Preencher Coordenadas</span>
          </button>
        </div>
      </div>
    );
  }

  return (
    <div className="mt-5">
      <div className="mb-4 flex items-center justify-between">
        <p className="text-sm text-white/75">
          {mode === "map"
            ? "Clique no mapa para selecionar a localizacao."
            : "Preencha a latitude e longitude manualmente."}
        </p>
        <button
          type="button"
          onClick={() => switchToMode(mode === "map" ? "coordinates" : "map")}
          className="inline-flex items-center gap-2 rounded-full border border-white/10 px-3 py-1.5 text-xs font-medium text-white/70 transition-colors hover:border-white/20 hover:text-white"
        >
          <Icon name={mode === "map" ? "PenToSquareSolid" : "MapMarker1Solid"} size={14} />
          {mode === "map" ? "Preencher coordenadas" : "Selecionar no mapa"}
        </button>
      </div>

      {mode === "map" && (
        <div className="overflow-hidden rounded-[18px] border border-white/10">
          <div className="h-90 w-full bg-[#182334]">
            <Map
              mapId={mapId}
              defaultZoom={11}
              defaultCenter={defaultMapCenter}
              mapTypeId="satellite"
              disableDefaultUI={true}
              zoomControl={true}
              streetViewControl={false}
              fullscreenControl={false}
              mapTypeControl={false}
              gestureHandling="greedy"
              restriction={defaultRestrictions}
              onClick={handleMapClick}
            >
              {/* Base markers for resources page */}
              {bases && !selectedLocation &&
                bases.map((base) => (
                  <AdvancedMarker
                    key={base.id}
                    position={{ lat: base.location.latitude, lng: base.location.longitude }}
                    onClick={() => onSelectBase?.(base.id)}
                  >
                    <div
                      className={`rounded-full border px-3 py-1 text-xs font-semibold shadow-lg ${
                        selectedBaseId === base.id
                          ? "border-emerald-400 bg-emerald-500 text-slate-950"
                          : "border-white/20 bg-[#243247] text-white"
                      }`}
                    >
                      {base.name}
                    </div>
                  </AdvancedMarker>
                ))}

              {/* Selected location marker */}
              {selectedLocation && (
                <AdvancedMarker
                  position={{ lat: selectedLocation.latitude, lng: selectedLocation.longitude }}
                >
                  <div className={`flex h-6 w-6 items-center justify-center rounded-full border-2 border-white ${markerColorClass} shadow-lg`}>
                    <div className="h-2.5 w-2.5 rounded-full bg-slate-950" />
                  </div>
                </AdvancedMarker>
              )}
            </Map>
          </div>
        </div>
      )}

      {mode === "coordinates" && (
        <div className="rounded-[18px] border border-white/10 bg-[#182334] p-6">
          <div className="grid gap-4 sm:grid-cols-2">
            <div>
              <label className="text-sm font-semibold text-gray-300">Latitude</label>
              <input
                type="text"
                value={latInput}
                onChange={(e) => handleCoordinateChange(e.target.value, lngInput)}
                placeholder="Ex: -23.55052"
                className={`${fieldClassName} mt-2`}
              />
              <p className="mt-1.5 text-xs text-white/40">Entre -90 e 90. Use ponto ou virgula.</p>
            </div>

            <div>
              <label className="text-sm font-semibold text-gray-300">Longitude</label>
              <input
                type="text"
                value={lngInput}
                onChange={(e) => handleCoordinateChange(latInput, e.target.value)}
                placeholder="Ex: -46.63331"
                className={`${fieldClassName} mt-2`}
              />
              <p className="mt-1.5 text-xs text-white/40">Entre -180 e 180. Use ponto ou virgula.</p>
            </div>
          </div>

          {coordError && (
            <p className="mt-3 text-sm text-red-400">{coordError}</p>
          )}
        </div>
      )}

      {/* Base selection list for resources page in coordinates mode */}
      {mode === "coordinates" && bases && bases.length > 0 && (
        <div className="mt-5 rounded-2xl border border-white/8 bg-[#202C3F] p-4">
          <div className="flex items-center justify-between gap-3">
            <div>
              <p className="text-sm font-semibold text-white">Bases disponiveis</p>
              <p className="mt-1 text-sm text-white/55">
                Selecione a base vinculada ao recurso.
              </p>
            </div>
            <span className="rounded-full border border-white/10 px-3 py-1 text-xs font-semibold uppercase tracking-[0.16em] text-white/50">
              {bases.length} bases
            </span>
          </div>

          <div className="mt-4 grid gap-3 md:grid-cols-2">
            {bases.map((base) => (
              <label
                key={base.id}
                className={`flex cursor-pointer items-start gap-3 rounded-[15px] border px-4 py-3 transition-colors ${
                  selectedBaseId === base.id
                    ? "border-emerald-500/40 bg-emerald-500/10"
                    : "border-white/10 bg-[#243247] hover:border-white/20"
                }`}
              >
                <input
                  type="radio"
                  name="linked-base"
                  checked={selectedBaseId === base.id}
                  onChange={() => onSelectBase?.(base.id)}
                  className="mt-1 h-4 w-4 accent-emerald-500"
                />
                <span className="min-w-0">
                  <span className="block text-sm font-semibold text-white">{base.name}</span>
                  <span className="mt-1 block text-xs text-white/50">
                    {formatPoint(base.location)}
                  </span>
                </span>
              </label>
            ))}
          </div>
        </div>
      )}

      {/* Selected location display */}
      <div className="mt-5 rounded-2xl border border-white/8 bg-[#202C3F] px-4 py-4">
        <p className="text-sm font-semibold text-white">Localizacao selecionada</p>
        <p className="mt-2 text-sm text-white/60">{formatPoint(selectedLocation)}</p>
      </div>
    </div>
  );
}
