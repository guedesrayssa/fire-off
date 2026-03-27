"use client";

import { useEffect, useMemo, useState } from "react";
import Link from "next/link";
import { AdvancedMarker, Map, Pin } from "@vis.gl/react-google-maps";
import { GoogleMapsAPIProvider } from "@/contexts/map-context";
import { defaultRestrictions, severityConfig } from "@/components/ui/map";
import { incidentService } from "@/services/incident.service";
import { resourceService } from "@/services/resource.service";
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
  airplane: 0,
  helicopter: 0,
  water_truck: 0,
  vehicle_4x2: 0,
  utility_vehicle: 0,
  vehicle_4x4: 0,
};

function getSuggestedAllocation(level: number): ResourcesConfig {
  const normalized = Math.max(1, Math.min(6, level));

  if (normalized === 1) {
    return {
      airplane: 0,
      helicopter: 0,
      water_truck: 1,
      vehicle_4x2: 1,
      utility_vehicle: 0,
      vehicle_4x4: 0,
    };
  }

  if (normalized === 2) {
    return {
      airplane: 0,
      helicopter: 0,
      water_truck: 1,
      vehicle_4x2: 1,
      utility_vehicle: 1,
      vehicle_4x4: 1,
    };
  }

  if (normalized === 3) {
    return {
      airplane: 0,
      helicopter: 1,
      water_truck: 2,
      vehicle_4x2: 1,
      utility_vehicle: 1,
      vehicle_4x4: 1,
    };
  }

  if (normalized === 4) {
    return {
      airplane: 1,
      helicopter: 1,
      water_truck: 3,
      vehicle_4x2: 2,
      utility_vehicle: 1,
      vehicle_4x4: 2,
    };
  }

  if (normalized === 5) {
    return {
      airplane: 1,
      helicopter: 2,
      water_truck: 4,
      vehicle_4x2: 2,
      utility_vehicle: 2,
      vehicle_4x4: 3,
    };
  }

  return {
    airplane: 2,
    helicopter: 2,
    water_truck: 5,
    vehicle_4x2: 3,
    utility_vehicle: 2,
    vehicle_4x4: 4,
  };
}

function mapResourceTypeToAllocationKey(type: ResourceType): ResourceKey {
  if (type === ResourceType.AIRPLANE) return "airplane";
  if (type === ResourceType.HELICOPTER) return "helicopter";
  if (type === ResourceType.WATER_TRUCK) return "water_truck";
  if (type === ResourceType.VEHICLE_4X2) return "vehicle_4x2";
  if (type === ResourceType.UTILITY_VEHICLE) return "utility_vehicle";
  return "vehicle_4x4";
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

export default function IncidentDetailsClient({
  incidentId,
}: IncidentDetailsClientProps) {
  const [incident, setIncident] = useState<IncidentResponseDTO | null>(null);
  const [resources, setResources] = useState<ResourceResponseDTO[]>([]);
  const [allocationDraft, setAllocationDraft] =
    useState<ResourcesConfig>(EMPTY_ALLOCATION);
  const [isLoading, setIsLoading] = useState(true);
  const [isApplying, setIsApplying] = useState(false);
  const [feedbackMessage, setFeedbackMessage] = useState<string | null>(null);

  useEffect(() => {
    async function loadDetails() {
      setIsLoading(true);
      try {
        const [incidentResponse, resourcesResponse] = await Promise.all([
          incidentService.findById(incidentId),
          resourceService.findAll(),
        ]);

        setIncident(incidentResponse);
        setResources(resourcesResponse);
        setAllocationDraft(getSuggestedAllocation(incidentResponse.level));
      } catch (error) {
        console.error("Erro ao carregar detalhes da ocorrência:", error);
        setIncident(null);
        setResources([]);
      } finally {
        setIsLoading(false);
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

  const currentAllocation = useMemo(() => {
    return allocatedResources.reduce<ResourcesConfig>(
      (accumulator, resource) => {
        const key = mapResourceTypeToAllocationKey(resource.type);
        accumulator[key] += 1;
        return accumulator;
      },
      {
        airplane: 0,
        helicopter: 0,
        water_truck: 0,
        vehicle_4x2: 0,
        utility_vehicle: 0,
        vehicle_4x4: 0,
      },
    );
  }, [allocatedResources]);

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

  const handleAcceptSuggestion = async () => {
    if (!incident) return;

    setFeedbackMessage(null);
    setAllocationDraft(suggestedAllocation);

    if (incident.confirmed) {
      setFeedbackMessage("Sugestão aplicada no painel de alocação.");
      return;
    }

    setIsApplying(true);
    try {
      const updated = await incidentService.confirm(incident.id);
      setIncident(updated);
      setFeedbackMessage(
        "Sugestão aceita e ocorrência confirmada com sucesso.",
      );
    } catch (error) {
      console.error(error);
      setFeedbackMessage("Não foi possível confirmar a ocorrência no momento.");
    } finally {
      setIsApplying(false);
    }
  };

  const handleApplyCustomSuggestion = () => {
    setFeedbackMessage("Nova sugestão de alocação atualizada no front.");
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
      <section className="dashboard-panel animate-dashboard-in overflow-hidden px-4 py-4 sm:px-5 sm:py-5">
        <div className="flex flex-col gap-4 xl:flex-row xl:items-end xl:justify-between">
          <div className="max-w-3xl">
            <h1
              className="text-[1.5rem] font-semibold text-white sm:text-[1.75rem] lg:text-[1.95rem]"
              style={{ letterSpacing: "-0.02em" }}
            >
              Ocorrência #{incident.id.substring(0, 8)}
            </h1>
            <p className="mt-1 text-[0.78rem] text-white/58">
              {incident.productiveUnit?.name || "Sem unidade vinculada"}
            </p>
          </div>

          <div className="ml-auto flex flex-wrap items-center justify-end gap-2.5">
            <Link
              href="/incidents"
              className="inline-flex h-10 items-center rounded-xl border border-white/12 bg-white/3 px-4 text-[0.84rem] font-semibold text-white/85 transition-colors hover:bg-white/8"
            >
              Voltar
            </Link>
            <Button
              variant="primary"
              rounded="lg"
              size="md"
              onClick={handleAcceptSuggestion}
              disabled={isApplying}
              className="px-4 text-[0.82rem]"
            >
              {isApplying ? "Aplicando..." : "Aceitar sugestão"}
            </Button>
          </div>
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

      <section className="dashboard-panel animate-dashboard-in dashboard-delay-1 px-4 py-4 sm:px-5 sm:py-5">
        <div className="mb-3">
          <h2
            className="dashboard-section-title"
            style={{ letterSpacing: "-0.02em" }}
          >
            Mapa da ocorrência e recursos relacionados
          </h2>
        </div>

        <div className="grid grid-cols-1 gap-3 lg:grid-cols-12">
          <div className="dashboard-panel-soft rounded-xl p-3 lg:col-span-8">
            <div className="h-90 overflow-hidden rounded-xl">
              <GoogleMapsAPIProvider>
                <Map
                  mapId="incident-detail-map"
                  defaultZoom={11}
                  defaultCenter={{
                    lat: incident.latitude,
                    lng: incident.longitude,
                  }}
                  mapTypeId="satellite"
                  disableDefaultUI={true}
                  zoomControl={true}
                  restriction={defaultRestrictions}
                >
                  <AdvancedMarker
                    position={{
                      lat: incident.latitude,
                      lng: incident.longitude,
                    }}
                  >
                    <Pin
                      background={
                        severityConfig[
                          incident.level as keyof typeof severityConfig
                        ]?.color || "#FF0A0A"
                      }
                      glyphColor="#ffffff"
                      borderColor="#ffffff"
                    />
                  </AdvancedMarker>

                  {relatedResources
                    .filter(
                      (resource) =>
                        resource.latitude != null && resource.longitude != null,
                    )
                    .map((resource) => {
                      const isAllocated =
                        resource.assignedIncidentId === incident.id;

                      return (
                        <AdvancedMarker
                          key={resource.id}
                          position={{
                            lat: resource.latitude!,
                            lng: resource.longitude!,
                          }}
                        >
                          <Pin
                            background={isAllocated ? "#53b7ff" : "#3AFF8F"}
                            borderColor="#ffffff"
                            glyphColor="#0d1c16"
                          />
                        </AdvancedMarker>
                      );
                    })}
                </Map>
              </GoogleMapsAPIProvider>
            </div>
          </div>

          <div className="dashboard-panel-soft flex flex-col gap-2 rounded-xl p-3 lg:col-span-4">
            <h3 className="text-[0.86rem] font-semibold text-white">Legenda</h3>
            <p className="text-[0.75rem] text-white/64">
              Marcador vermelho/laranja: ocorrência selecionada
            </p>
            <p className="text-[0.75rem] text-white/64">
              Marcador azul: recurso alocado para esta ocorrência
            </p>
            <p className="text-[0.75rem] text-white/64">
              Marcador verde: recurso relacionado por proximidade (70 km)
            </p>
          </div>
        </div>
      </section>

      <section className="grid grid-cols-1 gap-3 animate-dashboard-in dashboard-delay-2 lg:grid-cols-12">
        <div className="dashboard-panel px-4 py-4 sm:px-5 sm:py-5 lg:col-span-7">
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
                    ID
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
                    <td className="rounded-l-lg px-3 py-2 text-[0.76rem] font-mono text-white/84">
                      {resource.id}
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

        <div className="dashboard-panel px-4 py-4 sm:px-5 sm:py-5 lg:col-span-5">
          <div className="mb-3">
            <h2
              className="dashboard-section-title"
              style={{ letterSpacing: "-0.02em" }}
            >
              Sugestão de alocação
            </h2>
          </div>

          <div className="mb-3 grid grid-cols-2 gap-2">
            <div className="dashboard-panel-soft rounded-lg px-3 py-2">
              <p className="text-[0.64rem] uppercase tracking-[0.12em] text-white/44">
                Sugestão base
              </p>
              <p className="mt-1 text-[0.76rem] text-white/78">
                Nível {incident.level}
              </p>
            </div>
            <div className="dashboard-panel-soft rounded-lg px-3 py-2">
              <p className="text-[0.64rem] uppercase tracking-[0.12em] text-white/44">
                Atual em campo
              </p>
              <p className="mt-1 text-[0.76rem] text-white/78">
                {allocatedResources.length} recurso(s)
              </p>
            </div>
          </div>

          <RiskLevelCard
            level={incident.level}
            description=""
            resources={allocationDraft}
            hideHeader
            onResourceChange={(resourceKey, value) => {
              setAllocationDraft((previous) => ({
                ...previous,
                [resourceKey]: Math.max(0, value),
              }));
            }}
          />

          <div className="mt-4 flex flex-wrap gap-2.5">
            <button
              type="button"
              onClick={() => setAllocationDraft(suggestedAllocation)}
              className="inline-flex h-9 items-center rounded-lg border border-[#53b7ff]/24 bg-[#53b7ff]/10 px-3.5 text-[0.78rem] font-medium text-[#7fd1ff] transition-colors hover:bg-[#53b7ff]/18"
            >
              Restaurar sugestão base
            </button>
            <button
              type="button"
              onClick={handleApplyCustomSuggestion}
              className="inline-flex h-9 items-center rounded-lg border border-[#3AFF8F]/24 bg-[#3AFF8F]/10 px-3.5 text-[0.78rem] font-medium text-[#73f5b4] transition-colors hover:bg-[#3AFF8F]/18"
            >
              Sugerir nova alocação
            </button>
          </div>

          {feedbackMessage && (
            <p className="mt-3 text-[0.76rem] font-medium text-white/74">
              {feedbackMessage}
            </p>
          )}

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
                )}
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
        </div>
      </section>

      <section className="grid grid-cols-1 gap-3 animate-dashboard-in dashboard-delay-3 xl:grid-cols-12">
        <div className="dashboard-panel px-4 py-4 sm:px-5 sm:py-5 xl:col-span-5">
          <h2
            className="dashboard-section-title"
            style={{ letterSpacing: "-0.02em" }}
          >
            Detalhes completos
          </h2>

          <div className="mt-3 grid grid-cols-1 gap-2 text-[0.78rem] text-white/80">
            <div className="dashboard-panel-soft rounded-lg px-3 py-2">
              <span className="text-white/48">ID:</span>{" "}
              <span className="font-mono">{incident.id}</span>
            </div>
            <div className="dashboard-panel-soft rounded-lg px-3 py-2">
              <span className="text-white/48">Status:</span>{" "}
              {incident.statusDisplayName}
            </div>
            <div className="dashboard-panel-soft rounded-lg px-3 py-2">
              <span className="text-white/48">Nível de risco:</span>{" "}
              {incident.level}
            </div>
            <div className="dashboard-panel-soft rounded-lg px-3 py-2">
              <span className="text-white/48">FWI:</span>{" "}
              {Number.isFinite(fwiValue) ? fwiValue.toFixed(2) : "-"}
            </div>
            <div className="dashboard-panel-soft rounded-lg px-3 py-2">
              <span className="text-white/48">Latitude/Longitude:</span>{" "}
              {incident.latitude.toFixed(5)}, {incident.longitude.toFixed(5)}
            </div>
            <div className="dashboard-panel-soft rounded-lg px-3 py-2">
              <span className="text-white/48">Área estimada:</span>{" "}
              {incident.estimatedAreaHectares != null
                ? `${incident.estimatedAreaHectares} ha`
                : "-"}
            </div>
            <div className="dashboard-panel-soft rounded-lg px-3 py-2">
              <span className="text-white/48">Confirmado:</span>{" "}
              {incident.confirmed ? "Sim" : "Não"}
            </div>
            <div className="dashboard-panel-soft rounded-lg px-3 py-2">
              <span className="text-white/48">Criada em:</span>{" "}
              {formatDate(incident.createdAt)}
            </div>
            <div className="dashboard-panel-soft rounded-lg px-3 py-2">
              <span className="text-white/48">Resolvida em:</span>{" "}
              {formatDate(incident.solvedAt)}
            </div>
          </div>
        </div>

        <div className="dashboard-panel px-4 py-4 sm:px-5 sm:py-5 xl:col-span-7">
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
                    ? incidentStatusDisplayNames[item.from as IncidentStatus]
                    : "Criação"}
                  {" -> "}
                  {incidentStatusDisplayNames[item.to as IncidentStatus]}
                </p>
              </div>
            ))}
          </div>
        </div>
      </section>
    </main>
  );
}
