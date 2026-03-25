"use client";

import {
  MapComponent,
  MapSearchFilters,
  MapFiltersProvider,
} from "@/components/ui/map";
import { GoogleMapsAPIProvider } from "@/contexts/map-context";
import { MapSearchProvider } from "@/contexts/map-search-context";
import { Table, TableColumn } from "@/components/ui/table";
import { InfoCard } from "@/components/specific/home/info-card";
import { Icon } from "@/components/ui/icon";
import { Button } from "@/components/ui/button";
import { Footer } from "@/components/ui/footer";
import { ReportsOverview } from "@/components/specific/home/reports-overview";
import { ResponseTimeChart } from "@/components/specific/home/response-time-chart";
import { IncidentFilterBar } from "@/components/specific/incident/incidentfilterbar";
import { useEffect, useState, Suspense } from "react";
import {
  fetchStatistics,
  type StatisticsResponse,
} from "@/services/mock-api";
import { incidentService } from "@/services/incident.service";
import { IncidentResponseDTO } from "@/types/incident";
import Link from "next/link";
import { RiskHeatmap } from "@/components/specific/home/risk-heatmap";

const getSeverityStyles = (level: number) => {
  if (level >= 5) {
    return "border-[#ff4d5e]/60 bg-[#ff4d5e]/10 text-[#ff6978] shadow-[inset_0_1px_0_rgba(255,255,255,0.04)]";
  }
  if (level >= 4) {
    return "border-[#ff922b]/60 bg-[#ff922b]/10 text-[#ffad5a] shadow-[inset_0_1px_0_rgba(255,255,255,0.04)]";
  }
  if (level >= 3) {
    return "border-[#ffd43b]/55 bg-[#ffd43b]/10 text-[#ffe066] shadow-[inset_0_1px_0_rgba(255,255,255,0.04)]";
  }
  return "border-[#20c997]/55 bg-[#20c997]/10 text-[#44e0b1] shadow-[inset_0_1px_0_rgba(255,255,255,0.04)]";
};

const SeverityCircle = ({ level }: { level?: number }) => {
  if (level === undefined) return <span>-</span>;

  return (
    <span
      className={`inline-flex h-8 min-w-8 items-center justify-center rounded-full border px-2 text-[0.72rem] font-bold tracking-[-0.02em] ${getSeverityStyles(level)}`}
    >
      {level}
    </span>
  );
};

const CapacityIndicator = ({ capacity = 1 }: { capacity?: number }) => {
  const percentage = Math.max(0, Math.min(1, capacity));
  const deg = percentage * 360;

  let color = "#334763";
  if (percentage >= 1) color = "#20c997";
  else if (percentage >= 0.5) color = "#ff922b";
  else if (percentage > 0) color = "#ffd43b";

  return (
    <div
      className="ml-2 inline-block h-4 w-4 rounded-full border border-[#32445E] align-middle"
      style={{
        background: `conic-gradient(${color} ${deg}deg, #32445E ${deg}deg)`,
      }}
    />
  );
};

const CheckIcon = () => (
  <svg
    width="16"
    height="16"
    viewBox="0 0 24 24"
    fill="none"
    stroke="currentColor"
    strokeWidth="2.5"
    strokeLinecap="round"
    strokeLinejoin="round"
  >
    <polyline points="20 6 9 17 4 12"></polyline>
  </svg>
);

const baseColumns: TableColumn<IncidentResponseDTO>[] = [
  { key: "id", header: "ID", width: "12%", render: (row) => row.id.substring(0, 8) },
<<<<<<< HEAD
  { key: "status", header: "Status", width: "12%", align: "center", render: (row) => row.statusDisplayName },
=======
  { key: "statusDisplayName", header: "Estado", width: "12%", align: "center", render: (row) => row.statusDisplayName },
>>>>>>> f3d803d (fix: rotas e integração com novo backend)
  {
    key: "level",
    header: "Grau de severidade",
    width: "20%",
    align: "center",
    render: (row) => <SeverityCircle level={row.level} />,
  },
];

const ongoingColumns: TableColumn<IncidentResponseDTO>[] = [
  ...baseColumns,
  {
    key: "productiveUnit",
    header: "Unidade Produtiva",
    width: "35%",
    align: "center",
    render: (row) => row.productiveUnit?.name || "N/A",
  },
  {
    key: "createdAt",
    header: "Data de criação",
    width: "21%",
    align: "right",
    render: (row) => new Date(row.createdAt).toLocaleDateString("pt-BR"),
  },
];

export default function Home() {
  const [role, setRole] = useState<"operador" | "executivo">("operador");
<<<<<<< HEAD
  const [statistics, setStatistics] = useState<StatisticsResponse | null>(null);
  const [incidents, setIncidents] = useState<IncidentResponseDTO[]>([]);
  const [acceptedOccurrence, setAcceptedOccurrence] = useState<string | null>(
    null,
  );
=======
  const [statistics, setStatistics] = useState<DashboardStatisticsDTO | null>(null);
  const [user, setUser] = useState<UserResponseDTO | null>(null);
  const [incidents, setIncidents] = useState<IncidentResponseDTO[]>([]);
  const [acceptedIncident, setAcceptedIncident] = useState<string | null>(null);
>>>>>>> f3d803d (fix: rotas e integração com novo backend)

  useEffect(() => {
    async function loadHomeData() {
      try {
        const [statisticsResponse, incidentsResponse, userData] = await Promise.all([
          statisticsService.getDashboardStatistics(),
          incidentService.findAllActive(),
          getMe().catch(() => null)
        ]);

        setStatistics(statisticsResponse);
        setIncidents(incidentsResponse);
<<<<<<< HEAD
=======
        setUser(userData as any);
>>>>>>> f3d803d (fix: rotas e integração com novo backend)
      } catch {
        setStatistics(null);
        setIncidents([]);
      }
    }

    const storedRole = localStorage.getItem("user_role") as
      | "operador"
      | "executivo";
    if (storedRole) setRole(storedRole);

    loadHomeData();
  }, []);

  const unattendedColumns: TableColumn<IncidentResponseDTO>[] = [
    ...baseColumns,
    {
      key: "productiveUnit",
<<<<<<< HEAD
      header: "Unidade Produtiva",
=======
      header: "Recursos recomendados / capacidade local",
>>>>>>> f3d803d (fix: rotas e integração com novo backend)
      width: "30%",
      align: "center",
      render: (row) => (
        <div className="flex items-center justify-center">
          <span>{row.productiveUnit?.name || 'S/N'}</span>
          <CapacityIndicator capacity={0.5} />
        </div>
      ),
    },
    {
<<<<<<< HEAD
      key: "createdAt",
      header: "Data de criação",
      width: "15%",
      align: "center",
      render: (row) => new Date(row.createdAt).toLocaleDateString("pt-BR"),
    },
    {
=======
>>>>>>> f3d803d (fix: rotas e integração com novo backend)
      key: "actions",
      header: "",
      width: "11%",
      align: "right",
      render: (row) => (
        <div className="flex items-center justify-end gap-1.5 pr-1.5">
          <button
            type="button"
            onClick={async (e) => {
              e.stopPropagation();
              await incidentService.confirm(row.id);
              const incidentsResponse = await incidentService.findAllActive();
              setIncidents(incidentsResponse);
<<<<<<< HEAD
              setAcceptedOccurrence(row.id.substring(0, 8));
              setTimeout(() => setAcceptedOccurrence(null), 5000);
=======
              setAcceptedIncident(row.id.substring(0, 8));
              setTimeout(() => setAcceptedIncident(null), 5000);
>>>>>>> f3d803d (fix: rotas e integração com novo backend)
            }}
            className="flex h-7.5 w-7.5 items-center justify-center rounded-lg bg-[#18c58f] text-white transition-all duration-200 hover:bg-[#12d99b]"
            title="Aceitar alocação recomendada"
          >
            <CheckIcon />
          </button>
          <Link
<<<<<<< HEAD
            href={`/occurrences/${row.id}/edit`}
=======
            href={`/incidents?view=quadro`}
>>>>>>> f3d803d (fix: rotas e integração com novo backend)
            onClick={(e) => e.stopPropagation()}
            className="flex h-7.5 w-7.5 items-center justify-center rounded-lg border border-[#53b7ff]/18 bg-[#243247] text-[#7fd1ff] transition-all duration-200 hover:border-[#53b7ff]/30 hover:bg-[#2b3a52] hover:text-[#a2e0ff]"
            title="Editar alocação"
          >
            <Icon name="PenToSquareSolid" size={15} />
          </Link>
        </div>
      ),
    },
  ];

<<<<<<< HEAD
  const userName = statistics?.userName ?? "Usuario";
  const dashboardStatistics = statistics?.statistics;
  const unattendedIncidents = incidents.filter(i => i.status === "OPEN");
  const ongoingIncidents = incidents.filter(i => i.status === "IN_PROGRESS");
=======
  const userName = user?.name ?? "Usuário";
  const dashboardStatistics = statistics;
  const unattendedIncidents = incidents.filter(i => i.status === IncidentStatus.OPEN || i.status === IncidentStatus.WAITING_OPERATOR);
  const ongoingIncidents = incidents.filter(i => i.status === IncidentStatus.IN_PROGRESS);
>>>>>>> f3d803d (fix: rotas e integração com novo backend)
  const isOperator = role === "operador";

  return (
    <GoogleMapsAPIProvider>
      <MapFiltersProvider>
        <MapSearchProvider>
          <main className="dashboard-shell flex flex-col gap-10 lg:gap-12">
            <section className="dashboard-panel animate-dashboard-in overflow-hidden px-4 py-4 sm:px-5 sm:py-5">
              <div className="flex flex-col gap-5 xl:flex-row xl:items-end xl:justify-between">
                <div className="max-w-3xl">
                  <h1 className="text-[1.55rem] font-semibold tracking-[-0.07em] text-white sm:text-[1.82rem] lg:text-[1.98rem]">
                    Bem-vindo(a),{" "}
                    <span className="text-green-accent">{userName}</span>
                  </h1>
                  <p className="mt-2 max-w-2xl text-[0.74rem] leading-5 text-white/62">
                    Acompanhe rapidamente o status das ocorrências, a
                    disponibilidade dos recursos e os principais pontos de
                    atenção do dia em um painel mais claro e orientado à ação.
                  </p>
                </div>

                <div className="ml-auto flex flex-wrap items-center justify-end gap-2.5 self-end">
                  {isOperator ? (
                    <Link href="/incidents/new">
                      <Button
                        variant="primary"
                        className="rounded-full px-3.5 py-2 text-[0.82rem] font-semibold shadow-[0_10px_22px_rgba(58,255,143,0.12)]"
                      >
                        Nova ocorrência
                      </Button>
                    </Link>
                  ) : (
                    <Link
                      href="/incidents"
                      className="inline-flex items-center rounded-full border border-white/10 bg-white/4 px-3.5 py-2 text-[0.82rem] font-semibold text-white transition-all duration-200 hover:border-[#3AFF8F]/18 hover:bg-white/8"
                    >
                      Ver ocorrências
                    </Link>
                  )}
                </div>
              </div>

              <div className="mt-4 grid grid-cols-1 gap-2.5 md:grid-cols-2 xl:grid-cols-4">
                <InfoCard
                  title="Ocorrências não atendidas"
                  value={String(unattendedIncidents.length)}
                  icon={<Icon name="Bell1Solid" size={14} />}
                  variant="primary"
                  hasDropdown
                  dropdownType="menu"
                />

                <InfoCard
                  title="Ocorrências em andamento"
<<<<<<< HEAD
                  value={String(ongoingIncidents.length).padStart(2, "0")}
=======
                  value={String(dashboardStatistics?.occurrences.ongoing ?? 0).padStart(2, "0")}
>>>>>>> f3d803d (fix: rotas e integração com novo backend)
                  icon={<Icon name="User4Solid" size={14} />}
                  variant="default"
                  hasDropdown
                  dropdownType="menu"
                />

                <InfoCard
                  title="Recursos ativos"
                  value={String(dashboardStatistics?.resources.active ?? 0)}
                  percentage={String(dashboardStatistics?.resources.percentage ?? 0)}
                  icon={<Icon name="BoxArchive1Solid" size={14} />}
                  variant="default"
                  hasDropdown
                  dropdownType="chevron"
                />

                <InfoCard
                  title="Recursos disponíveis"
                  value={String((dashboardStatistics?.resources.total ?? 0) - (dashboardStatistics?.resources.active ?? 0))}
                  icon={<Icon name="BoxArchive1Solid" size={14} />}
                  variant="default"
                  hasDropdown
                  dropdownType="chevron"
                />
              </div>
            </section>

            {!isOperator && (
              <>
                <section className="grid grid-cols-1 gap-4 xl:grid-cols-2">
                  <ReportsOverview
                    data={[]}
                  />
                  <ResponseTimeChart
                    data={[]}
                  />
                </section>

                <section className="dashboard-panel animate-dashboard-in dashboard-delay-1 px-4 py-3.5 sm:px-5">
                  <div className="mb-3 flex flex-col gap-1.5">
                    <h2 className="dashboard-section-title">
                      Filtrar ocorrências
                    </h2>
                    <p className="dashboard-section-description">
                      Refine a leitura do painel por localidade, unidade ou data
                      para tomar decisões com mais contexto.
                    </p>
                  </div>

                  <Suspense
                    fallback={
                      <div className="h-10 w-full rounded-lg bg-[#1A2332] animate-pulse" />
                    }
                  >
                    <IncidentFilterBar />
                  </Suspense>
                </section>
              </>
            )}

            {isOperator && (
              <section className="animate-dashboard-in dashboard-delay-1">
                <div className="mb-3 flex flex-col gap-1">
                  <h2 className="dashboard-section-title">
                    Ocorrências não atendidas
                  </h2>
                  <p className="dashboard-section-description">
                    Priorize as ocorrências pendentes com base em severidade e
                    capacidade de alocação recomendada.
                  </p>
                </div>
                <Table
                  columns={unattendedColumns}
                  data={unattendedIncidents}
                  keyExtractor={(row) => row.id}
                />
              </section>
            )}

            <section className="animate-dashboard-in dashboard-delay-2">
              <div className="mb-3 flex flex-col gap-1">
                <h2 className="dashboard-section-title">
                  Ocorrências em andamento
                </h2>
                <p className="dashboard-section-description">
                  Visão contínua das operações ativas para acompanhar status,
                  recursos alocados e tempo de atividade.
                </p>
              </div>
              <Table
                columns={ongoingColumns}
                data={ongoingIncidents}
                keyExtractor={(row) => row.id}
              />
            </section>

            <section className="dashboard-panel animate-dashboard-in dashboard-delay-3 px-4 py-4 sm:px-5">
              <div className="flex flex-col gap-4 xl:flex-row xl:items-end xl:justify-between">
                <div className="max-w-2xl">
                  <h2 className="dashboard-section-title">Mapa operacional</h2>
                  <p className="dashboard-section-description mt-1.5">
                    Visualização geográfica das ocorrências e bases com filtro
                    rápido por região.
                  </p>
                </div>

                <div className="w-full xl:max-w-52">
                  <MapSearchFilters />
                </div>
              </div>

              <div className="mt-4 aspect-video overflow-hidden rounded-[1.2rem] border border-white/8 bg-[#16202C] shadow-[0_12px_28px_rgba(5,10,19,0.16)]">
                <MapComponent />
              </div>
            </section>

            <section className="dashboard-panel animate-dashboard-in dashboard-delay-4 px-4 py-4 sm:px-5">
              <div className="mb-4 max-w-2xl">
                <h2 className="dashboard-section-title">
                  Mapa de risco de incêndio
                </h2>
                <p className="dashboard-section-description mt-1.5">
                  Leitura visual das regiões mais sensíveis para antecipar
                  resposta e reforçar monitoramento onde o risco é maior.
                </p>
              </div>
              <RiskHeatmap />
            </section>
          </main>

          <Footer />

          {acceptedIncident && (
            <div className="animate-dashboard-in fixed bottom-8 right-8 z-50 rounded-2xl border border-emerald-500/30 bg-[#1a2332] p-4 shadow-2xl">
              <div className="flex items-start gap-3">
                <div className="shrink-0 rounded-full bg-emerald-500/20 p-2 text-emerald-500">
                  <CheckIcon />
                </div>
                <div className="flex flex-col">
                  <h4 className="mb-1 text-sm font-bold tracking-tight text-white">
                    Incidente aceito
                  </h4>
                  <p className="max-w-62.5 text-[0.72rem] font-medium leading-relaxed text-gray-400">
                    Você pode acompanhar a ocorrência{" "}
                    <span className="rounded bg-emerald-500/10 px-1.5 py-0.5 text-[0.68rem] font-bold text-emerald-400">
                      {acceptedIncident}
                    </span>{" "}
                    na página de ocorrências.
                  </p>
                </div>
                <button
                  type="button"
                  onClick={() => setAcceptedIncident(null)}
                  className="-mr-1 -mt-1 p-1 text-gray-500 transition-colors hover:text-white"
                  title="Fechar"
                >
                  <svg
                    width="16"
                    height="16"
                    viewBox="0 0 24 24"
                    fill="none"
                    stroke="currentColor"
                    strokeWidth="2"
                    strokeLinecap="round"
                    strokeLinejoin="round"
                  >
                    <line x1="18" y1="6" x2="6" y2="18"></line>
                    <line x1="6" y1="6" x2="18" y2="18"></line>
                  </svg>
                </button>
              </div>
            </div>
          )}
        </MapSearchProvider>
      </MapFiltersProvider>
    </GoogleMapsAPIProvider>
  );
}
