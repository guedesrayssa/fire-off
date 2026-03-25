"use client";

import Link from "next/link";
import { useEffect, useMemo, useState } from "react";
import type { MockOccurrence } from "@/data";
import { Button } from "@/components/ui/button";
import { Icon, type IconName } from "@/components/ui/icon";
import {
  acceptOccurrence,
  editOccurrenceApi,
  fetchBases,
  fetchOccurrences,
  fetchResources,
  updateOccurrenceStatusApi,
} from "@/services/mock-api";
import type { BaseStation, Incident, Resource } from "@/types";
import {
  IncidentStatus,
  ResourceType,
  incidentStatusDisplayNames,
  resourceTypeDisplayNames,
} from "@/types";
import {
  buildAllocationSuggestion,
  buildBaseHighlights,
  buildResourceAssignments,
  findOccurrenceRecord,
  type ResourceAssignment,
} from "./detail-utils";
import { OccurrenceDetailMap } from "./occurrence-detail-map";

const riskStyles: Record<number, string> = {
  1: "border-[#20c997]/35 bg-[#20c997]/10 text-[#61f0c0]",
  2: "border-[#52d96b]/35 bg-[#52d96b]/10 text-[#8fff9c]",
  3: "border-[#ffd43b]/35 bg-[#ffd43b]/10 text-[#ffe680]",
  4: "border-[#ff922b]/35 bg-[#ff922b]/10 text-[#ffbf73]",
  5: "border-[#ff4d5e]/35 bg-[#ff4d5e]/10 text-[#ff8894]",
};

const demandOrder: ResourceType[] = [
  ResourceType.AIRCRAFT,
  ResourceType.TRUCK,
  ResourceType.BRIGADE,
  ResourceType.VEHICLE_4X4,
];

const demandVisuals: Record<
  ResourceType,
  {
    icon: IconName;
    ringClass: string;
    iconClass: string;
  }
> = {
  [ResourceType.AIRCRAFT]: {
    icon: "Aeroplane1Solid",
    ringClass: "border-[#53B7FF]/20 bg-[#11273D]",
    iconClass: "text-[#7dcbff]",
  },
  [ResourceType.TRUCK]: {
    icon: "TruckDelivery1Solid",
    ringClass: "border-[#FFC857]/20 bg-[#312510]",
    iconClass: "text-[#ffd778]",
  },
  [ResourceType.BRIGADE]: {
    icon: "User4Solid",
    ringClass: "border-[#FF7A9E]/20 bg-[#3A1E2A]",
    iconClass: "text-[#ff9fba]",
  },
  [ResourceType.VEHICLE_4X4]: {
    icon: "Car4Solid",
    ringClass: "border-[#3AFF8F]/20 bg-[#143326]",
    iconClass: "text-[#8fffb6]",
  },
};

const decimalFormatter = new Intl.NumberFormat("pt-BR", {
  minimumFractionDigits: 1,
  maximumFractionDigits: 1,
});

type DetailSnapshot = {
  kanban: MockOccurrence[];
  incidents: Incident[];
  resources: Resource[];
  bases: BaseStation[];
  baseRegions: Record<string, string>;
};

function SectionCard({
  title,
  description,
  children,
  className = "",
}: {
  title: string;
  description?: string;
  children: React.ReactNode;
  className?: string;
}) {
  return (
    <section
      className={`rounded-[1.4rem] border border-white/8 bg-[#16202C] p-6 shadow-[0_16px_40px_rgba(5,10,19,0.16)] ${className}`}
    >
      <div className="mb-5">
        <h2 className="text-lg font-semibold tracking-[-0.04em] text-white">
          {title}
        </h2>
        {description ? (
          <p className="mt-1 text-sm leading-6 text-white/58">{description}</p>
        ) : null}
      </div>
      {children}
    </section>
  );
}

function SummaryItem({
  label,
  value,
}: {
  label: string;
  value: React.ReactNode;
}) {
  return (
    <div className="rounded-2xl border border-white/6 bg-white/3 p-4">
      <div className="text-[0.72rem] uppercase tracking-[0.18em] text-white/40">
        {label}
      </div>
      <div className="mt-2 text-sm font-medium text-white">{value}</div>
    </div>
  );
}

function ResourceRow({ resource }: { resource: ResourceAssignment }) {
  return (
    <div className="rounded-2xl border border-white/6 bg-white/3 p-4">
      <div className="flex flex-wrap items-center justify-between gap-3">
        <div>
          <div className="text-sm font-semibold text-white">
            {resource.name}
          </div>
          <div className="mt-1 text-sm text-white/58">
            {resource.id} • {resource.typeLabel}
          </div>
        </div>
        <span
          className={`rounded-full border px-3 py-1 text-xs font-semibold ${
            resource.source === "allocated"
              ? "border-[#3AFF8F]/20 bg-[#3AFF8F]/10 text-[#8fffb6]"
              : "border-[#FFC857]/20 bg-[#FFC857]/10 text-[#ffd778]"
          }`}
        >
          {resource.source === "allocated" ? "Alocado" : "Sugerido"}
        </span>
      </div>

      <div className="mt-4 grid gap-3 text-sm text-white/70 sm:grid-cols-2">
        <div>
          <span className="text-white/45">Base</span>
          <div className="mt-1 text-white">{resource.baseName}</div>
        </div>
        <div>
          <span className="text-white/45">Status</span>
          <div className="mt-1 text-white">{resource.statusLabel}</div>
        </div>
        <div>
          <span className="text-white/45">Distancia estimada</span>
          <div className="mt-1 text-white">
            {decimalFormatter.format(resource.distanceKm)} km
          </div>
        </div>
        <div>
          <span className="text-white/45">ETA aproximado</span>
          <div className="mt-1 text-white">{resource.etaMinutes} min</div>
        </div>
      </div>
    </div>
  );
}

export default function OccurrenceDetailClient({
  occurrenceId,
}: {
  occurrenceId: string;
}) {
  const [snapshot, setSnapshot] = useState<DetailSnapshot | null>(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState<string | null>(null);
  const [feedback, setFeedback] = useState<string | null>(null);
  const [manualSuggestionIds, setManualSuggestionIds] = useState<
    string[] | null
  >(null);
  const [customDemand, setCustomDemand] = useState<Record<
    ResourceType,
    number
  > | null>(null);
  const [editingDemand, setEditingDemand] = useState(false);
  const [acceptingSuggestion, setAcceptingSuggestion] = useState(false);
  const [updatingStatus, setUpdatingStatus] = useState(false);

  async function loadDetails(showSpinner = true) {
    if (showSpinner) {
      setLoading(true);
    }

    try {
      const [occurrencesResponse, resourcesResponse, basesResponse] =
        await Promise.all([fetchOccurrences(), fetchResources(), fetchBases()]);

      setSnapshot({
        kanban: occurrencesResponse.kanban,
        incidents: occurrencesResponse.incidents,
        resources: resourcesResponse.map,
        bases: basesResponse.bases,
        baseRegions: basesResponse.baseRegions,
      });
      setError(null);
    } catch {
      setError(
        "Não foi possível carregar os detalhes desta ocorrência no momento.",
      );
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    setManualSuggestionIds(null);
    setCustomDemand(null);
    setEditingDemand(false);
    void loadDetails();
  }, [occurrenceId]);

  useEffect(() => {
    if (!feedback) {
      return;
    }

    const timeout = window.setTimeout(() => setFeedback(null), 5000);
    return () => window.clearTimeout(timeout);
  }, [feedback]);

  const occurrence = useMemo(
    () => (snapshot ? findOccurrenceRecord(occurrenceId, snapshot) : null),
    [snapshot, occurrenceId],
  );

  const effectiveDemand = useMemo(() => {
    if (!occurrence) {
      return null;
    }

    return customDemand ?? occurrence.resourceDemands;
  }, [occurrence, customDemand]);

  const suggestion = useMemo(() => {
    if (!snapshot || !occurrence || !effectiveDemand) {
      return null;
    }

    const occurrenceForSuggestion = {
      ...occurrence,
      resourceDemands: effectiveDemand,
    };

    return buildAllocationSuggestion(
      occurrenceForSuggestion,
      snapshot.resources,
      snapshot.bases,
      snapshot.baseRegions,
      {
        preferredResourceIds:
          manualSuggestionIds ??
          (occurrence.suggestionResourceIds.length > 0
            ? occurrence.suggestionResourceIds
            : undefined),
      },
    );
  }, [snapshot, occurrence, effectiveDemand, manualSuggestionIds]);

  const allocationIds = useMemo(() => {
    if (!occurrence) {
      return [];
    }

    if (occurrence.allocatedResourceIds.length > 0) {
      return occurrence.allocatedResourceIds;
    }

    if (
      occurrence.currentStatus !== IncidentStatus.OPEN &&
      suggestion?.resourceIds.length
    ) {
      return suggestion.resourceIds;
    }

    return [];
  }, [occurrence, suggestion]);

  const allocatedResources = useMemo(() => {
    if (!snapshot || !occurrence || allocationIds.length === 0) {
      return [];
    }

    return buildResourceAssignments(
      allocationIds,
      snapshot.resources,
      occurrence,
      snapshot.bases,
      snapshot.baseRegions,
      "allocated",
    );
  }, [snapshot, occurrence, allocationIds]);

  const mapResources = useMemo(() => {
    const merged = new Map<string, ResourceAssignment>();

    for (const resource of suggestion?.assignments ?? []) {
      merged.set(resource.id, resource);
    }

    for (const resource of allocatedResources) {
      merged.set(resource.id, resource);
    }

    return [...merged.values()];
  }, [suggestion, allocatedResources]);

  const mapBases = useMemo(() => {
    if (!snapshot || !occurrence) {
      return [];
    }

    return buildBaseHighlights(
      mapResources,
      occurrence,
      snapshot.bases,
      snapshot.baseRegions,
    );
  }, [snapshot, occurrence, mapResources]);

  const demandEntries = useMemo(() => {
    if (!effectiveDemand) {
      return [];
    }

    return Object.entries(effectiveDemand)
      .filter(([, amount]) => amount > 0)
      .map(([type, amount]) => ({
        type,
        amount,
      }));
  }, [effectiveDemand]);

  const statusTimeline = useMemo(() => {
    if (!occurrence) {
      return [] as Array<{ status: IncidentStatus; label: string }>;
    }

    const stepMinutes = 20;
    const totalSteps = Math.max(occurrence.statusHistory.length - 1, 0);
    const fallbackStart = new Date(
      Date.now() - totalSteps * stepMinutes * 60 * 1000,
    );
    const startDate = occurrence.createdAt
      ? new Date(occurrence.createdAt)
      : fallbackStart;

    return occurrence.statusHistory.map((status, index) => {
      const current = new Date(
        startDate.getTime() + index * stepMinutes * 60 * 1000,
      );
      return {
        status,
        label: current.toLocaleTimeString("pt-BR", {
          hour: "2-digit",
          minute: "2-digit",
        }),
      };
    });
  }, [occurrence]);

  function handleToggleDemandEditor() {
    if (!occurrence) {
      return;
    }

    setEditingDemand((current) => !current);
    setCustomDemand((current) => current ?? { ...occurrence.resourceDemands });
    setManualSuggestionIds(null);
  }

  function handleAdjustDemand(type: ResourceType, delta: number) {
    if (!occurrence) {
      return;
    }

    setCustomDemand((current) => {
      const baseDemand = current ?? occurrence.resourceDemands;
      const currentAmount = baseDemand[type] ?? 0;

      return {
        ...baseDemand,
        [type]: Math.max(0, currentAmount + delta),
      };
    });
    setManualSuggestionIds(null);
  }

  function handleResetDemand() {
    if (!occurrence) {
      return;
    }

    setCustomDemand({ ...occurrence.resourceDemands });
    setManualSuggestionIds(null);
    setFeedback("A demanda voltou para os valores originais da ocorrência.");
  }

  async function handleSaveSuggestion() {
    if (!occurrence || !suggestion || suggestion.resourceIds.length === 0) {
      return;
    }

    if (!occurrence.persistable) {
      setFeedback(
        "Esta visualização está em modo de consulta. O salvamento só está disponível no quadro operacional.",
      );
      return;
    }

    try {
      const suggestionUpdatedAt = new Date().toISOString();

      await editOccurrenceApi(occurrence.rawId, {
        suggestionResourceIds: suggestion.resourceIds,
        suggestionUpdatedAt,
      });

      setSnapshot((current) =>
        current
          ? {
              ...current,
              kanban: current.kanban.map((item) =>
                item.id === occurrence.rawId
                  ? {
                      ...item,
                      suggestionResourceIds: suggestion.resourceIds,
                      suggestionUpdatedAt,
                    }
                  : item,
              ),
            }
          : current,
      );

      setManualSuggestionIds(suggestion.resourceIds);
      setFeedback(
        "Sugestão de alocação atualizada com os ajustes de quantidade.",
      );
    } catch {
      setFeedback("Não foi possível salvar a sugestão atual agora.");
    }
  }

  async function handleAcceptSuggestion() {
    if (!occurrence || !suggestion || suggestion.resourceIds.length === 0) {
      return;
    }

    if (!occurrence.persistable) {
      setFeedback(
        "Esta visualização está em modo de consulta. A aceitação só está disponível no quadro operacional.",
      );
      return;
    }

    setAcceptingSuggestion(true);

    try {
      await editOccurrenceApi(occurrence.rawId, {
        allocatedResourceIds: suggestion.resourceIds,
        suggestionResourceIds: suggestion.resourceIds,
        suggestionUpdatedAt: new Date().toISOString(),
      });

      if (occurrence.currentStatus === IncidentStatus.OPEN) {
        await acceptOccurrence(occurrence.rawId);
      }

      await loadDetails(false);
      setManualSuggestionIds(null);
      setFeedback(
        "Sugestão aceita. A ocorrência agora pode ser acompanhada com os recursos relacionados.",
      );
    } catch {
      setFeedback("Não foi possível aceitar a sugestão neste momento.");
    } finally {
      setAcceptingSuggestion(false);
    }
  }

  async function handleStatusChange(nextStatus: IncidentStatus) {
    if (!occurrence?.persistable) {
      return;
    }

    setUpdatingStatus(true);

    try {
      await updateOccurrenceStatusApi(occurrence.rawId, nextStatus);
      await loadDetails(false);
      setFeedback("Status da ocorrência atualizado.");
    } catch {
      setFeedback("Não foi possível atualizar o status agora.");
    } finally {
      setUpdatingStatus(false);
    }
  }

  if (loading) {
    return (
      <main className="flex-1 bg-background px-12 py-14 lg:px-16">
        <div className="flex h-[60vh] items-center justify-center rounded-[1.6rem] border border-white/8 bg-[#16202C] text-white/60">
          Carregando detalhes da ocorrência...
        </div>
      </main>
    );
  }

  if (error) {
    return (
      <main className="flex-1 bg-background px-12 py-14 lg:px-16">
        <SectionCard title="Falha ao carregar" description={error}>
          <Link
            href="/occurrences"
            aria-label="Voltar para ocorrências"
            className="inline-flex h-11 w-11 items-center justify-center rounded-lg border border-white/10 bg-white/4 text-white/80 transition-colors hover:bg-white/8 hover:text-white"
          >
            <Icon name="ChevronDownOutlined" size={17} className="rotate-90" />
          </Link>
        </SectionCard>
      </main>
    );
  }

  if (!occurrence || !snapshot || !suggestion) {
    return (
      <main className="flex-1 bg-background px-12 py-14 lg:px-16">
        <SectionCard
          title="Ocorrência não encontrada"
          description="Não encontrei um registro correspondente a este identificador."
        >
          <Link
            href="/occurrences"
            aria-label="Voltar para ocorrências"
            className="inline-flex h-11 w-11 items-center justify-center rounded-lg border border-white/10 bg-white/4 text-white/80 transition-colors hover:bg-white/8 hover:text-white"
          >
            <Icon name="ChevronDownOutlined" size={17} className="rotate-90" />
          </Link>
        </SectionCard>
      </main>
    );
  }

  const riskBadgeClass = riskStyles[occurrence.level] ?? riskStyles[3];
  const hasConfirmedAllocation = occurrence.allocatedResourceIds.length > 0;
  const allocationLabel = hasConfirmedAllocation
    ? "Recursos alocados"
    : occurrence.currentStatus !== IncidentStatus.OPEN
      ? "Recursos alocados estimados"
      : "Recursos alocados";

  return (
    <main className="flex-1 bg-background px-6 py-8 sm:px-8 lg:px-16 lg:py-12">
      <div className="mx-auto flex w-full max-w-368 flex-col gap-10">
        <div className="flex flex-col gap-4 lg:flex-row lg:items-start lg:justify-between">
          <div>
            <Link
              href="/occurrences"
              aria-label="Voltar para ocorrências"
              className="inline-flex h-11 w-11 items-center justify-center rounded-lg border border-white/10 bg-white/4 text-white/80 transition-colors hover:bg-white/8 hover:text-white"
            >
              <Icon
                name="ChevronDownOutlined"
                size={17}
                className="rotate-90"
              />
            </Link>

            <div className="mt-4 flex flex-wrap items-center gap-3">
              <h1 className="text-3xl font-semibold tracking-[-0.06em] text-white sm:text-4xl">
                Detalhes da ocorrência {occurrence.displayId}
              </h1>
              <span
                className={`rounded-full border px-3 py-1 text-sm font-semibold ${riskBadgeClass}`}
              >
                Nível {occurrence.level}
              </span>
              <span className="rounded-full border border-white/10 bg-white/4 px-3 py-1 text-sm font-semibold text-white/72">
                {incidentStatusDisplayNames[occurrence.currentStatus]}
              </span>
            </div>
          </div>

          <div className="flex w-full flex-col gap-2 sm:w-auto sm:flex-row sm:items-center sm:justify-end sm:gap-3">
            <Button
              type="button"
              onClick={handleToggleDemandEditor}
              className="rounded-lg border border-[#53B7FF]/22 bg-[#1B2C3E] px-3.5 py-2 text-sm text-[#A8DEFF] hover:bg-[#233A52]"
            >
              {editingDemand ? "Fechar ajustes" : "Sugerir nova alocação"}
            </Button>
            {editingDemand ? (
              <Button
                type="button"
                onClick={handleSaveSuggestion}
                disabled={
                  !occurrence.persistable || suggestion.resourceIds.length === 0
                }
                className="rounded-lg border border-[#FFC857]/24 bg-[#3A2C12] px-3.5 py-2 text-sm text-[#FFE0A1] hover:bg-[#4A3617]"
              >
                Salvar sugestão ajustada
              </Button>
            ) : null}
            <Button
              type="button"
              variant="primary"
              onClick={handleAcceptSuggestion}
              disabled={
                acceptingSuggestion ||
                !occurrence.persistable ||
                occurrence.currentStatus === IncidentStatus.SOLVED ||
                suggestion.resourceIds.length === 0
              }
              className="rounded-lg px-3.5 py-2 text-sm shadow-[0_12px_28px_rgba(58,255,143,0.12)]"
            >
              {acceptingSuggestion ? "Aceitando..." : "Aceitar sugestão"}
            </Button>
            {!occurrence.persistable ? (
              <span className="rounded-lg border border-white/10 bg-white/3 px-4 py-2 text-sm font-semibold text-white/46">
                Modo de consulta
              </span>
            ) : null}
          </div>
        </div>

        {feedback ? (
          <div className="rounded-2xl border border-[#3AFF8F]/15 bg-[#143123] px-4 py-3 text-sm text-[#CFFFE0]">
            {feedback}
          </div>
        ) : null}

        {editingDemand ? (
          <section className="rounded-2xl border border-white/10 bg-[#111D2A] p-5">
            <div className="mb-4 flex flex-wrap items-center justify-between gap-3">
              <h2 className="text-base font-semibold text-white">
                Ajustar quantidade por tipo de recurso
              </h2>
              <Button
                type="button"
                onClick={handleResetDemand}
                className="rounded-lg border border-white/12 bg-white/4 px-4 text-white/84 hover:bg-white/8"
              >
                Restaurar valores
              </Button>
            </div>

            <div className="space-y-3">
              {demandOrder.map((type) => {
                const visual = demandVisuals[type];
                const amount = effectiveDemand?.[type] ?? 0;
                const label = resourceTypeDisplayNames[type];

                return (
                  <div
                    key={type}
                    className="rounded-xl border border-[#7aa7d8]/14 bg-[#1E2F46] p-4"
                  >
                    <div className="flex items-center justify-between gap-3">
                      <div className="flex min-w-0 items-center gap-3">
                        <div
                          className={`flex h-11 w-11 shrink-0 items-center justify-center rounded-lg border ${visual.ringClass}`}
                        >
                          <Icon
                            name={visual.icon}
                            size={19}
                            className={visual.iconClass}
                            aria-hidden
                          />
                        </div>
                        <div className="min-w-0">
                          <div className="truncate text-[1.08rem] font-semibold text-white">
                            {label}
                          </div>
                        </div>
                      </div>

                      <div className="flex shrink-0 items-center gap-2">
                        <button
                          type="button"
                          onClick={() => handleAdjustDemand(type, -1)}
                          disabled={amount <= 0}
                          className="flex h-11 w-11 items-center justify-center rounded-lg bg-[#19273A] text-[#b9cee6] transition-colors hover:bg-[#24354A] disabled:cursor-not-allowed disabled:opacity-35"
                          aria-label={`Diminuir quantidade de ${label}`}
                        >
                          <Icon name="MinusOutlined" size={18} />
                        </button>

                        <span className="min-w-6 text-center text-[1.9rem] font-semibold leading-none text-white">
                          {amount}
                        </span>

                        <button
                          type="button"
                          onClick={() => handleAdjustDemand(type, 1)}
                          className="flex h-11 w-11 items-center justify-center rounded-lg bg-[#19273A] text-[#d7e6f8] transition-colors hover:bg-[#24354A]"
                          aria-label={`Aumentar quantidade de ${label}`}
                        >
                          <Icon name="PlusOutlined" size={18} />
                        </button>
                      </div>
                    </div>
                  </div>
                );
              })}
            </div>
          </section>
        ) : null}

        <div className="grid gap-8 xl:grid-cols-[1.45fr_1fr]">
          <SectionCard title="Mapa filtrado da ocorrência">
            <OccurrenceDetailMap
              occurrence={occurrence}
              bases={mapBases}
              resources={mapResources}
            />

            <div className="mt-5 flex flex-wrap gap-3 text-xs font-semibold text-white/70">
              <span className="rounded-full border border-[#ff6363]/25 bg-[#701f27]/40 px-3 py-1.5">
                OC • Ocorrência
              </span>
              <span className="rounded-full border border-[#53B7FF]/25 bg-[#1D324A]/40 px-3 py-1.5">
                BA • Bases relacionadas
              </span>
              <span className="rounded-full border border-[#FFC857]/25 bg-[#4A3611]/40 px-3 py-1.5">
                SG • Recursos sugeridos
              </span>
              <span className="rounded-full border border-[#3AFF8F]/25 bg-[#124530]/40 px-3 py-1.5">
                AL • Recursos alocados
              </span>
            </div>

            <div className="mt-5 grid gap-3 lg:grid-cols-3">
              {mapBases.length > 0 ? (
                mapBases.slice(0, 3).map((base) => (
                  <div
                    key={base.id}
                    className="rounded-2xl border border-white/6 bg-white/3 p-4"
                  >
                    <div className="text-sm font-semibold text-white">
                      {base.name}
                    </div>
                    <div className="mt-1 text-sm text-white/58">
                      {base.region}
                    </div>
                    <div className="mt-3 text-sm text-white/72">
                      {base.resourceCount} recurso(s) relacionado(s) •{" "}
                      {decimalFormatter.format(base.distanceKm)} km
                    </div>
                  </div>
                ))
              ) : (
                <div className="rounded-2xl border border-dashed border-white/10 px-4 py-6 text-sm text-white/48 lg:col-span-3">
                  Nenhuma base relacionada foi encontrada para esta
                  visualização.
                </div>
              )}
            </div>
          </SectionCard>

          <SectionCard title="Resumo da ocorrência">
            <div className="grid gap-3 sm:grid-cols-2">
              <SummaryItem label="Fazenda" value={occurrence.farmName} />
              <SummaryItem
                label="Coordenadas centrais"
                value={`${occurrence.location.lat.toFixed(4)}, ${occurrence.location.lng.toFixed(4)}`}
              />
              <SummaryItem
                label="Area estimada"
                value={
                  occurrence.estimatedAreaHectares !== null
                    ? `${decimalFormatter.format(occurrence.estimatedAreaHectares)} ha`
                    : "Não informado"
                }
              />
              <SummaryItem
                label="FWI"
                value={decimalFormatter.format(occurrence.riskFactor)}
              />
            </div>

            <div className="mt-5 grid gap-3 sm:grid-cols-2">
              <div className="rounded-2xl border border-white/6 bg-white/3 p-4">
                <div className="text-[0.72rem] uppercase tracking-[0.18em] text-white/40">
                  Status atual
                </div>
                {occurrence.persistable ? (
                  <select
                    value={occurrence.currentStatus}
                    onChange={(event) =>
                      void handleStatusChange(
                        event.target.value as IncidentStatus,
                      )
                    }
                    disabled={updatingStatus}
                    className="mt-3 w-full rounded-xl border border-white/10 bg-[#1C2A3B] px-3 py-2 text-sm font-medium text-white outline-none transition-colors focus:border-[#3AFF8F]"
                  >
                    <option value={IncidentStatus.OPEN}>Pendente</option>
                    <option value={IncidentStatus.IN_PROGRESS}>
                      Em andamento
                    </option>
                    <option value={IncidentStatus.SOLVED}>Finalizada</option>
                  </select>
                ) : (
                  <div className="mt-3 text-sm font-medium text-white">
                    {incidentStatusDisplayNames[occurrence.currentStatus]}
                  </div>
                )}
              </div>

              <div className="rounded-2xl border border-white/6 bg-white/3 p-4">
                <div className="text-[0.72rem] uppercase tracking-[0.18em] text-white/40">
                  Cobertura da sugestão
                </div>
                <div className="mt-3 text-2xl font-semibold tracking-[-0.05em] text-white">
                  {Math.round(suggestion.coverageRatio * 100)}%
                </div>
                <div className="mt-1 text-sm text-white/58">
                  {suggestion.fulfilledDemand} de {suggestion.totalDemand}{" "}
                  recurso(s) previstos.
                </div>
              </div>
            </div>

            <div className="mt-5">
              <div className="text-[0.72rem] uppercase tracking-[0.18em] text-white/40">
                Demanda de recursos
              </div>
              <div className="mt-3 flex flex-wrap gap-2">
                {demandEntries.length > 0 ? (
                  demandEntries.map((entry) => (
                    <span
                      key={entry.type}
                      className="rounded-full border border-white/10 bg-white/4 px-3 py-1.5 text-sm font-semibold text-white/78"
                    >
                      {entry.amount}x{" "}
                      {
                        resourceTypeDisplayNames[
                          entry.type as keyof typeof resourceTypeDisplayNames
                        ]
                      }
                    </span>
                  ))
                ) : (
                  <span className="text-sm text-white/48">
                    Nenhuma demanda registrada.
                  </span>
                )}
              </div>
            </div>
          </SectionCard>
        </div>

        <div className="grid gap-6 xl:grid-cols-[1.1fr_1fr]">
          <SectionCard title={allocationLabel}>
            <div className="space-y-3">
              {allocatedResources.length > 0 ? (
                allocatedResources.map((resource) => (
                  <ResourceRow key={resource.id} resource={resource} />
                ))
              ) : (
                <div className="rounded-2xl border border-dashed border-white/10 px-4 py-8 text-sm text-white/48">
                  Nenhum recurso alocado confirmado até o momento.
                </div>
              )}
            </div>
          </SectionCard>

          <SectionCard
            title="Sugestão de alocação"
            className="border-[#53B7FF]/10 bg-[#172333]"
          >
            <div className="mb-4 flex flex-wrap items-center gap-3">
              <div className="rounded-2xl border border-[#3AFF8F]/14 bg-[#123126] px-4 py-3">
                <div className="text-[0.72rem] uppercase tracking-[0.18em] text-[#8cd5ab]">
                  Atendimento previsto
                </div>
                <div className="mt-1 text-lg font-semibold text-[#d4ffe4]">
                  {suggestion.fulfilledDemand}/{suggestion.totalDemand}
                </div>
              </div>

              {occurrence.suggestionUpdatedAt ? (
                <div className="rounded-2xl border border-white/8 bg-white/3 px-4 py-3 text-sm text-white/58">
                  Última sugestão salva em{" "}
                  {new Date(occurrence.suggestionUpdatedAt).toLocaleString(
                    "pt-BR",
                  )}
                </div>
              ) : null}
            </div>

            {suggestion.missingByType.length > 0 ? (
              <div className="mb-4 rounded-2xl border border-[#FFC857]/15 bg-[#3A2C12] px-4 py-3 text-sm text-[#FFE0A1]">
                Faltam recursos para cobrir totalmente a demanda:{" "}
                {suggestion.missingByType
                  .map((item) => `${item.missing}x ${item.label}`)
                  .join(", ")}
                .
              </div>
            ) : null}

            <div className="space-y-3">
              {suggestion.assignments.length > 0 ? (
                suggestion.assignments.map((resource) => (
                  <ResourceRow key={resource.id} resource={resource} />
                ))
              ) : (
                <div className="rounded-2xl border border-dashed border-white/10 px-4 py-8 text-sm text-white/48">
                  Não foi possível montar uma sugestão com os dados atuais.
                </div>
              )}
            </div>
          </SectionCard>
        </div>

        <div className="grid gap-8 xl:grid-cols-1">
          <SectionCard title="Histórico de status">
            <div className="space-y-4">
              {statusTimeline.map((entry, index) => {
                const isCurrent = index === statusTimeline.length - 1;

                return (
                  <div
                    key={`${entry.status}-${index}`}
                    className="flex items-start gap-4"
                  >
                    <div
                      className={`mt-1 flex h-9 w-9 shrink-0 items-center justify-center rounded-full border text-sm font-semibold ${
                        isCurrent
                          ? "border-[#3AFF8F]/25 bg-[#153527] text-[#9dffbf]"
                          : "border-white/10 bg-white/4 text-white/70"
                      }`}
                    >
                      {index + 1}
                    </div>
                    <div className="flex-1 rounded-2xl border border-white/6 bg-white/3 p-4">
                      <div className="flex flex-wrap items-center justify-between gap-3">
                        <div className="text-sm font-semibold text-white">
                          {incidentStatusDisplayNames[entry.status]}
                        </div>
                        <div className="flex items-center gap-2">
                          <span className="rounded-full border border-white/12 bg-white/4 px-2.5 py-1 text-xs font-medium text-white/80">
                            {entry.label}
                          </span>
                          {isCurrent ? (
                            <span className="rounded-full border border-[#3AFF8F]/20 bg-[#3AFF8F]/10 px-3 py-1 text-xs font-semibold text-[#8fffb6]">
                              Status atual
                            </span>
                          ) : null}
                        </div>
                      </div>
                      <div className="mt-2 text-sm text-white/56">
                        Etapa {index + 1} do fluxo desta ocorrência.
                      </div>
                    </div>
                  </div>
                );
              })}
            </div>
          </SectionCard>
        </div>
      </div>
    </main>
  );
}
