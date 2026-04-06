'use client';

import {
  MapComponent,
  MapSearchFilters,
  MapFiltersProvider,
} from '@/components/ui/map';
import { GoogleMapsAPIProvider } from '@/contexts/map-context';
import { MapSearchProvider } from '@/contexts/map-search-context';
import { Table, TableColumn } from '@/components/ui/table';
import { InfoCard } from '@/components/specific/home/info-card';
import { Icon } from '@/components/ui/icon';
import { Button } from '@/components/ui/button';
import { Footer } from '@/components/ui/footer';
import { ReportsOverview } from '@/components/specific/home/reports-overview';
import { ResponseTimeChart } from '@/components/specific/home/response-time-chart';
import { IncidentFilterBar } from '@/components/specific/incident/incidentfilterbar';
import { useEffect, useState, Suspense, useRef, useCallback } from 'react';
import { statisticsService } from '@/services/statistics.service';
import { incidentService } from '@/services/incident.service';
import { getMe } from '@/services/auth';
import {
  IncidentResponseDTO,
  IncidentStatus,
  DashboardStatisticsDTO,
  UserResponseDTO,
} from '@/types';
import Link from 'next/link';
import { useRouter } from 'next/navigation';
import { RiskHeatmap } from '@/components/specific/home/risk-heatmap';

const PAGE_SIZE = 10;

const getSeverityStyles = (level: number) => {
  if (level >= 5)
    return 'border-[#ff4d5e]/60 bg-[#ff4d5e]/10 text-[#ff6978] shadow-[inset_0_1px_0_rgba(255,255,255,0.04)]';
  if (level >= 4)
    return 'border-[#ff922b]/60 bg-[#ff922b]/10 text-[#ffad5a] shadow-[inset_0_1px_0_rgba(255,255,255,0.04)]';
  if (level >= 3)
    return 'border-[#ffd43b]/55 bg-[#ffd43b]/10 text-[#ffe066] shadow-[inset_0_1px_0_rgba(255,255,255,0.04)]';
  return 'border-[#20c997]/55 bg-[#20c997]/10 text-[#44e0b1] shadow-[inset_0_1px_0_rgba(255,255,255,0.04)]';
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
    <polyline points="20 6 9 17 4 12" />
  </svg>
);

const CloseIcon = () => (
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
    <line x1="18" y1="6" x2="6" y2="18" />
    <line x1="6" y1="6" x2="18" y2="18" />
  </svg>
);

const ChevronLeft = () => (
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
    <polyline points="15 18 9 12 15 6" />
  </svg>
);

const ChevronRight = () => (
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
    <polyline points="9 18 15 12 9 6" />
  </svg>
);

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

function Pagination({
  total,
  page,
  pageSize,
  onPrev,
  onNext,
}: {
  total: number;
  page: number;
  pageSize: number;
  onPrev: () => void;
  onNext: () => void;
}) {
  const totalPages = Math.ceil(total / pageSize);
  if (totalPages <= 1) return null;

  const from = page * pageSize + 1;
  const to = Math.min((page + 1) * pageSize, total);

  return (
    <div className="flex items-center justify-between px-1 pt-3">
      <span className="text-[0.72rem] text-white/40">
        {from}–{to} de {total}
      </span>
      <div className="flex items-center gap-1">
        <button
          type="button"
          disabled={page === 0}
          onClick={onPrev}
          className="flex h-7 w-7 cursor-pointer items-center justify-center rounded-lg border border-white/10 bg-white/4 text-white/60 transition-all hover:border-white/20 hover:bg-white/8 hover:text-white disabled:cursor-not-allowed disabled:opacity-30"
          aria-label="Página anterior"
        >
          <ChevronLeft />
        </button>
        <span className="px-2 text-[0.72rem] text-white/40">
          {page + 1} / {totalPages}
        </span>
        <button
          type="button"
          disabled={page >= totalPages - 1}
          onClick={onNext}
          className="flex h-7 w-7 cursor-pointer items-center justify-center rounded-lg border border-white/10 bg-white/4 text-white/60 transition-all hover:border-white/20 hover:bg-white/8 hover:text-white disabled:cursor-not-allowed disabled:opacity-30"
          aria-label="Próxima página"
        >
          <ChevronRight />
        </button>
      </div>
    </div>
  );
}

function IncidentActionButtons({
  row,
  onConfirm,
}: {
  row: IncidentResponseDTO;
  onConfirm: (id: string) => Promise<void>;
}) {
  const [loading, setLoading] = useState(false);
  const [errorMsg, setErrorMsg] = useState<string | null>(null);

  async function handleClick(e: React.MouseEvent) {
    e.stopPropagation();
    if (loading) return;
    setLoading(true);
    setErrorMsg(null);
    try {
      await onConfirm(row.id);
    } catch (err: unknown) {
      const msg = err instanceof Error ? err.message : 'Erro ao confirmar';
      setErrorMsg(msg);
      setTimeout(() => setErrorMsg(null), 4000);
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="flex flex-col items-end gap-1">
      <div className="flex items-center justify-end gap-1.5 pr-1.5">
        <button
          type="button"
          disabled={loading}
          onClick={handleClick}
          className="group flex h-7.5 w-7.5 cursor-pointer items-center justify-center rounded-lg bg-[#18c58f] text-white transition-all duration-200 hover:scale-110 hover:bg-[#12d99b] active:scale-95 disabled:cursor-not-allowed disabled:opacity-50"
          title="Aceitar alocação recomendada"
        >
          {loading ? (
            <div className="h-4 w-4 animate-spin rounded-full border-2 border-white/30 border-t-white" />
          ) : (
            <CheckIcon />
          )}
        </button>
        <Link
          href={`/incidents/${row.id}`}
          onClick={(e) => e.stopPropagation()}
          className="flex h-7.5 w-7.5 cursor-pointer items-center justify-center rounded-lg border border-[#53b7ff]/18 bg-[#243247] text-[#7fd1ff] transition-all duration-200 hover:scale-110 hover:border-[#53b7ff]/30 hover:bg-[#2b3a52] hover:text-[#a2e0ff] active:scale-95"
          title="Editar alocação"
        >
          <Icon name="PenToSquareSolid" size={15} />
        </Link>
      </div>
      {errorMsg && (
        <span className="pr-1.5 text-[0.6rem] text-red-400">{errorMsg}</span>
      )}
    </div>
  );
}

const baseColumns: TableColumn<IncidentResponseDTO>[] = [
  {
    key: 'id',
    header: 'ID',
    width: '12%',
    render: (row) => row.id.substring(0, 8),
  },
  {
    key: 'statusDisplayName',
    header: 'Estado',
    width: '12%',
    align: 'center',
    render: (row) => row.statusDisplayName,
  },
  {
    key: 'level',
    header: 'Grau de severidade',
    width: '20%',
    align: 'center',
    render: (row) => <SeverityCircle level={row.level} />,
  },
];

const ongoingColumns: TableColumn<IncidentResponseDTO>[] = [
  {
    key: 'statusDisplayName',
    header: 'Estado',
    width: '14%',
    align: 'center',
    render: (row) => row.statusDisplayName,
  },
  {
    key: 'level',
    header: 'Grau de severidade',
    width: '20%',
    align: 'center',
    render: (row) => <SeverityCircle level={row.level} />,
  },
  {
    key: 'productiveUnit',
    header: 'Unidade Produtiva',
    width: '30%',
    align: 'center',
    render: (row) => row.productiveUnit?.name || 'N/A',
  },
  {
    key: 'allocatedResourcesCount',
    header: 'Recursos alocados',
    width: '18%',
    align: 'center',
    render: (row) => (
      <span className="inline-flex h-7 min-w-7 items-center justify-center rounded-full border border-[#53b7ff]/40 bg-[#53b7ff]/10 px-2 text-[0.72rem] font-bold text-[#7fd1ff]">
        {row.allocatedResourcesCount ?? 0}
      </span>
    ),
  },
  {
    key: 'createdAt',
    header: 'Data de criação',
    width: '18%',
    align: 'right',
    render: (row) => new Date(row.createdAt).toLocaleDateString('pt-BR'),
  },
];

export default function Home() {
  const router = useRouter();
  const [role, setRole] = useState<'operador' | 'executivo'>('operador');
  const [statistics, setStatistics] = useState<DashboardStatisticsDTO | null>(
    null,
  );
  const [user, setUser] = useState<UserResponseDTO | null>(null);
  const userRef = useRef<UserResponseDTO | null>(null);
  const [incidents, setIncidents] = useState<IncidentResponseDTO[]>([]);
  const [acceptedIncident, setAcceptedIncident] = useState<string | null>(null);
  const [dashboardDate, setDashboardDate] = useState('');

  const [unattendedPage, setUnattendedPage] = useState(0);
  const [ongoingPage, setOngoingPage] = useState(0);
  const handleConfirm = useCallback(async (id: string) => {
    try {
      const userId = userRef.current?.id;
      if (!userId) throw new Error('Usuário não autenticado');

      const suggestions = await incidentService.getSuggestions(id);
      
      if (!suggestions || suggestions.length === 0) {
        await incidentService.confirm(id, userId);
      } else {
        const mainSuggestionId = suggestions[0].id;
        await incidentService.acceptSuggestion(id, mainSuggestionId, userId);
      }

      const [stats, updatedIncidents] = await Promise.all([
        statisticsService.getDashboardStatistics(),
        incidentService.findAllActive(),
      ]);

      setStatistics(stats);
      setIncidents(updatedIncidents);
      setAcceptedIncident(id.substring(0, 8));
      setTimeout(() => setAcceptedIncident(null), 5000);
      setUnattendedPage(0);
    } catch (err) {
      console.error('Erro ao aceitar alocação:', err);
      throw err;
    }
  }, []);

  useEffect(() => {
    async function loadHomeData() {
      try {
        const [statisticsResponse, incidentsResponse, userData] =
          await Promise.all([
            statisticsService.getDashboardStatistics(dashboardDate),
            incidentService.findAllActive(),
            getMe().catch(() => null),
          ]);

        setStatistics(statisticsResponse);
        setIncidents(incidentsResponse);
        const u = userData as UserResponseDTO | null;
        setUser(u);
        userRef.current = u;
        if (u?.role) {
          setRole(u.role.toLowerCase() as 'operador' | 'executivo');
        }
      } catch (err) {
        console.error('Erro ao carregar dados do dashboard:', err);
        setStatistics(null);
        setIncidents([]);
      }
    }

    const storedRole = localStorage.getItem('user_role') as
      | 'operador'
      | 'executivo';
    if (storedRole) setRole(storedRole);

    loadHomeData();
  }, [dashboardDate]);

  const unattendedIncidents = incidents.filter(
    (i) =>
      i.status === IncidentStatus.OPEN ||
      i.status === IncidentStatus.WAITING_OPERATOR,
  );
  const ongoingIncidents = incidents.filter(
    (i) => i.status === IncidentStatus.IN_PROGRESS,
  );

  const unattendedPage_clamped = Math.min(
    unattendedPage,
    Math.max(0, Math.ceil(unattendedIncidents.length / PAGE_SIZE) - 1),
  );
  const ongoingPage_clamped = Math.min(
    ongoingPage,
    Math.max(0, Math.ceil(ongoingIncidents.length / PAGE_SIZE) - 1),
  );

  const unattendedPageData = unattendedIncidents.slice(
    unattendedPage_clamped * PAGE_SIZE,
    (unattendedPage_clamped + 1) * PAGE_SIZE,
  );
  const ongoingPageData = ongoingIncidents.slice(
    ongoingPage_clamped * PAGE_SIZE,
    (ongoingPage_clamped + 1) * PAGE_SIZE,
  );

  const unattendedColumns: TableColumn<IncidentResponseDTO>[] = [
    ...baseColumns,
    {
      key: 'productiveUnit',
      header: 'Unidade Produtiva',
      width: '30%',
      align: 'center',
      render: (row) => row.productiveUnit?.name || 'S/N',
    },
    {
      key: 'createdAt',
      header: 'Data de criação',
      width: '15%',
      align: 'center',
      render: (row) => new Date(row.createdAt).toLocaleDateString('pt-BR'),
    },
    {
      key: 'actions',
      header: '',
      width: '11%',
      align: 'right',
      render: (row) => (
        <IncidentActionButtons row={row} onConfirm={handleConfirm} />
      ),
    },
  ];

  const userName = user?.name ?? 'Usuário';
  const dashboardStatistics = statistics;
  const isOperator = role === 'operador';

  return (
    <GoogleMapsAPIProvider>
      <MapFiltersProvider>
        <MapSearchProvider>
          <main className="dashboard-shell flex flex-col gap-10 lg:gap-12">
            {/* ── Boas-vindas + cards ──────────────────────────────────── */}
            <section className="dashboard-panel animate-dashboard-in overflow-hidden px-4 py-4 sm:px-5 sm:py-5">
              <div className="flex flex-col gap-5 xl:flex-row xl:items-end xl:justify-between">
                <div className="max-w-3xl">
                  <h1 className="text-[1.55rem] font-semibold tracking-[-0.07em] text-white sm:text-[1.82rem] lg:text-[1.98rem]">
                    Bem-vindo(a),{' '}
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
                  value={String(ongoingIncidents.length).padStart(2, '0')}
                  icon={<Icon name="User4Solid" size={14} />}
                  variant="default"
                  hasDropdown
                  dropdownType="menu"
                />
                <InfoCard
                  title="Recursos ativos"
                  value={String(dashboardStatistics?.resources.active ?? 0)}
                  percentage={String(
                    dashboardStatistics?.resources.percentage ?? 0,
                  )}
                  icon={<Icon name="BoxArchive1Solid" size={14} />}
                  variant="default"
                  hasDropdown
                  dropdownType="chevron"
                />
                <InfoCard
                  title="Recursos disponíveis"
                  value={String(
                    (dashboardStatistics?.resources.total ?? 0) -
                      (dashboardStatistics?.resources.active ?? 0),
                  )}
                  icon={<Icon name="BoxArchive1Solid" size={14} />}
                  variant="default"
                  hasDropdown
                  dropdownType="chevron"
                />
              </div>
            </section>

            {!isOperator && (
              <>
                <section className="flex flex-col gap-6 w-full">
                  <ReportsOverview 
                    data={dashboardStatistics?.reportSources || []}
                    date={dashboardDate}
                    onDateChange={setDashboardDate} 
                  />
                  <ResponseTimeChart 
                    data={dashboardStatistics?.responseTimes || []} 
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
                <div className="mb-3 flex items-end justify-between">
                  <div className="flex flex-col gap-1">
                    <h2 className="dashboard-section-title">
                      Ocorrências não atendidas
                    </h2>
                    <p className="dashboard-section-description">
                      Priorize as ocorrências pendentes com base em severidade e
                      capacidade de alocação recomendada.
                    </p>
                  </div>
                  {unattendedIncidents.length > 0 && (
                    <span className="shrink-0 rounded-full bg-[#3aff8f]/10 px-2.5 py-0.5 text-[0.7rem] font-semibold text-green-accent">
                      {unattendedIncidents.length} pendente
                      {unattendedIncidents.length !== 1 ? 's' : ''}
                    </span>
                  )}
                </div>
                <Table
                  columns={unattendedColumns}
                  data={unattendedPageData}
                  keyExtractor={(row) => row.id}
                  emptyMessage="Nenhuma ocorrência pendente no momento."
                />
                <Pagination
                  total={unattendedIncidents.length}
                  page={unattendedPage_clamped}
                  pageSize={PAGE_SIZE}
                  onPrev={() => setUnattendedPage((p) => Math.max(0, p - 1))}
                  onNext={() => setUnattendedPage((p) => p + 1)}
                />
              </section>
            )}

            <section className="animate-dashboard-in dashboard-delay-2">
              <div className="mb-3 flex items-end justify-between">
                <div className="flex flex-col gap-1">
                  <h2 className="dashboard-section-title">
                    Ocorrências em andamento
                  </h2>
                  <p className="dashboard-section-description">
                    Visão contínua das operações ativas para acompanhar status,
                    recursos alocados e tempo de atividade.
                  </p>
                </div>
                {ongoingIncidents.length > 0 && (
                  <span className="shrink-0 rounded-full bg-[#53b7ff]/10 px-2.5 py-0.5 text-[0.7rem] font-semibold text-[#7fd1ff]">
                    {ongoingIncidents.length} em andamento
                  </span>
                )}
              </div>
              <Table
                columns={ongoingColumns}
                data={ongoingPageData}
                keyExtractor={(row) => row.id}
                emptyMessage="Nenhuma ocorrência em andamento."
              />
              <Pagination
                total={ongoingIncidents.length}
                page={ongoingPage_clamped}
                pageSize={PAGE_SIZE}
                onPrev={() => setOngoingPage((p) => Math.max(0, p - 1))}
                onNext={() => setOngoingPage((p) => p + 1)}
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
                    Você pode acompanhar a ocorrência{' '}
                    <span className="rounded bg-emerald-500/10 px-1.5 py-0.5 text-[0.68rem] font-bold text-emerald-400">
                      {acceptedIncident}
                    </span>{' '}
                    na página de ocorrências.
                  </p>
                </div>
                <button
                  type="button"
                  onClick={() => setAcceptedIncident(null)}
                  className="-mr-1 -mt-1 p-1 text-gray-500 transition-colors hover:text-white"
                  title="Fechar"
                >
                  <CloseIcon />
                </button>
              </div>
            </div>
          )}
        </MapSearchProvider>
      </MapFiltersProvider>
    </GoogleMapsAPIProvider>
  );
}
