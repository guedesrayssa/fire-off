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
import { useEffect, useState, Suspense } from 'react';
import { fetchStatistics, type StatisticsResponse } from '@/services/mock-api';
import { incidentService } from '@/services/incident.service';
import { IncidentResponseDTO } from '@/types/incident';
import Link from 'next/link';
import { RiskHeatmap } from '@/components/specific/home/risk-heatmap';

const getSeverityColor = (level: number) => {
  if (level >= 5)
    return 'text-[#ef4444] border-[#ef4444] shadow-[inset_0_0_4px_rgba(239,68,68,0.2),0_0_8px_rgba(239,68,68,0.2)]';
  if (level >= 4)
    return 'text-[#f97316] border-[#f97316] shadow-[inset_0_0_4px_rgba(249,115,22,0.2),0_0_8px_rgba(249,115,22,0.2)]';
  if (level >= 3)
    return 'text-[#eab308] border-[#eab308] shadow-[inset_0_0_4px_rgba(234,179,8,0.2),0_0_8px_rgba(234,179,8,0.2)]';
  return 'text-[#10b981] border-[#10b981] shadow-[inset_0_0_4px_rgba(16,185,129,0.2),0_0_8px_rgba(16,185,129,0.2)]';
};

const SeverityCircle = ({ level }: { level?: number }) => {
  if (level === undefined) return <span>-</span>;
  return (
    <div
      className={`w-8 h-8 m-auto rounded-full border-[1.5px] flex items-center justify-center text-sm font-semibold bg-transparent ${getSeverityColor(level)}`}
    >
      {level}
    </div>
  );
};

const CapacityIndicator = ({ capacity = 1 }: { capacity?: number }) => {
  const percentage = Math.max(0, Math.min(1, capacity));
  const deg = percentage * 360;

  let color = '#ef4444';
  if (percentage >= 1) color = '#10b981';
  else if (percentage >= 0.5) color = '#f97316';
  else if (percentage > 0) color = '#eab308';

  return (
    <div
      className="w-5 h-5 rounded-full inline-block ml-3 align-middle border border-[#32445E]"
      style={{
        background: `conic-gradient(${color} ${deg}deg, #32445E ${deg}deg)`,
      }}
    />
  );
};

const CheckIcon = () => (
  <svg
    width="20"
    height="20"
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
  { key: 'id', header: 'ID', width: '12%', render: (row) => row.id.substring(0, 8) },
  { key: 'statusDisplayName', header: 'Estado', width: '12%', align: 'center' },
  {
    key: 'level',
    header: 'Nível',
    width: '20%',
    align: 'center',
    render: (row) => <SeverityCircle level={row.level} />,
  },
];

const ongoingColumns: TableColumn<IncidentResponseDTO>[] = [
  ...baseColumns,
  {
    key: 'productiveUnit',
    header: 'Unidade Produtiva',
    width: '35%',
    align: 'center',
    render: (row) => row.productiveUnit?.name || 'Não informada',
  },
  {
    key: 'createdAt',
    header: 'Registro',
    width: '21%',
    align: 'right',
    render: (row) => new Date(row.createdAt).toLocaleDateString('pt-BR'),
  },
];

export default function Home() {
  const [role, setRole] = useState<'operador' | 'executivo'>('operador');
  const [statistics, setStatistics] = useState<StatisticsResponse | null>(null);
  const [incidents, setincidents] = useState<IncidentResponseDTO[]>([]);

  useEffect(() => {
    async function loadHomeData() {
      try {
        const [statisticsResponse, incidentsResponse] = await Promise.all([
          fetchStatistics(),
          incidentService.findAllActive(),
        ]);

        setStatistics(statisticsResponse);
        setincidents(incidentsResponse);
      } catch {
        setStatistics(null);
        setincidents([]);
      }
    }

    const storedRole = localStorage.getItem('user_role') as
      | 'operador'
      | 'executivo';
    if (storedRole) setRole(storedRole);

    loadHomeData();
  }, []);

  const [acceptedincident, setAcceptedincident] = useState<string | null>(null);

  const unattendedColumns: TableColumn<IncidentResponseDTO>[] = [
    ...baseColumns,
    {
      key: 'productiveUnit',
      header: 'Unidade / Capacidade',
      width: '30%',
      align: 'center',
      render: (row) => (
        <div className="flex items-center justify-center">
          <span>{row.productiveUnit?.name || 'S/N'}</span>
          <CapacityIndicator capacity={0.5} />
        </div>
      ),
    },
    {
      key: 'createdAt',
      header: 'Registro',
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
        <div className="flex items-center justify-end gap-2 pr-4">
          <button
            onClick={async (e) => {
              e.stopPropagation();
              await incidentService.confirm(row.id, '123e4567-e89b-12d3-a456-426614174000');
              const incidentsResponse = await incidentService.findAllActive();
              setincidents(incidentsResponse);
              setAcceptedincident(row.id.substring(0, 8));
              setTimeout(() => setAcceptedincident(null), 5000);
            }}
            className="bg-emerald-500 text-white p-1.5 rounded hover:bg-emerald-600 transition-colors cursor-pointer"
            title="Aceitar"
          >
            <CheckIcon />
          </button>
          <Link
            href={`/incident/${row.id}/edit`}
            onClick={(e) => e.stopPropagation()}
          >
            <button
              className="bg-emerald-500 text-white p-1.5 rounded hover:bg-emerald-600 transition-colors cursor-pointer"
              title="Editar"
            >
              <Icon name="PenToSquareSolid" size={20} />
            </button>
          </Link>
        </div>
      ),
    },
  ];

  const userName = statistics?.userName ?? 'Usuario';
  const dashboardStatistics = statistics?.statistics;
  const unattendedincidents = incidents.filter(i => i.status === 'OPEN' || i.status === 'WAITING_OPERATOR');
  const ongoingincidents = incidents.filter(i => i.status === 'IN_PROGRESS');

  return (
    <GoogleMapsAPIProvider>
      <MapFiltersProvider>
        <MapSearchProvider>
          <main className="w-4/5 min-w-2xl m-auto flex flex-col gap-12 px-8 py-12">
            <section className="flex flex-col">
              <h1 className="text-4xl font-semibold">
                Bem vindo(a),{' '}
                <span className="text-green-accent">{userName}!</span>
              </h1>

              <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4 mt-8">
                <InfoCard
                  title="Ocorrências não atendidas"
                  value={String(
                    dashboardStatistics?.unattendedincidents.count ?? 0,
                  )}
                  icon={<Icon name="Bell1Solid" size={18} />}
                  trend={dashboardStatistics?.unattendedincidents.trend}
                  variant="primary"
                  hasDropdown
                  dropdownType="menu"
                />

                <InfoCard
                  title="Ocorrências em andamento"
                  value={String(
                    dashboardStatistics?.ongoingincidents.count ?? 0,
                  ).padStart(2, '0')}
                  icon={<Icon name="User4Solid" size={18} />}
                  variant="default"
                  hasDropdown
                  dropdownType="menu"
                />

                <InfoCard
                  title="Recursos em uso"
                  value={String(dashboardStatistics?.resourcesInUse.count ?? 0)}
                  percentage={dashboardStatistics?.resourcesInUse.percentage}
                  icon={<Icon name="BoxArchive1Solid" size={18} />}
                  variant="default"
                  hasDropdown
                  dropdownType="chevron"
                />

                <InfoCard
                  title="Recursos disponíveis"
                  value={String(
                    dashboardStatistics?.availableResources.count ?? 0,
                  )}
                  icon={<Icon name="BoxArchive1Solid" size={18} />}
                  variant="default"
                  hasDropdown
                  dropdownType="chevron"
                />
              </div>

              {role === 'operador' && (
                <div className="m-auto pt-14">
                  <Link href="/incident/new">
                    <Button variant="primary">Nova ocorrência</Button>
                  </Link>
                </div>
              )}
            </section>

            {role === 'executivo' && (
              <>
                <section className="grid grid-cols-1 md:grid-cols-2 gap-8 w-full mt-8">
                  <ReportsOverview
                    data={dashboardStatistics?.reportsOverview || []}
                  />
                  <ResponseTimeChart
                    data={dashboardStatistics?.responseTime || []}
                  />
                </section>
                <div className="w-full">
                  <Suspense
                    fallback={
                      <div className="h-10 w-full bg-[#1A2332] rounded-lg animate-pulse" />
                    }
                  >
                    <IncidentFilterBar />
                  </Suspense>
                </div>
              </>
            )}

            {role === 'operador' && (
              <section>
                <h2 className="text-white text-lg font-semibold mb-4">
                  Ocorrências não atendidas
                </h2>
                <Table
                  columns={unattendedColumns}
                  data={unattendedincidents}
                  keyExtractor={(row) => row.id}
                />
              </section>
            )}

            <section>
              <h2 className="text-white text-lg font-semibold mb-4">
                Ocorrências em andamento
              </h2>
              <Table
                columns={ongoingColumns}
                data={ongoingincidents}
                keyExtractor={(row) => row.id}
              />
            </section>

            <section className="w-full m-auto">
              <div className="flex justify-between gap-8 pb-8">
                <div className="bg-[#004D4D] px-6 pt-3 pb-10 rounded-t-2xl">
                  <h2 className="text-white text-lg font-semibold">
                    Visualização
                  </h2>
                </div>

                <div className="flex-1">
                  <MapSearchFilters />
                </div>
              </div>

              <div className="rounded-t-4xl rounded-b-2xl overflow-hidden w-full aspect-video -mt-15">
                <MapComponent />
              </div>
            </section>

            <section className="w-full m-auto">
              <div className="bg-[#004D4D] px-6 pt-3 pb-10 rounded-t-2xl inline-block mb-[-2rem]">
                <h2 className="text-white text-lg font-semibold">
                  Mapa de Risco de Incêndio
                </h2>
              </div>
              <RiskHeatmap />
            </section>
          </main>

          <Footer />

          {acceptedincident && (
            <div className="fixed bottom-8 right-8 bg-[#1a2332] border border-emerald-500/30 shadow-2xl rounded-xl p-5 z-50 animate-in slide-in-from-bottom-5 fade-in duration-300">
              <div className="flex items-start gap-4">
                <div className="bg-emerald-500/20 text-emerald-500 p-2.5 rounded-full shrink-0">
                  <CheckIcon />
                </div>
                <div className="flex flex-col">
                  <h4 className="text-white font-bold text-lg mb-1 tracking-tight">
                    Sugestão de alocação aceita ✅
                  </h4>
                  <p className="text-sm text-gray-400 font-medium max-w-[280px] leading-relaxed">
                    Você pode acompanhar a ocorrência{' '}
                    <span className="text-emerald-400 font-bold bg-emerald-500/10 px-1.5 py-0.5 rounded text-xs">
                      {acceptedincident}
                    </span>{' '}
                    na página de ocorrências.
                  </p>
                </div>
                <button
                  onClick={() => setAcceptedincident(null)}
                  className="text-gray-500 hover:text-white transition-colors cursor-pointer p-1 -mr-2 -mt-2"
                  title="Fechar"
                >
                  <svg
                    width="20"
                    height="20"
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
