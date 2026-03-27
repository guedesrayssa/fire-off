"use client";

import { useEffect, useMemo, useState, useRef } from "react";
import Link from "next/link";
import { AdvancedMarker, Map, useMap } from "@vis.gl/react-google-maps";
import { toast } from "sonner";
import { GoogleMapsAPIProvider } from "@/contexts/map-context";
import { defaultRestrictions } from "@/components/ui/map";
import { incidentService } from "@/services/incident.service";
import { resourceService } from "@/services/resource.service";
import { baseService } from "@/services/base.service";
import { allocationService } from "@/services/allocation.service";
import { getMe } from "@/services/auth";
import { BaseStationResponseDTO, AllocationSuggestionDTO } from "@/types";
import {
  IncidentResponseDTO,
  IncidentStatus,
  ResourceResponseDTO,
  ResourceType,
  OperationalStatus,
  incidentStatusDisplayNames,
  resourceTypeDisplayNames,
  operationalStatusDisplayNames,
} from "@/types";
import {
  RiskLevelCard,
  type ResourcesConfig,
  type ResourceKey,
} from "@/components/algorithm/risk-level-card";
import { Button } from "@/components/ui/button";

const EMPTY_ALLOCATION: ResourcesConfig = {
  AIRPLANE: 0,
  HELICOPTER: 0,
  WATER_TRUCK: 0,
  VEHICLE_4X2: 0,
  UTILITY_VEHICLE: 0,
  VEHICLE_4X4: 0,
};

function getSuggestedAllocation(level: number): ResourcesConfig {
  const normalized = Math.max(1, Math.min(6, level));

  if (normalized === 1) {
    return {
      AIRPLANE: 0,
      HELICOPTER: 0,
      WATER_TRUCK: 1,
      VEHICLE_4X2: 1,
      UTILITY_VEHICLE: 0,
      VEHICLE_4X4: 0,
    };
  }

  if (normalized === 2) {
    return {
      AIRPLANE: 0,
      HELICOPTER: 0,
      WATER_TRUCK: 1,
      VEHICLE_4X2: 1,
      UTILITY_VEHICLE: 1,
      VEHICLE_4X4: 1,
    };
  }

  if (normalized === 3) {
    return {
      AIRPLANE: 0,
      HELICOPTER: 1,
      WATER_TRUCK: 2,
      VEHICLE_4X2: 1,
      UTILITY_VEHICLE: 1,
      VEHICLE_4X4: 1,
    };
  }

  if (normalized === 4) {
    return {
      AIRPLANE: 1,
      HELICOPTER: 1,
      WATER_TRUCK: 3,
      VEHICLE_4X2: 2,
      UTILITY_VEHICLE: 1,
      VEHICLE_4X4: 2,
    };
  }

  if (normalized === 5) {
    return {
      AIRPLANE: 1,
      HELICOPTER: 2,
      WATER_TRUCK: 4,
      VEHICLE_4X2: 2,
      UTILITY_VEHICLE: 2,
      VEHICLE_4X4: 3,
    };
  }

  return {
    AIRPLANE: 2,
    HELICOPTER: 2,
    WATER_TRUCK: 5,
    VEHICLE_4X2: 3,
    UTILITY_VEHICLE: 2,
    VEHICLE_4X4: 4,
  };
}

function mapResourceTypeToAllocationKey(type: ResourceType): ResourceKey {
  if (type === ResourceType.AIRPLANE) return "AIRPLANE";
  if (type === ResourceType.HELICOPTER) return "HELICOPTER";
  if (type === ResourceType.WATER_TRUCK) return "WATER_TRUCK";
  if (type === ResourceType.VEHICLE_4X2) return "VEHICLE_4X2";
  if (type === ResourceType.UTILITY_VEHICLE) return "UTILITY_VEHICLE";
  return "VEHICLE_4X4";
}

function mapResourceTypeStringToKey(resourceType: string): ResourceKey {
  const typeMap: Record<string, ResourceKey> = {
    AIRPLANE: "AIRPLANE",
    HELICOPTER: "HELICOPTER",
    WATER_TRUCK: "WATER_TRUCK",
    VEHICLE_4X2: "VEHICLE_4X2",
    UTILITY_VEHICLE: "UTILITY_VEHICLE",
    VEHICLE_4X4: "VEHICLE_4X4",
  };
  return typeMap[resourceType] || "VEHICLE_4X4";
}

function suggestionsToResourcesConfig(
  suggestions: AllocationSuggestionDTO[],
): ResourcesConfig {
  const config: ResourcesConfig = { ...EMPTY_ALLOCATION };
  suggestions.forEach((s) => {
    const key = mapResourceTypeStringToKey(s.resourceType);
    config[key] += s.suggestedQuantity;
  });
  return config;
}

function resourcesConfigEqual(a: ResourcesConfig, b: ResourcesConfig): boolean {
  return (
    a.AIRPLANE === b.AIRPLANE &&
    a.HELICOPTER === b.HELICOPTER &&
    a.WATER_TRUCK === b.WATER_TRUCK &&
    a.VEHICLE_4X2 === b.VEHICLE_4X2 &&
    a.UTILITY_VEHICLE === b.UTILITY_VEHICLE &&
    a.VEHICLE_4X4 === b.VEHICLE_4X4
  );
}

function calculateDistanceKm(
  latitudeA: number,
  longitudeA: number,
  latitudeB: number,
  longitudeB: number,
): number {
  const earthRadiusKm = 6371;
  const toRadians = (value: number) => (value * Math.PI) / 180;

  const dLat = toRadians(latitudeB - latitudeA);
  const dLng = toRadians(longitudeB - longitudeA);

  const valueA =
    Math.sin(dLat / 2) * Math.sin(dLat / 2) +
    Math.cos(toRadians(latitudeA)) *
      Math.cos(toRadians(latitudeB)) *
      Math.sin(dLng / 2) *
      Math.sin(dLng / 2);

  const valueC = 2 * Math.atan2(Math.sqrt(valueA), Math.sqrt(1 - valueA));

  return earthRadiusKm * valueC;
}

function getSeverityStyles(level: number) {
  if (level >= 5) return "border-[#ff4d5e]/60 bg-[#ff4d5e]/10 text-[#ff6978]";
  if (level >= 4) return "border-[#ff922b]/60 bg-[#ff922b]/10 text-[#ffad5a]";
  if (level >= 3) return "border-[#ffd43b]/55 bg-[#ffd43b]/10 text-[#ffe066]";
  return "border-[#20c997]/55 bg-[#20c997]/10 text-[#44e0b1]";
}

function formatDate(date?: string | null): string {
  if (!date) return "-";
  return new Date(date).toLocaleString("pt-BR", {
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
    hour: "2-digit",
    minute: "2-digit",
  });
}

interface IncidentDetailsClientProps {
  incidentId: string;
}

interface MapWithPolylinesProps {
  incident: IncidentResponseDTO;
  allocatedResources: ResourceResponseDTO[];
  suggestedResources?: ResourceResponseDTO[];
}

function MapWithPolylines({ incident, allocatedResources, suggestedResources = [] }: MapWithPolylinesProps) {
  const map = useMap();
  const polylinesRef = useRef<google.maps.Polyline[]>([]);

  useEffect(() => {
    if (!map) return;

    polylinesRef.current.forEach((polyline) => polyline.setMap(null));
    polylinesRef.current = [];

    // Draw polylines for allocated resources (green)
    allocatedResources.forEach((resource) => {
      if (resource.latitude != null && resource.longitude != null) {
        try {
          const polyline = new google.maps.Polyline({
            path: [
              { lat: incident.latitude, lng: incident.longitude },
              { lat: resource.latitude, lng: resource.longitude },
            ],
            geodesic: true,
            strokeColor: "#29c36a",
            strokeOpacity: 0.9,
            strokeWeight: 2.5,
            map,
            icons: [
              {
                icon: {
                  path: "M 0,-1 0,1",
                  strokeOpacity: 1,
                  strokeColor: "#5cffaa",
                  scale: 3.4,
                },
                offset: "0",
                repeat: "14px",
              },
            ],
          });
          polylinesRef.current.push(polyline);
        } catch (error) {
          console.error("Erro ao desenhar polyline:", error);
        }
      }
    });

    // Draw polylines for suggested resources (yellow/orange)
    suggestedResources.forEach((resource) => {
      if (resource.latitude != null && resource.longitude != null) {
        try {
          const polyline = new google.maps.Polyline({
            path: [
              { lat: incident.latitude, lng: incident.longitude },
              { lat: resource.latitude, lng: resource.longitude },
            ],
            geodesic: true,
            strokeColor: "#f59e0b",
            strokeOpacity: 0.8,
            strokeWeight: 2,
            map,
            icons: [
              {
                icon: {
                  path: "M 0,-1 0,1",
                  strokeOpacity: 1,
                  strokeColor: "#fbbf24",
                  scale: 3,
                },
                offset: "0",
                repeat: "14px",
              },
            ],
          });
          polylinesRef.current.push(polyline);
        } catch (error) {
          console.error("Erro ao desenhar polyline sugerida:", error);
        }
      }
    });
  }, [map, incident, allocatedResources, suggestedResources]);

  useEffect(() => {
    return () => {
      polylinesRef.current.forEach((polyline) => polyline.setMap(null));
    };
  }, []);

  return (
    <Map
      mapId="fireoff-map"
      defaultZoom={11}
      defaultCenter={{
        lat: incident.latitude,
        lng: incident.longitude,
      }}
      mapTypeId="satellite"
      disableDefaultUI={true}
      zoomControl={true}
      clickableIcons={false}
      restriction={defaultRestrictions}
    >
      <AdvancedMarker
        position={{
          lat: incident.latitude,
          lng: incident.longitude,
        }}
        title="Foco de incêndio"
      >
        <div className="group relative flex items-center justify-center">
          <div className="h-5 w-5 rounded-full border-2 border-white bg-[#ff3b30] shadow-[0_0_0_5px_rgba(255,59,48,0.3)]" />
          <div className="pointer-events-none absolute -top-10 left-1/2 -translate-x-1/2 whitespace-nowrap rounded-md border border-white/18 bg-[#102032]/92 px-2 py-1 text-[0.64rem] font-medium text-white opacity-0 shadow-lg transition-opacity duration-150 group-hover:opacity-100">
            Foco de incêndio
          </div>
        </div>
      </AdvancedMarker>

      {/* Suggested resources (yellow/orange) */}
      {suggestedResources
        .filter((resource) => resource.latitude != null && resource.longitude != null)
        .map((resource) => {
          const distanceKm = calculateDistanceKm(
            incident.latitude,
            incident.longitude,
            resource.latitude!,
            resource.longitude!,
          );

          return (
            <AdvancedMarker
              key={`suggested-${resource.id}`}
              position={{
                lat: resource.latitude!,
                lng: resource.longitude!,
              }}
              title={`Sugerido: ${resourceTypeDisplayNames[resource.type]}`}
            >
              <div className="group relative flex items-center justify-center">
                <div className="h-5 w-5 rounded-full border-2 border-white bg-[#f59e0b] shadow-[0_0_0_5px_rgba(245,158,11,0.3)]" />
                <div className="pointer-events-none absolute -top-10 left-1/2 -translate-x-1/2 whitespace-nowrap rounded-md border border-white/18 bg-[#102032]/92 px-2 py-1 text-[0.64rem] font-medium text-white opacity-0 shadow-lg transition-opacity duration-150 group-hover:opacity-100">
                  Sugerido: {resourceTypeDisplayNames[resource.type]} · {distanceKm.toFixed(1)} km
                </div>
              </div>
            </AdvancedMarker>
          );
        })}

      {/* Allocated resources (green) */}
      {allocatedResources
        .filter((resource) => resource.latitude != null && resource.longitude != null)
        .map((resource) => {
          const distanceKm = calculateDistanceKm(
            incident.latitude,
            incident.longitude,
            resource.latitude!,
            resource.longitude!,
          );

          return (
            <AdvancedMarker
              key={resource.id}
              position={{
                lat: resource.latitude!,
                lng: resource.longitude!,
              }}
              title={resourceTypeDisplayNames[resource.type]}
            >
              <div className="group relative flex items-center justify-center">
                <div className="h-5 w-5 rounded-full border-2 border-white bg-[#29c36a] shadow-[0_0_0_5px_rgba(41,195,106,0.3)]" />
                <div className="pointer-events-none absolute -top-10 left-1/2 -translate-x-1/2 whitespace-nowrap rounded-md border border-white/18 bg-[#102032]/92 px-2 py-1 text-[0.64rem] font-medium text-white opacity-0 shadow-lg transition-opacity duration-150 group-hover:opacity-100">
                  {resourceTypeDisplayNames[resource.type]} · {distanceKm.toFixed(1)} km
                </div>
              </div>
            </AdvancedMarker>
          );
        })}
    </Map>
  );
}

export default function IncidentDetailsClient({
  incidentId,
}: IncidentDetailsClientProps) {
  const [incident, setIncident] = useState<IncidentResponseDTO | null>(null);
  const [resources, setResources] = useState<ResourceResponseDTO[]>([]);
  const [bases, setBases] = useState<BaseStationResponseDTO[]>([]);
  const [allocationDraft, setAllocationDraft] =
    useState<ResourcesConfig>(EMPTY_ALLOCATION);
  const [isLoading, setIsLoading] = useState(true);
  const [isApplying, setIsApplying] = useState(false);
  const [isClosing, setIsClosing] = useState(false);
  const [feedbackMessage, setFeedbackMessage] = useState<string | null>(null);
  const [backendSuggestions, setBackendSuggestions] = useState<
    AllocationSuggestionDTO[]
  >([]);
  const [originalSuggestion, setOriginalSuggestion] =
    useState<ResourcesConfig>(EMPTY_ALLOCATION);
  const [isLoadingSuggestions, setIsLoadingSuggestions] = useState(false);

  useEffect(() => {
    async function loadDetails() {
      setIsLoading(true);
      setIsLoadingSuggestions(true);
      try {
        const [incidentResponse, resourcesResponse, basesResponse] =
          await Promise.all([
            incidentService.findById(incidentId),
            resourceService.findAll(),
            baseService.findAll(),
          ]);

        setIncident(incidentResponse);
        setResources(resourcesResponse);
        setBases(basesResponse);

        // Try to load backend suggestions
        try {
          const suggestions =
            await allocationService.getSuggestions(incidentId);
          setBackendSuggestions(suggestions);

          if (suggestions.length > 0) {
            const suggestedConfig = suggestionsToResourcesConfig(suggestions);
            setAllocationDraft(suggestedConfig);
            setOriginalSuggestion(suggestedConfig);
          } else {
            // Fallback to frontend-based suggestion
            const fallbackSuggestion = getSuggestedAllocation(
              incidentResponse.level,
            );
            setAllocationDraft(fallbackSuggestion);
            setOriginalSuggestion(fallbackSuggestion);
          }
        } catch (suggestionError) {
          console.error("Erro ao carregar sugestões do backend:", suggestionError);
          // Fallback to frontend-based suggestion
          const fallbackSuggestion = getSuggestedAllocation(
            incidentResponse.level,
          );
          setAllocationDraft(fallbackSuggestion);
          setOriginalSuggestion(fallbackSuggestion);
        }
      } catch (error) {
        console.error("Erro ao carregar detalhes da ocorrência:", error);
        setIncident(null);
        setResources([]);
        setBases([]);
      } finally {
        setIsLoading(false);
        setIsLoadingSuggestions(false);
      }
    }

    loadDetails();
  }, [incidentId]);

  const suggestedAllocation = useMemo(
    () => getSuggestedAllocation(incident?.level ?? 1),
    [incident?.level],
  );

  const allocatedResources = useMemo(() => {
    return resources.filter(
      (resource) => resource.assignedIncidentId === incident?.id,
    );
  }, [resources, incident?.id]);

  const relatedResources = useMemo(() => {
    if (!incident) return [];

    return resources
      .filter((resource) => {
        if (resource.latitude == null || resource.longitude == null)
          return false;

        if (resource.assignedIncidentId === incident.id) return true;

        const distance = calculateDistanceKm(
          incident.latitude,
          incident.longitude,
          resource.latitude,
          resource.longitude,
        );

        return distance <= 70;
      })
      .sort((a, b) => {
        const aAllocated = a.assignedIncidentId === incident.id ? 0 : 1;
        const bAllocated = b.assignedIncidentId === incident.id ? 0 : 1;
        return aAllocated - bAllocated;
      });
  }, [resources, incident]);

  const nearbyBases = useMemo(() => {
    if (!incident) return [];

    return bases.filter((base) => {
      if (base.latitude == null || base.longitude == null) return false;

      const distance = calculateDistanceKm(
        incident.latitude,
        incident.longitude,
        base.latitude,
        base.longitude,
      );

      return distance <= 70;
    });
  }, [bases, incident]);

  const currentAllocation = useMemo(() => {
    return allocatedResources.reduce<ResourcesConfig>(
      (accumulator, resource) => {
        const key = mapResourceTypeToAllocationKey(resource.type);
        accumulator[key] += 1;
        return accumulator;
      },
      {
        AIRPLANE: 0,
        HELICOPTER: 0,
        WATER_TRUCK: 0,
        VEHICLE_4X2: 0,
        UTILITY_VEHICLE: 0,
        VEHICLE_4X4: 0,
      },
    );
  }, [allocatedResources]);

  // Compute suggested resources based on allocationDraft when waiting for operator
  const suggestedResources = useMemo(() => {
    if (!incident || incident.status !== IncidentStatus.WAITING_OPERATOR) {
      return [];
    }

    const result: ResourceResponseDTO[] = [];

    // Map ResourceKey to ResourceType enum
    const keyToType: Record<ResourceKey, ResourceType> = {
      AIRPLANE: ResourceType.AIRPLANE,
      HELICOPTER: ResourceType.HELICOPTER,
      WATER_TRUCK: ResourceType.WATER_TRUCK,
      VEHICLE_4X2: ResourceType.VEHICLE_4X2,
      UTILITY_VEHICLE: ResourceType.UTILITY_VEHICLE,
      VEHICLE_4X4: ResourceType.VEHICLE_4X4,
    };

    // For each resource type in the draft, find nearest available resources
    for (const [key, quantity] of Object.entries(allocationDraft) as [ResourceKey, number][]) {
      if (quantity <= 0) continue;

      const resourceType = keyToType[key];

      // Get available resources of this type, sorted by distance
      const availableOfType = resources
        .filter(
          (r) =>
            r.type === resourceType &&
            r.status === OperationalStatus.AVAILABLE &&
            r.assignedIncidentId == null &&
            r.latitude != null &&
            r.longitude != null
        )
        .map((r) => ({
          resource: r,
          distance: calculateDistanceKm(
            incident.latitude,
            incident.longitude,
            r.latitude!,
            r.longitude!
          ),
        }))
        .sort((a, b) => a.distance - b.distance)
        .slice(0, quantity)
        .map((item) => item.resource);

      result.push(...availableOfType);
    }

    return result;
  }, [incident, allocationDraft, resources]);

  const statusHistory = useMemo(() => {
    const fromBackend = incident?.statusHistory ?? [];
    if (fromBackend.length > 0) {
      return [...fromBackend].sort(
        (a, b) =>
          new Date(b.changedAt).getTime() - new Date(a.changedAt).getTime(),
      );
    }

    if (!incident) return [];

    return [
      {
        from: null,
        to: incident.status,
        changedAt: incident.createdAt,
      },
    ];
  }, [incident]);

  const fwiValue = Number(incident?.riskFactor ?? 0);

  const isModified = useMemo(() => {
    return !resourcesConfigEqual(allocationDraft, originalSuggestion);
  }, [allocationDraft, originalSuggestion]);

  const handleResetDraft = () => {
    setAllocationDraft(originalSuggestion);
    setFeedbackMessage(null);
  };

  const handleCloseIncident = async () => {
    if (!incident) return;

    setIsClosing(true);
    try {
      const updated = await incidentService.updateStatus(incident.id, IncidentStatus.SOLVED);
      setIncident(updated);
      toast.success("Ocorrência finalizada com sucesso!");
    } catch (error) {
      console.error("Erro ao finalizar ocorrência:", error);
      toast.error("Erro ao finalizar ocorrência. Tente novamente.");
    } finally {
      setIsClosing(false);
    }
  };

  const handleAcceptSuggestion = async () => {
    if (!incident) return;

    setFeedbackMessage(null);
    setIsApplying(true);

    try {
      const user = await getMe();
      const userId = user?.id;

      if (!isModified && backendSuggestions.length > 0) {
        // User confirmed without modifying → accept ALL suggestions at once
        await allocationService.acceptAllSuggestions(incident.id, userId);

        // Confirm the incident if not confirmed yet
        if (!incident.confirmed) {
          const updated = await incidentService.confirm(incident.id);
          setIncident(updated);
        }

        // Refresh incident to get updated status
        const updatedIncident = await incidentService.findById(incident.id);
        setIncident(updatedIncident);

        toast.success("Sugestões aceitas com sucesso!");
        setFeedbackMessage("Todas as sugestões aceitas e recursos alocados.");
      } else {
        // User modified the allocation → use manual allocation
        const resourcesList = Object.entries(allocationDraft)
          .filter(([, qty]) => qty > 0)
          .map(([resourceType, quantity]) => ({
            resourceType,
            quantity,
          }));

        await allocationService.allocateManually(
          incident.id,
          { resources: resourcesList },
          userId,
        );

        // Confirm the incident if not confirmed yet
        if (!incident.confirmed) {
          await incidentService.confirm(incident.id);
        }

        // Refresh incident to get updated status
        const updatedIncident = await incidentService.findById(incident.id);
        setIncident(updatedIncident);

        toast.success("Alocação manual realizada com sucesso!");
        setFeedbackMessage("Alocação customizada aplicada.");
        setOriginalSuggestion(allocationDraft);
      }

      // Refresh resources to show updated allocations
      const updatedResources = await resourceService.findAll();
      setResources(updatedResources);
    } catch (error) {
      console.error("Erro ao processar alocação:", error);
      toast.error("Erro ao processar alocação. Tente novamente.");
      setFeedbackMessage("Não foi possível processar a alocação.");
    } finally {
      setIsApplying(false);
    }
  };

  if (isLoading) {
    return (
      <main className="dashboard-shell">
        <section className="dashboard-panel animate-dashboard-in px-5 py-8 text-center text-white/65">
          Carregando detalhes da ocorrência...
        </section>
      </main>
    );
  }

  if (!incident) {
    return (
      <main className="dashboard-shell">
        <section className="dashboard-panel animate-dashboard-in px-5 py-8">
          <p className="text-white/75">
            Não foi possível carregar a ocorrência solicitada.
          </p>
          <Link
            href="/incidents"
            className="mt-4 inline-flex h-10 items-center rounded-xl border border-white/12 bg-white/3 px-4 text-[0.84rem] font-semibold text-white/85 transition-colors hover:bg-white/8"
          >
            Voltar para ocorrências
          </Link>
        </section>
      </main>
    );
  }

  return (
    <main className="dashboard-shell flex flex-col gap-8 text-[0.9rem] lg:gap-10">
      <section className="dashboard-panel animate-dashboard-in relative overflow-hidden px-4 py-4 sm:px-5 sm:py-5">
        <Link
          href="/incidents"
          className="absolute right-4 top-4 z-10 inline-flex h-10 w-10 items-center justify-center rounded-xl border border-white/12 bg-white/3 text-white/85 transition-colors hover:bg-white/8 sm:right-5 sm:top-5"
          aria-label="Fechar"
        >
          <svg
            className="h-4 w-4"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            strokeWidth="2.5"
            strokeLinecap="round"
            strokeLinejoin="round"
          >
            <line x1="18" y1="6" x2="6" y2="18" />
            <line x1="6" y1="6" x2="18" y2="18" />
          </svg>
        </Link>
        <div className="flex flex-col gap-4 xl:flex-row xl:items-end xl:justify-between">
          <div className="max-w-3xl pr-14 sm:pr-16">
            <h1
              className="text-[1.5rem] font-semibold text-white sm:text-[1.75rem] lg:text-[1.95rem]"
              style={{ letterSpacing: "-0.02em" }}
            >
              Ocorrência na {incident.productiveUnit?.name || "Unidade desconhecida"}
            </h1>
          </div>
          {incident.status === IncidentStatus.IN_PROGRESS && (
            <Button
              variant="primary"
              rounded="lg"
              size="md"
              onClick={handleCloseIncident}
              disabled={isClosing}
              className="px-5 text-[0.84rem] bg-emerald-600 hover:bg-emerald-500"
            >
              {isClosing ? "Finalizando..." : "Finalizar ocorrência"}
            </Button>
          )}
        </div>

        <div className="mt-4 grid grid-cols-1 gap-2.5 md:grid-cols-2 xl:grid-cols-5">
          <div className="dashboard-panel-soft rounded-2xl px-3.5 py-3">
            <p className="text-[0.62rem] font-semibold uppercase tracking-[0.15em] text-white/48">
              Status
            </p>
            <p className="mt-1 text-[0.88rem] font-semibold text-white/88">
              {incidentStatusDisplayNames[incident.status]}
            </p>
          </div>

          <div className="dashboard-panel-soft rounded-2xl px-3.5 py-3">
            <p className="text-[0.62rem] font-semibold uppercase tracking-[0.15em] text-white/48">
              Nível de risco
            </p>
            <p className="mt-1">
              <span
                className={`inline-flex h-8 min-w-8 items-center justify-center rounded-full border px-2 text-[0.72rem] font-bold tracking-[-0.02em] ${getSeverityStyles(incident.level)}`}
              >
                {incident.level}
              </span>
            </p>
          </div>

          <div className="dashboard-panel-soft rounded-2xl px-3.5 py-3">
            <p className="text-[0.62rem] font-semibold uppercase tracking-[0.15em] text-white/48">
              FWI
            </p>
            <p className="mt-1 text-[1.08rem] font-semibold tracking-[-0.03em] text-[#7fd1ff]">
              {Number.isFinite(fwiValue) ? fwiValue.toFixed(2) : "-"}
            </p>
          </div>

          <div className="dashboard-panel-soft rounded-2xl px-3.5 py-3">
            <p className="text-[0.62rem] font-semibold uppercase tracking-[0.15em] text-white/48">
              Recursos alocados
            </p>
            <p className="mt-1 text-[1.08rem] font-semibold tracking-[-0.03em] text-[#73f5b4]">
              {allocatedResources.length}
            </p>
          </div>

          <div className="dashboard-panel-soft rounded-2xl px-3.5 py-3">
            <p className="text-[0.62rem] font-semibold uppercase tracking-[0.15em] text-white/48">
              Criada em
            </p>
            <p className="mt-1 text-[0.78rem] font-semibold text-white/85">
              {formatDate(incident.createdAt)}
            </p>
          </div>
        </div>
      </section>

      <section className="animate-dashboard-in dashboard-delay-1">
        <div className="mb-3 px-1">
          <h2
            className="dashboard-section-title"
            style={{ letterSpacing: "-0.02em" }}
          >
            Mapa da ocorrência e recursos relacionados
          </h2>
        </div>

        <div className="grid grid-cols-1 items-start gap-3 lg:grid-cols-12">
          <div className="self-start lg:col-span-12">
            <div className="dashboard-panel self-start px-4 py-4 sm:px-5 sm:py-5">
              <div className="relative h-90 overflow-hidden rounded-xl">
                <GoogleMapsAPIProvider>
                  <MapWithPolylines
                    incident={incident}
                    allocatedResources={allocatedResources}
                    suggestedResources={suggestedResources}
                  />
                </GoogleMapsAPIProvider>
                <div className="pointer-events-none absolute bottom-2 left-2 z-5 rounded-lg border border-white/20 bg-[#102032]/90 px-3 py-2 text-[0.66rem] text-white/90 backdrop-blur-sm">
                  <p className="mb-1 text-[0.62rem] font-semibold uppercase tracking-[0.12em] text-white/70">
                    Legenda
                  </p>
                  <div className="flex items-center gap-2">
                    <span className="h-3 w-3 rounded-full bg-[#ff3b30]" />
                    <span>Foco de incêndio</span>
                  </div>
                  {incident.status === IncidentStatus.WAITING_OPERATOR && (
                    <>
                      <div className="mt-1 flex items-center gap-2">
                        <span className="h-3 w-3 rounded-full bg-[#f59e0b]" />
                        <span>Recurso sugerido</span>
                      </div>
                      <div className="mt-1 flex items-center gap-2">
                        <span className="h-0.5 w-5 bg-[#fbbf24]" />
                        <span>Conexão sugerida</span>
                      </div>
                    </>
                  )}
                  {allocatedResources.length > 0 && (
                    <>
                      <div className="mt-1 flex items-center gap-2">
                        <span className="h-3 w-3 rounded-full bg-[#29c36a]" />
                        <span>Recurso alocado</span>
                      </div>
                      <div className="mt-1 flex items-center gap-2">
                        <span className="h-0.5 w-5 bg-[#5cffaa]" />
                        <span>Conexão alocada</span>
                      </div>
                    </>
                  )}
                </div>
              </div>
            </div>

            <div className="dashboard-panel self-start mt-3 px-4 py-4 sm:px-5 sm:py-5">
              <div className="mb-3 flex items-center justify-between">
                <h2
                  className="dashboard-section-title"
                  style={{ letterSpacing: "-0.02em" }}
                >
                  {incident.status === IncidentStatus.WAITING_OPERATOR
                    ? "Sugestão de alocação"
                    : "Alocação atual"}
                </h2>
                {incident.status !== IncidentStatus.WAITING_OPERATOR && (
                  <span className="text-[0.72rem] text-white/50">
                    Somente visualização
                  </span>
                )}
              </div>

              <div className="mb-3 grid grid-cols-2 gap-2">
                <div className="dashboard-panel-soft rounded-lg px-3 py-2">
                  <p className="text-[0.64rem] uppercase tracking-[0.12em] text-white/44">
                    Nível de risco
                  </p>
                  <p className="mt-1 text-[0.76rem] text-white/78">
                    Nível {incident.level}
                  </p>
                </div>
                <div className="dashboard-panel-soft rounded-lg px-3 py-2">
                  <p className="text-[0.64rem] uppercase tracking-[0.12em] text-white/44">
                    Em campo
                  </p>
                  <p className="mt-1 text-[0.76rem] text-white/78">
                    {allocatedResources.length} recurso(s)
                  </p>
                </div>
              </div>

              <RiskLevelCard
                level={incident.level}
                description=""
                resources={
                  incident.status === IncidentStatus.WAITING_OPERATOR
                    ? allocationDraft
                    : currentAllocation
                }
                hideHeader
                onResourceChange={
                  incident.status === IncidentStatus.WAITING_OPERATOR
                    ? (resourceKey, value) => {
                        setAllocationDraft((previous) => ({
                          ...previous,
                          [resourceKey]: Math.max(0, value),
                        }));
                      }
                    : undefined
                }
              />

              {incident.status === IncidentStatus.WAITING_OPERATOR && (
                <>
                  <div className="mt-4 rounded-lg border border-white/10 bg-black/10 px-3 py-2.5">
                    <p className="text-[0.66rem] uppercase tracking-[0.12em] text-white/45">
                      Comparativo rápido
                    </p>
                    <div className="mt-1 grid grid-cols-2 gap-2 text-[0.75rem] text-white/75">
                      <p>
                        Sugerido total:{" "}
                        {Object.values(suggestedAllocation).reduce(
                          (sum, current) => sum + current,
                          0,
                        ) - 1}
                      </p>
                      <p>
                        Em edição:{" "}
                        {Object.values(allocationDraft).reduce(
                          (sum, current) => sum + current,
                          0,
                        )}
                      </p>
                      <p>
                        Alocado:{" "}
                        {Object.values(currentAllocation).reduce(
                          (sum, current) => sum + current,
                          0,
                        )}
                      </p>
                      <p>Relacionados no mapa: {relatedResources.length}</p>
                    </div>
                  </div>

                  <div className="mt-4 flex items-center justify-between gap-3">
                    <div className="flex items-center gap-2">
                      {isModified && (
                        <span className="text-[0.72rem] font-medium text-amber-400">
                          ⚠ Alocação modificada
                        </span>
                      )}
                      {isLoadingSuggestions && (
                        <span className="text-[0.72rem] text-white/50">
                          Carregando sugestões...
                        </span>
                      )}
                    </div>
                    <div className="flex items-center gap-2">
                      {isModified && (
                        <Button
                          variant="default"
                          rounded="lg"
                          size="md"
                          onClick={handleResetDraft}
                          disabled={isApplying}
                          className="px-4 text-[0.82rem]"
                        >
                          Restaurar original
                        </Button>
                      )}
                      <Button
                        variant="primary"
                        rounded="lg"
                        size="md"
                        onClick={handleAcceptSuggestion}
                        disabled={isApplying}
                        className="px-4 text-[0.82rem]"
                      >
                        {isApplying
                          ? "Processando..."
                          : isModified
                            ? "Alocar manualmente"
                            : "Aceitar sugestão"}
                      </Button>
                    </div>
                  </div>
                </>
              )}

              {feedbackMessage && (
                <p className="mt-3 text-[0.76rem] font-medium text-white/74">
                  {feedbackMessage}
                </p>
              )}
            </div>

            <div className="dashboard-panel self-start mt-3 px-4 py-4 sm:px-5 sm:py-5">
              <div className="mb-3 flex items-center justify-between gap-2">
                <h2
                  className="dashboard-section-title"
                  style={{ letterSpacing: "-0.02em" }}
                >
                  Recursos alocados
                </h2>
                <span className="text-[0.76rem] text-white/58">
                  {allocatedResources.length} item(ns)
                </span>
              </div>

              <div className="overflow-x-auto">
                <table className="w-full min-w-lg border-separate border-spacing-y-2">
                  <thead>
                    <tr>
                      <th className="text-left text-[0.66rem] font-semibold uppercase tracking-[0.12em] text-white/45">
                        Nome
                      </th>
                      <th className="text-left text-[0.66rem] font-semibold uppercase tracking-[0.12em] text-white/45">
                        Tipo
                      </th>
                      <th className="text-left text-[0.66rem] font-semibold uppercase tracking-[0.12em] text-white/45">
                        Status
                      </th>
                      <th className="text-left text-[0.66rem] font-semibold uppercase tracking-[0.12em] text-white/45">
                        Última mudança
                      </th>
                    </tr>
                  </thead>
                  <tbody>
                    {allocatedResources.length === 0 && (
                      <tr>
                        <td
                          colSpan={4}
                          className="rounded-lg border border-dashed border-white/10 px-3 py-4 text-center text-[0.76rem] text-white/45"
                        >
                          Nenhum recurso alocado no momento.
                        </td>
                      </tr>
                    )}

                    {allocatedResources.map((resource) => (
                      <tr key={resource.id} className="dashboard-panel-soft">
                        <td className="rounded-l-lg px-3 py-2 text-[0.76rem] font-semibold text-white/84">
                          {resource.name || "Sem nome"}
                        </td>
                        <td className="px-3 py-2 text-[0.76rem] text-white/78">
                          {resourceTypeDisplayNames[resource.type]}
                        </td>
                        <td className="px-3 py-2 text-[0.76rem] text-white/78">
                          {operationalStatusDisplayNames[resource.status]}
                        </td>
                        <td className="rounded-r-lg px-3 py-2 text-[0.76rem] text-white/62">
                          {formatDate(resource.lastStatusChange)}
                        </td>
                      </tr>
                    ))}
                  </tbody>
                </table>
              </div>
            </div>

            <div className="dashboard-panel self-start mt-3 px-4 py-4 sm:px-5 sm:py-5">
              <h2
                className="dashboard-section-title"
                style={{ letterSpacing: "-0.02em" }}
              >
                Histórico de status
              </h2>

              <div className="mt-3 flex flex-col gap-2.5">
                {statusHistory.length === 0 && (
                  <div className="rounded-lg border border-dashed border-white/10 px-3 py-4 text-center text-[0.76rem] text-white/45">
                    Nenhum histórico disponível.
                  </div>
                )}

                {statusHistory.map((item, index) => (
                  <div
                    key={`${item.changedAt}-${index}`}
                    className="dashboard-panel-soft rounded-lg px-3 py-2.5"
                  >
                    <p className="text-[0.7rem] uppercase tracking-[0.12em] text-white/45">
                      {formatDate(item.changedAt)}
                    </p>
                    <p className="mt-1 text-[0.8rem] font-semibold text-white/86">
                      {item.from
                        ? incidentStatusDisplayNames[
                            item.from as IncidentStatus
                          ]
                        : "Criação"}
                      {" -> "}
                      {incidentStatusDisplayNames[item.to as IncidentStatus]}
                    </p>
                  </div>
                ))}
              </div>
            </div>
          </div>
        </div>
      </section>
    </main>
  );
}
