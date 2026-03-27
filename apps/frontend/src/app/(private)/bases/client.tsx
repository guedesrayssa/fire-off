"use client";

import { useEffect, useMemo, useState } from "react";
import Link from "next/link";
import { Icon } from "@/components/ui/icon";
import { Button } from "@/components/ui/button";
import { Table, type TableColumn } from "@/components/ui/table";
import { baseStationService } from "@/services/base-station.service";
import { resourceService } from "@/services/resource.service";
import { BaseStationResponseDTO } from "@/types/base-station";

interface BaseWithResources extends BaseStationResponseDTO {
  resourceCount: number;
}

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

function normalize(value: string) {
  return value.toLowerCase().trim();
}

export default function BasesClient() {
  const [bases, setBases] = useState<BaseWithResources[]>([]);
  const [isLoading, setIsLoading] = useState(true);
  const [search, setSearch] = useState("");

  const loadData = async () => {
    setIsLoading(true);
    try {
      const [basesData, resourcesData] = await Promise.all([
        baseStationService.findAll(),
        resourceService.findAll(),
      ]);

      const resourceCountByBase = resourcesData.reduce(
        (acc, resource) => {
          if (resource.baseStationId) {
            acc[resource.baseStationId] = (acc[resource.baseStationId] || 0) + 1;
          }
          return acc;
        },
        {} as Record<string, number>
      );

      const basesWithResources: BaseWithResources[] = basesData.map((base) => ({
        ...base,
        resourceCount: resourceCountByBase[base.id] || 0,
      }));

      setBases(basesWithResources);
    } catch (error) {
      console.error("Erro ao carregar dados:", error);
      setBases([]);
    } finally {
      setIsLoading(true);
      setIsLoading(false);
    }
  };

  useEffect(() => {
    loadData();
    window.addEventListener("focus", loadData);

    return () => {
      window.removeEventListener("focus", loadData);
    };
  }, []);

  const totalResources = useMemo(
    () => bases.reduce((acc, base) => acc + base.resourceCount, 0),
    [bases]
  );

  const filteredBases = useMemo(() => {
    if (!search.trim()) return bases;
    const term = normalize(search);
    return bases.filter((base) => normalize(base.name).includes(term));
  }, [bases, search]);

  const activeFiltersCount = search.trim() !== "" ? 1 : 0;

  const handleDelete = async (id: string, name: string) => {
    if (!confirm(`Tem certeza que deseja excluir a base "${name}"?`)) return;
    try {
      await baseStationService.delete(id);
      await loadData();
    } catch (error: any) {
      alert(error?.message || "Erro ao excluir base");
    }
  };

  const columns: TableColumn<BaseWithResources>[] = [
    {
      key: "name",
      header: "Nome",
      width: "30%",
      render: (base) => (
        <span className="font-semibold tracking-tight text-white">
          {base.name}
        </span>
      ),
    },
    {
      key: "latitude",
      header: "Latitude",
      width: "18%",
      render: (base) => (
        <span className="font-mono text-[0.78rem] text-white/80">
          {formatCoordinate(base.latitude)}
        </span>
      ),
    },
    {
      key: "longitude",
      header: "Longitude",
      width: "18%",
      render: (base) => (
        <span className="font-mono text-[0.78rem] text-white/80">
          {formatCoordinate(base.longitude)}
        </span>
      ),
    },
    {
      key: "resourceCount",
      header: "Recursos",
      width: "12%",
      align: "center",
      render: (base) => (
        <span className="inline-flex min-w-[2rem] items-center justify-center rounded-full bg-[#3aff8f]/12 px-2.5 py-0.5 text-[0.78rem] font-semibold text-[#73f5b4]">
          {base.resourceCount}
        </span>
      ),
    },
    {
      key: "createdAt",
      header: "Criado em",
      width: "14%",
      align: "center",
      render: (base) => (
        <span className="text-white/70">{formatDate(base.createdAt)}</span>
      ),
    },
    {
      key: "actions",
      header: "Ações",
      width: "12%",
      align: "right",
      render: (base) => (
        <div className="flex justify-end gap-2">
          <Link
            href={`/bases/new?edit=${encodeURIComponent(base.id)}`}
            className="inline-flex h-9 w-9 items-center justify-center rounded-lg border border-white/18 bg-[#3a4558] text-white/90 shadow-[inset_0_1px_0_rgba(255,255,255,0.06)] transition-all duration-200 hover:border-white/30 hover:bg-[#4b586d] active:translate-y-px"
            title="Editar base"
          >
            <Icon name="PenToSquareSolid" size={14} />
          </Link>
          <button
            onClick={() => handleDelete(base.id, base.name)}
            className="inline-flex h-9 w-9 items-center justify-center rounded-lg border border-red-500/30 bg-red-500/10 text-red-400 transition-all duration-200 hover:border-red-500/50 hover:bg-red-500/20 active:translate-y-px"
            title="Excluir base"
          >
            <Icon name="MinusOutlined" size={15} />
          </button>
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
              Bases
            </h1>
          </div>

          <div className="ml-auto flex flex-wrap items-center justify-end gap-2.5 self-end">
            <Link href="/bases/new">
              <Button
                variant="primary"
                rounded="lg"
                size="md"
                className="px-7 py-2.5 text-[0.84rem] font-semibold shadow-[0_10px_22px_rgba(58,255,143,0.12)]"
              >
                Nova base
              </Button>
            </Link>
          </div>
        </div>

        <div className="mt-4 grid grid-cols-1 gap-2.5 md:grid-cols-3">
          <div className="dashboard-panel-soft rounded-2xl px-3.5 py-3">
            <p className="text-[0.62rem] font-semibold uppercase tracking-[0.15em] text-white/48">
              Total de bases
            </p>
            <p className="mt-1 text-[1.22rem] font-semibold tracking-[-0.04em] text-white">
              {bases.length}
            </p>
          </div>
          <div className="dashboard-panel-soft rounded-2xl border-[#3aff8f]/18 px-3.5 py-3">
            <p className="text-[0.62rem] font-semibold uppercase tracking-[0.15em] text-white/48">
              Total de recursos
            </p>
            <p className="mt-1 text-[1.22rem] font-semibold tracking-[-0.04em] text-[#73f5b4]">
              {totalResources}
            </p>
          </div>
          <div className="dashboard-panel-soft rounded-2xl border-[#53b7ff]/18 px-3.5 py-3">
            <p className="text-[0.62rem] font-semibold uppercase tracking-[0.15em] text-white/48">
              Média por base
            </p>
            <p className="mt-1 text-[1.22rem] font-semibold tracking-[-0.04em] text-[#7fd1ff]">
              {bases.length > 0 ? (totalResources / bases.length).toFixed(1) : 0}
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
            {filteredBases.length} resultado(s)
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
              placeholder="Buscar por nome da base"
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
            Lista de bases
          </h2>
        </div>

        <Table
          columns={columns}
          data={filteredBases}
          keyExtractor={(base) => base.id}
          loading={isLoading}
          emptyMessage="Nenhuma base encontrada para os filtros atuais."
        />
      </section>
    </main>
  );
}
