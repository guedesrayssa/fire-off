"use client";

import { useEffect, useMemo, useState } from "react";
import Link from "next/link";
import { Icon } from "@/components/ui/icon";
import { Button } from "@/components/ui/button";
import { Table, type TableColumn } from "@/components/ui/table";
import { resourceService } from "@/services/resource.service";
import { baseService } from "@/services/base.service";
import { resourceStatusLabels, resourceTypeLabels } from "./types";
import { statusBadges, typeBadges } from "./typesBadge";
import type { ResourceOld as Resource } from "./types";

function countResourceStatus(resources: Resource[]) {
  return resources.reduce(
    (accumulator, resource) => {
      if (resource.status === "DISPATCHED") accumulator.inUse += 1;
      if (resource.status === "AVAILABLE") accumulator.available += 1;
      if (resource.status === "MAINTENANCE") accumulator.maintenance += 1;
      return accumulator;
    },
    { inUse: 0, available: 0, maintenance: 0 },
  );
}

function normalize(value: string) {
  return value.toLowerCase().trim();
}

export default function ResourcesClient() {
  const [resources, setResources] = useState<Resource[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [search, setSearch] = useState("");
  const [selectedUf, setSelectedUf] = useState("TODOS");
  const [selectedStatus, setSelectedStatus] = useState("TODOS");
  const [selectedType, setSelectedType] = useState("TODOS");

  useEffect(() => {
    async function refreshResources() {
      setIsLoading(true);
      try {
        const [realResources, bases] = await Promise.all([
          resourceService.findAll(),
          baseService.findAll(),
        ]);

        const baseMap = bases.reduce(
          (acc, b) => ({ ...acc, [b.id]: b.name }),
          {} as Record<string, string>,
        );

        const legacyFormatted: Resource[] = realResources.map((r) => {
          let kind: "PLANE" | "HELICOPTER" | "TRUCK" = "TRUCK";
          if (r.type === "AIRPLANE") kind = "PLANE";
          else if (r.type === "HELICOPTER") kind = "HELICOPTER";
          else if (r.type === "WATER_TRUCK") kind = "TRUCK";

          return {
            id: r.id,
            name: r.name,
            kind: kind,
            type: r.type as any,
            status: r.status as any,
            uf: "SP",
            baseName: r.baseStationId
              ? baseMap[r.baseStationId] || "Desconhecido"
              : "Sem Base",
            linkedBaseId: r.baseStationId || undefined,
            location: r.latitude
              ? { latitude: r.latitude, longitude: r.longitude! }
              : undefined,
          };
        });

        setResources(legacyFormatted);
      } catch (err) {
        console.error("Erro ao carregar recursos:", err);
        setResources([]);
      } finally {
        setIsLoading(false);
      }
    }

    refreshResources();
    window.addEventListener("focus", refreshResources);
    window.addEventListener("storage", refreshResources);

    return () => {
      window.removeEventListener("focus", refreshResources);
      window.removeEventListener("storage", refreshResources);
    };
  }, []);

  const { inUse, available, maintenance } = countResourceStatus(resources);

  const ufOptions = useMemo(
    () => [...new Set(resources.map((resource) => resource.uf))].sort(),
    [resources],
  );
  const statusOptions = useMemo(
    () =>
      [
        ...new Set(
          resources
            .map((resource) => resource.status as string | null | undefined)
            .filter((s): s is string => Boolean(s) && Object.prototype.hasOwnProperty.call(resourceStatusLabels, s!)),
        ),
      ].sort(),
    [resources],
  );
  const typeOptions = useMemo(
    () =>
      [
        ...new Set(
          resources
            .map((resource) => resource.kind as string | null | undefined)
            .filter((k): k is string => Boolean(k) && Object.prototype.hasOwnProperty.call(resourceTypeLabels, k!)),
        ),
      ].sort(),
    [resources],
  );

  const filteredResources = useMemo(
    () =>
      resources.filter((resource) => {
        const matchesUf = selectedUf === "TODOS" || resource.uf === selectedUf;
        const matchesStatus =
          selectedStatus === "TODOS" || resource.status === selectedStatus;
        const matchesType =
          selectedType === "TODOS" || resource.kind === selectedType;
        const matchesSearch =
          search === "" ||
          normalize(
            [
              resource.kind,
              resource.id,
              resource.uf,
              resource.baseName,
              resource.status,
            ].join(" "),
          ).includes(normalize(search));

        return matchesUf && matchesStatus && matchesType && matchesSearch;
      }),
    [resources, search, selectedStatus, selectedType, selectedUf],
  );

  const activeFiltersCount = [
    selectedUf !== "TODOS",
    selectedStatus !== "TODOS",
    selectedType !== "TODOS",
    search.trim() !== "",
  ].filter(Boolean).length;

  const columns: TableColumn<Resource>[] = [
    {
      key: "kind",
      header: "Tipo",
      width: "17%",
      render: (resource) => typeBadges[resource.kind],
    },
    {
      key: "id",
      header: "ID",
      width: "19%",
      render: (resource) => (
        <span className="font-mono text-[0.78rem] tracking-tight text-white/80">
          {resource.id}
        </span>
      ),
    },
    {
      key: "uf",
      header: "Estado",
      width: "10%",
      align: "center",
    },
    {
      key: "baseName",
      header: "Base",
      width: "29%",
      render: (resource) => (
        <span className="text-white/88">{resource.baseName}</span>
      ),
    },
    {
      key: "status",
      header: "Status",
      width: "18%",
      align: "center",
      render: (resource) => statusBadges[resource.status],
    },
    {
      key: "actions",
      header: "Acoes",
      width: "10%",
      align: "right",
      render: (resource) => (
        <div className="flex justify-end">
          <Link
            href={`/resources/new?edit=${encodeURIComponent(resource.id)}`}
            className="inline-flex h-9 items-center gap-1.5 rounded-lg border border-white/18 bg-[#3a4558] px-2.5 text-[0.76rem] font-semibold text-white/90 shadow-[inset_0_1px_0_rgba(255,255,255,0.06)] transition-all duration-200 hover:border-white/30 hover:bg-[#4b586d] active:translate-y-px"
            aria-label={`Editar ${resource.id}`}
          >
            <Icon name="PenToSquareSolid" size={14} />
            Editar
          </Link>
        </div>
      ),
    },
  ];

  return (
    <main className="dashboard-shell flex flex-col gap-8 text-[0.9rem] lg:gap-10">
      <section className="dashboard-panel animate-dashboard-in overflow-hidden px-4 py-4 sm:px-5 sm:py-5">
        <div className="flex flex-col gap-5 xl:flex-row xl:items-end xl:justify-between">
          <div className="max-w-3xl">
            <h1
              className="text-[1.55rem] font-semibold text-white sm:text-[1.82rem] lg:text-[1.98rem]"
              style={{ letterSpacing: "-0.02em" }}
            >
              Recursos
            </h1>
          </div>

          <div className="ml-auto flex flex-wrap items-center justify-end gap-2.5 self-end">
            <Link href="/resources/new">
              <Button
                variant="primary"
                rounded="lg"
                size="md"
                className="px-7 py-2.5 text-[0.84rem] font-semibold shadow-[0_10px_22px_rgba(58,255,143,0.12)]"
              >
                Novo recurso
              </Button>
            </Link>
          </div>
        </div>

        <div className="mt-4 grid grid-cols-1 gap-2.5 md:grid-cols-2 xl:grid-cols-4">
          <div className="dashboard-panel-soft rounded-2xl px-3.5 py-3">
            <p className="text-[0.62rem] font-semibold uppercase tracking-[0.15em] text-white/48">
              Total
            </p>
            <p className="mt-1 text-[1.22rem] font-semibold tracking-[-0.04em] text-white">
              {resources.length}
            </p>
          </div>
          <div className="dashboard-panel-soft rounded-2xl border-[#53b7ff]/18 px-3.5 py-3">
            <p className="text-[0.62rem] font-semibold uppercase tracking-[0.15em] text-white/48">
              Em uso
            </p>
            <p className="mt-1 text-[1.22rem] font-semibold tracking-[-0.04em] text-[#7fd1ff]">
              {inUse}
            </p>
          </div>
          <div className="dashboard-panel-soft rounded-2xl border-[#3aff8f]/18 px-3.5 py-3">
            <p className="text-[0.62rem] font-semibold uppercase tracking-[0.15em] text-white/48">
              Disponiveis
            </p>
            <p className="mt-1 text-[1.22rem] font-semibold tracking-[-0.04em] text-[#73f5b4]">
              {available}
            </p>
          </div>
          <div className="dashboard-panel-soft rounded-2xl border-[#ff6969]/18 px-3.5 py-3">
            <p className="text-[0.62rem] font-semibold uppercase tracking-[0.15em] text-white/48">
              Manutencao
            </p>
            <p className="mt-1 text-[1.22rem] font-semibold tracking-[-0.04em] text-[#ff8b8b]">
              {maintenance}
            </p>
          </div>
        </div>
      </section>

      <section className="dashboard-panel animate-dashboard-in dashboard-delay-1 px-4 py-4 sm:px-5">
        <div className="mb-4 flex flex-col gap-1.5 xl:flex-row xl:items-end xl:justify-between">
          <div>
            <h2
              className="dashboard-section-title"
              style={{ letterSpacing: "-0.02em" }}
            >
              Filtros
            </h2>
          </div>
          <p className="text-[0.78rem] font-medium text-white/55">
            {filteredResources.length} resultado(s)
            {activeFiltersCount > 0
              ? ` com ${activeFiltersCount} filtro(s) ativo(s)`
              : ""}
          </p>
        </div>

        <div className="grid grid-cols-1 gap-3 xl:grid-cols-12">
          <div className="relative xl:col-span-5">
            <div className="pointer-events-none absolute inset-y-0 left-3 flex items-center text-white/45">
              <Icon name="Search1Outlined" size={18} />
            </div>
            <input
              type="text"
              placeholder="Buscar por id, base, tipo ou status"
              value={search}
              onChange={(event) => setSearch(event.target.value)}
              className="h-10 w-full rounded-xl border border-white/10 bg-[#182334] pl-10 pr-3 text-[0.88rem] text-white/90 placeholder:text-white/38 transition-all duration-200 focus:border-[#3AFF8F]/30 focus:outline-none"
            />
          </div>

          <div className="grid grid-cols-1 gap-3 sm:grid-cols-2 xl:col-span-7 xl:grid-cols-4">
            <div className="relative">
              <select
                value={selectedUf}
                onChange={(event) => setSelectedUf(event.target.value)}
                className="h-10 w-full appearance-none rounded-xl border border-white/10 bg-[#182334] px-3 pr-9 text-[0.84rem] text-white/90 transition-all duration-200 focus:border-[#3AFF8F]/30 focus:outline-none"
              >
                <option value="TODOS">Estados</option>
                {ufOptions.map((uf) => (
                  <option key={uf} value={uf}>
                    {uf}
                  </option>
                ))}
              </select>
              <span className="pointer-events-none absolute inset-y-0 right-3 flex items-center text-white/60">
                <Icon name="ChevronDownSolid" size={14} />
              </span>
            </div>

            <div className="relative">
              <select
                value={selectedStatus}
                onChange={(event) => setSelectedStatus(event.target.value)}
                className="h-10 w-full appearance-none rounded-xl border border-white/10 bg-[#182334] px-3 pr-9 text-[0.84rem] text-white/90 transition-all duration-200 focus:border-[#3AFF8F]/30 focus:outline-none"
              >
                <option value="TODOS">Status</option>
                {statusOptions.map((status) => (
                  <option key={status} value={status}>
                    {resourceStatusLabels[status]}
                  </option>
                ))}
              </select>
              <span className="pointer-events-none absolute inset-y-0 right-3 flex items-center text-white/60">
                <Icon name="ChevronDownSolid" size={14} />
              </span>
            </div>

            <div className="relative">
              <select
                value={selectedType}
                onChange={(event) => setSelectedType(event.target.value)}
                className="h-10 w-full appearance-none rounded-xl border border-white/10 bg-[#182334] px-3 pr-9 text-[0.84rem] text-white/90 transition-all duration-200 focus:border-[#3AFF8F]/30 focus:outline-none"
              >
                <option value="TODOS">Tipo</option>
                {typeOptions.map((type) => (
                  <option key={type} value={type}>
                    {resourceTypeLabels[type]}
                  </option>
                ))}
              </select>
              <span className="pointer-events-none absolute inset-y-0 right-3 flex items-center text-white/60">
                <Icon name="ChevronDownSolid" size={14} />
              </span>
            </div>

            <button
              type="button"
              onClick={() => {
                setSearch("");
                setSelectedUf("TODOS");
                setSelectedStatus("TODOS");
                setSelectedType("TODOS");
              }}
              className="inline-flex h-10 items-center justify-center rounded-xl border border-white/12 bg-white/3 px-3 text-[0.84rem] font-semibold text-white/80 transition-colors hover:border-[#53b7ff]/24 hover:bg-white/8 hover:text-white"
            >
              Limpar filtros
            </button>
          </div>
        </div>
      </section>

      <section className="animate-dashboard-in dashboard-delay-2">
        <div className="mb-3 flex flex-col gap-1">
          <h2
            className="dashboard-section-title"
            style={{ letterSpacing: "-0.02em" }}
          >
            Lista de recursos
          </h2>
        </div>

        <Table
          columns={columns}
          data={filteredResources}
          keyExtractor={(resource) => resource.id}
          loading={isLoading}
          emptyMessage="Nenhum recurso encontrado para os filtros atuais."
        />
      </section>
    </main>
  );
}
