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
import { useEffect, useState } from 'react';
import {
  fetchOccurrences,
  fetchStatistics,
  type OccurrencesResponse,
  type StatisticsResponse,
} from '@/services/mock-api';
import type { OccurrenceTableRow } from '@/data';
import Link from 'next/link';

const occurrenceColumns: TableColumn<OccurrenceTableRow>[] = [
  {
    key: 'id',
    header: 'ID',
    width: '12%',
  },
  {
    key: 'estado',
    header: 'Estado',
    width: '12%',
    align: 'center',
  },
  {
    key: 'grauSeveridade',
    header: 'Grau de severidade',
    width: '25%',
    align: 'center',
  },
  {
    key: 'recursosAlocados',
    header: 'Recursos alocados',
    width: '30%',
    align: 'center',
  },
  {
    key: 'tempoAtividade',
    header: 'Tempo de atividade',
    width: '21%',
    align: 'right',
  },
];

export default function Home() {
  const [statistics, setStatistics] = useState<StatisticsResponse | null>(null);
  const [occurrences, setOccurrences] = useState<OccurrencesResponse | null>(
    null,
  );

  useEffect(() => {
    async function loadHomeData() {
      try {
        const [statisticsResponse, occurrencesResponse] = await Promise.all([
          fetchStatistics(),
          fetchOccurrences(),
        ]);

        setStatistics(statisticsResponse);
        setOccurrences(occurrencesResponse);
      } catch {
        setStatistics(null);
        setOccurrences(null);
      }
    }

    loadHomeData();
  }, []);

  const userName = statistics?.userName ?? 'Usuario';
  const dashboardStatistics = statistics?.statistics;
  const unattendedOccurrences = occurrences?.unattended ?? [];
  const ongoingOccurrences = occurrences?.ongoing ?? [];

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
                    dashboardStatistics?.unattendedOccurrences.count ?? 0,
                  )}
                  icon={<Icon name="Bell1Solid" size={18} />}
                  trend={dashboardStatistics?.unattendedOccurrences.trend}
                  variant="primary"
                  hasDropdown
                  dropdownType="menu"
                />

                <InfoCard
                  title="Ocorrências em andamento"
                  value={String(
                    dashboardStatistics?.ongoingOccurrences.count ?? 0,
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

              <div className="m-auto pt-14">
                <Link href="/occurrences/new">
                  <Button variant="primary">Nova ocorrência</Button>
                </Link>
              </div>
            </section>

            <section>
              <h2 className="text-white text-lg font-semibold mb-4">
                Ocorrências não atendidas
              </h2>
              <Table
                columns={occurrenceColumns}
                data={unattendedOccurrences}
                keyExtractor={(row) => row.id}
              />
            </section>

            <section>
              <h2 className="text-white text-lg font-semibold mb-4">
                Ocorrências em andamento
              </h2>
              <Table
                columns={occurrenceColumns}
                data={ongoingOccurrences}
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
          </main>

          <Footer />
        </MapSearchProvider>
      </MapFiltersProvider>
    </GoogleMapsAPIProvider>
  );
}
