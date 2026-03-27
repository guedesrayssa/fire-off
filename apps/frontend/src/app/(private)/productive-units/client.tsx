"use client";

import { useEffect, useMemo, useState } from "react";
import Link from "next/link";
import { Icon } from "@/components/ui/icon";
import { Button } from "@/components/ui/button";
import { Table, type TableColumn } from "@/components/ui/table";
import { productiveUnitService } from "@/services/productive-unit.service";
import { ProductiveUnitResponseDTO } from "@/types/productive-unit";

function formatDate(dateString: string) {
  return new Date(dateString).toLocaleDateString("pt-BR", {
    day: "2-digit",
    month: "2-digit",
    year: "numeric",
  });
}

function formatCoordinate(value: number) {
  return value.toFixed(6);
}

function formatArea(value: number) {
  return value.toLocaleString("pt-BR", {
    minimumFractionDigits: 2,
    maximumFractionDigits: 2,
  });
}

function normalize(value: string) {
  return value.toLowerCase().trim();
}

export default function ProductiveUnitsClient() {
  const [units, setUnits] = useState<ProductiveUnitResponseDTO[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [search, setSearch] = useState("");

  useEffect(() => {
    async function loadUnits() {
      setIsLoading(true);
      try {
        const data = await productiveUnitService.findAll();
        setUnits(data);
      } catch (error) {
        console.error("Erro ao carregar unidades produtivas:", error);
        setUnits([]);
      } finally {
        setIsLoading(false);
      }
    }

    loadUnits();
    window.addEventListener("focus", loadUnits);

    return () => {
      window.removeEventListener("focus", loadUnits);
    };
  }, []);

  const totalArea = useMemo(
    () => units.reduce((acc, unit) => acc + unit.areaHectares, 0),
    [units]
  );

  const filteredUnits = useMemo(
    () =>
      units.filter((unit) => {
        if (search === "") return true;
        return (
          normalize(unit.name).includes(normalize(search)) ||
          normalize(unit.code).includes(normalize(search))
        );
      }),
    [units, search]
  );

  const activeFiltersCount = search.trim() !== "" ? 1 : 0;

  const columns: TableColumn<ProductiveUnitResponseDTO>[] = [
    {
      key: "name",
      header: "Nome",
      width: "25%",
      render: (unit) => (
        <span className="font-semibold tracking-tight text-white">
          {unit.name}
        </span>
      ),
    },
    {
      key: "code",
      header: "Codigo",
      width: "12%",
      render: (unit) => (
        <span className="inline-flex items-center rounded-md bg-white/8 px-2 py-0.5 font-mono text-[0.76rem] text-white/80">
          {unit.code}
        </span>
      ),
    },
    {
      key: "latitude",
      header: "Latitude",
      width: "14%",
      render: (unit) => (
        <span className="font-mono text-[0.78rem] text-white/80">
          {formatCoordinate(unit.latitude)}
        </span>
      ),
    },
    {
      key: "longitude",
      header: "Longitude",
      width: "14%",
      render: (unit) => (
        <span className="font-mono text-[0.78rem] text-white/80">
          {formatCoordinate(unit.longitude)}
        </span>
      ),
    },
    {
      key: "areaHectares",
      header: "Area (ha)",
      width: "12%",
      align: "right",
      render: (unit) => (
        <span className="text-[#73f5b4]">{formatArea(unit.areaHectares)}</span>
      ),
    },
    {
      key: "createdAt",
      header: "Criado em",
      width: "13%",
      align: "center",
      render: (unit) => (
        <span className="text-white/70">{formatDate(unit.createdAt)}</span>
      ),
    },
    {
      key: "actions",
      header: "Acoes",
      width: "10%",
      align: "right",
      render: (unit) => (
        <div className="flex justify-end">
          <Link
            href={`/productive-units/new?edit=${encodeURIComponent(unit.id)}`}
            className="inline-flex h-9 items-center gap-1.5 rounded-lg border border-white/18 bg-[#3a4558] px-2.5 text-[0.76rem] font-semibold text-white/90 shadow-[inset_0_1px_0_rgba(255,255,255,0.06)] transition-all duration-200 hover:border-white/30 hover:bg-[#4b586d] active:translate-y-px"
            aria-label={`Editar ${unit.name}`}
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
              Unidades Produtivas
            </h1>
          </div>

          <div className="ml-auto flex flex-wrap items-center justify-end gap-2.5 self-end">
            <Link href="/productive-units/new">
              <Button
                variant="primary"
                rounded="lg"
                size="md"
                className="px-7 py-2.5 text-[0.84rem] font-semibold shadow-[0_10px_22px_rgba(58,255,143,0.12)]"
              >
                Nova unidade
              </Button>
            </Link>
          </div>
        </div>

        <div className="mt-4 grid grid-cols-1 gap-2.5 md:grid-cols-3">
          <div className="dashboard-panel-soft rounded-2xl px-3.5 py-3">
            <p className="text-[0.62rem] font-semibold uppercase tracking-[0.15em] text-white/48">
              Total de unidades
            </p>
            <p className="mt-1 text-[1.22rem] font-semibold tracking-[-0.04em] text-white">
              {units.length}
            </p>
          </div>
          <div className="dashboard-panel-soft rounded-2xl border-[#3aff8f]/18 px-3.5 py-3">
            <p className="text-[0.62rem] font-semibold uppercase tracking-[0.15em] text-white/48">
              Area total (ha)
            </p>
            <p className="mt-1 text-[1.22rem] font-semibold tracking-[-0.04em] text-[#73f5b4]">
              {formatArea(totalArea)}
            </p>
          </div>
          <div className="dashboard-panel-soft rounded-2xl border-[#53b7ff]/18 px-3.5 py-3">
            <p className="text-[0.62rem] font-semibold uppercase tracking-[0.15em] text-white/48">
              Area media (ha)
            </p>
            <p className="mt-1 text-[1.22rem] font-semibold tracking-[-0.04em] text-[#7fd1ff]">
              {units.length > 0 ? formatArea(totalArea / units.length) : "0,00"}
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
            {filteredUnits.length} resultado(s)
            {activeFiltersCount > 0
              ? ` com ${activeFiltersCount} filtro(s) ativo(s)`
              : ""}
          </p>
        </div>

        <div className="grid grid-cols-1 gap-3 xl:grid-cols-12">
          <div className="relative xl:col-span-9">
            <div className="pointer-events-none absolute inset-y-0 left-3 flex items-center text-white/45">
              <Icon name="Search1Outlined" size={18} />
            </div>
            <input
              type="text"
              placeholder="Buscar por nome ou codigo"
              value={search}
              onChange={(event) => setSearch(event.target.value)}
              className="h-10 w-full rounded-xl border border-white/10 bg-[#182334] pl-10 pr-3 text-[0.88rem] text-white/90 placeholder:text-white/38 transition-all duration-200 focus:border-[#3AFF8F]/30 focus:outline-none"
            />
          </div>

          <div className="xl:col-span-3">
            <button
              type="button"
              onClick={() => setSearch("")}
              className="inline-flex h-10 w-full items-center justify-center rounded-xl border border-white/12 bg-white/3 px-3 text-[0.84rem] font-semibold text-white/80 transition-colors hover:border-[#53b7ff]/24 hover:bg-white/8 hover:text-white"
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
            Lista de unidades
          </h2>
        </div>

        <Table
          columns={columns}
          data={filteredUnits}
          keyExtractor={(unit) => unit.id}
          loading={isLoading}
          emptyMessage="Nenhuma unidade produtiva encontrada para os filtros atuais."
        />
      </section>
    </main>
  );
}
