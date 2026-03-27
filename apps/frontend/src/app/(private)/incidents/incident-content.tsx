"use client";

import { useSearchParams } from "next/navigation";
import { useState, useEffect, Suspense } from "react";
import { useRouter } from "next/navigation";
import { IncidentStatus } from "@/types";
import { IncidentResponseDTO } from "@/types";
import { incidentService } from "@/services/incident.service";
import { KanbanColumn } from "@/components/specific/incident/kanban-column";

function InnerContent({ data: initialData }: { data: IncidentResponseDTO[] }) {
  const router = useRouter();
  const searchParams = useSearchParams();
  const view = searchParams?.get("view") || "quadro";
  const [incidents, setIncidents] =
    useState<IncidentResponseDTO[]>(initialData);
  const [selectedItem, setSelectedItem] = useState<IncidentResponseDTO | null>(null);

  useEffect(() => {
    setIncidents(initialData);

    const targetId = searchParams?.get('id');
    if (targetId && initialData.length > 0) {
      const target = initialData.find((i) => i.id === targetId);
      if (target) {
        setSelectedItem(target);
      }
    }
  }, [initialData, searchParams]);

  const searchQuery = searchParams?.get("search")?.toLowerCase() || "";
  const filterSeverity = searchParams?.get("severity") || "";
  const filterRegion = searchParams?.get("region") || "";

  const getRegion = (latitude: number) => {
    if (latitude >= -5) return "norte";
    if (latitude >= -13) return "nordeste";
    if (latitude >= -20) return "centro-oeste";
    if (latitude >= -24) return "sudeste";
    return "sul";
  };

  const getSeverityStyles = (level: number) => {
    if (level >= 5) {
      return "border-[#ff4d5e]/60 bg-[#ff4d5e]/10 text-[#ff6978]";
    }
    if (level >= 4) {
      return "border-[#ff922b]/60 bg-[#ff922b]/10 text-[#ffad5a]";
    }
    if (level >= 3) {
      return "border-[#ffd43b]/55 bg-[#ffd43b]/10 text-[#ffe066]";
    }
    return "border-[#20c997]/55 bg-[#20c997]/10 text-[#44e0b1]";
  };

  const handleDragOver = (e: React.DragEvent) => {
    e.preventDefault();
  };

  const handleDrop = async (e: React.DragEvent, status: IncidentStatus) => {
    e.preventDefault();
    const id = e.dataTransfer.getData("incidentId");
    if (id) {
      setIncidents((prev) =>
        prev.map((o) =>
          o.id === id
            ? {
                ...o,
                status: status,
                // statusHistory: [...o.statusHistory, status], -> no futuro servir como histórico de status
              }
            : o,
        ),
      );

      try {
        await incidentService.updateStatus(id, status);
        const latest = await incidentService.findAll();
        setIncidents(latest);
      } catch (err) {
        console.error(err);
      }
    }
  };

  const filteredData = incidents.filter((d) => {
    const matchesSearch =
      searchQuery === "" ||
      d.id.toLowerCase().includes(searchQuery) ||
      (d.productiveUnit?.name || "").toLowerCase().includes(searchQuery);

    const matchesSeverity =
      filterSeverity === "" ||
      (filterSeverity === "baixa" && d.level <= 2) ||
      (filterSeverity === "media" && d.level === 3) ||
      (filterSeverity === "alta" && d.level === 4) ||
      (filterSeverity === "critica" && d.level >= 5);

    const matchesRegion =
      filterRegion === "" || getRegion(d.latitude) === filterRegion;

    return matchesSearch && matchesSeverity && matchesRegion;
  });

  const pending = filteredData.filter((d) => d.status === IncidentStatus.OPEN);
  const inProgress = filteredData.filter(
    (d) => d.status === IncidentStatus.IN_PROGRESS,
  );
  const done = filteredData.filter((d) => d.status === IncidentStatus.SOLVED);

  return (
    <>
      {view === "lista" ? (
        <div className="dashboard-panel px-3 py-3 sm:px-4 sm:py-4">
          <div className="flex flex-col gap-4">
            {[
              {
                title: "Pendentes",
                count: pending.length,
                items: pending,
                status: IncidentStatus.OPEN,
              },
              {
                title: "Em andamento",
                count: inProgress.length,
                items: inProgress,
                status: IncidentStatus.IN_PROGRESS,
              },
              {
                title: "Finalizadas",
                count: done.length,
                items: done,
                status: IncidentStatus.SOLVED,
              },
            ].map((section) => (
              <div
                key={section.title}
                className="dashboard-panel-soft flex flex-col gap-3 rounded-xl px-3.5 py-3"
                onDragOver={handleDragOver}
                onDrop={(e) => handleDrop(e, section.status)}
              >
                <div className="flex items-center gap-2">
                  <h2 className="text-[0.95rem] font-semibold text-white">
                    {section.title}
                  </h2>
                  <span className="inline-flex h-6 min-w-6 items-center justify-center rounded-full bg-[#3AFF8F]/12 px-2 text-[0.72rem] font-semibold text-[#73f5b4]">
                    {section.count}
                  </span>
                </div>

                <div className="flex flex-col gap-2.5">
                  {section.items.map((item) => (
                    <div
                      key={item.id}
                      draggable
                      onDragStart={(e) => {
                        e.dataTransfer.setData("incidentId", item.id);
                      }}
                      className="dashboard-panel-soft dashboard-panel-hover flex items-center justify-between gap-3 rounded-xl px-3 py-2.5"
                    >
                      <div className="flex min-w-0 items-center gap-3 sm:gap-6">
                        <div
                          className={`inline-flex h-8 min-w-8 items-center justify-center rounded-full border px-2 text-[0.72rem] font-bold tracking-[-0.02em] ${getSeverityStyles(item.level)}`}
                        >
                          {item.level}
                        </div>

                        <span className="w-20 shrink-0 text-[0.74rem] font-semibold text-white/84">
                          ID {item.id.substring(0, 8)}
                        </span>

                        <span className="w-44 truncate text-[0.78rem] text-white/72 sm:w-56">
                          {item.productiveUnit?.name || "Sem Unidade"}
                        </span>
                      </div>

                      <button
                        onClick={() => router.push(`/incidents/${item.id}`)}
                        className="inline-flex h-8 items-center rounded-lg border border-[#53b7ff]/20 bg-[#243247] px-3 text-[0.76rem] font-semibold text-[#9edcff] transition-colors hover:border-[#53b7ff]/35 hover:bg-[#2c3d56]"
                      >
                        Visualizar
                      </button>
                    </div>
                  ))}
                  {section.items.length === 0 && (
                    <div className="rounded-lg border border-dashed border-white/10 px-3 py-4 text-center text-[0.76rem] text-white/42">
                      Nenhuma ocorrência nesta coluna.
                    </div>
                  )}
                </div>
              </div>
            ))}
          </div>
        </div>
      ) : (
        <div className="flex w-full min-h-128 gap-3 overflow-x-auto pb-1">
          {[
            {
              title: "Pendentes",
              count: pending.length,
              status: IncidentStatus.OPEN,
              items: pending,
            },
            {
              title: "Em andamento",
              count: inProgress.length,
              status: IncidentStatus.IN_PROGRESS,
              items: inProgress,
            },
            {
              title: "Finalizadas",
              count: done.length,
              status: IncidentStatus.SOLVED,
              items: done,
            },
          ].map((col) => (
            <KanbanColumn
              key={col.title}
              title={col.title}
              count={col.count}
              status={col.status}
              items={col.items}
              onDrop={handleDrop}
              onDragOver={handleDragOver}
              onViewItem={(item) => router.push(`/incidents/${item.id}`)}
            />
          ))}
        </div>
      )}
    </>
  );
}

export function IncidentContent(props: { data: IncidentResponseDTO[] }) {
  return (
    <Suspense
      fallback={
        <div className="flex-1 flex items-center justify-center text-gray-400">
          Carregando quadro...
        </div>
      }
    >
      <InnerContent {...props} />
    </Suspense>
  );
}
