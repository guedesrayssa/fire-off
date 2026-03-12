'use client';

import { MapComponent, MapSearchFilters, MapFiltersProvider } from '@/components/ui/map';
import { GoogleMapsAPIProvider } from '@/contexts/map-context';
import { MapSearchProvider } from '@/contexts/map-search-context';
import { Table, TableColumn } from '@/components/ui/table';
import { InfoCard } from '@/components/specific/home/info-card';
import { Icon } from '@/components/ui/icon';
import { Button } from '@/components/ui/button';

interface Occurrence {
  id: string;
  estado: string;
  grauSeveridade: string;
  recursosAlocados: string;
  tempoAtividade: string;
}

const occurrenceColumns: TableColumn<Occurrence>[] = [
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
    align: 'center'
  },
  {
    key: 'recursosAlocados',
    header: 'Recursos alocados',
    width: '30%',
    align: 'center'
  },
  {
    key: 'tempoAtividade',
    header: 'Tempo de atividade',
    width: '21%',
    align: 'right',
  },
];

const unattendedOccurrences: Occurrence[] = [
  { id: '#1238291', estado: 'SP', grauSeveridade: '5 AV, 2 TE', recursosAlocados: '5 AV, 2 TE', tempoAtividade: '15 min' },
  { id: '#627482', estado: 'MS', grauSeveridade: '3 HE, 3 TE', recursosAlocados: '3 HE, 3 TE', tempoAtividade: '25 min' },
  { id: '#732839', estado: 'SP', grauSeveridade: '3 HE, 3 TE', recursosAlocados: '3 HE, 3 TE', tempoAtividade: '09 min' },
  { id: '#920183', estado: 'MS', grauSeveridade: '3 HE, 3 TE', recursosAlocados: '3 HE, 3 TE', tempoAtividade: '11 min' },
  { id: '#937288', estado: 'SP', grauSeveridade: '3 HE, 3 TE', recursosAlocados: '3 HE, 3 TE', tempoAtividade: '22 min' },
  { id: '#1382134', estado: 'SP', grauSeveridade: '3 HE, 3 TE', recursosAlocados: '3 HE, 3 TE', tempoAtividade: '04 min' },
  { id: '#845672', estado: 'RJ', grauSeveridade: '4 AV, 1 TE', recursosAlocados: '4 AV, 1 TE', tempoAtividade: '18 min' },
  { id: '#293847', estado: 'MG', grauSeveridade: '2 HE, 2 TE', recursosAlocados: '2 HE, 2 TE', tempoAtividade: '06 min' },
  { id: '#567234', estado: 'SP', grauSeveridade: '6 AV, 3 TE', recursosAlocados: '6 AV, 3 TE', tempoAtividade: '31 min' },
  { id: '#129384', estado: 'BA', grauSeveridade: '3 HE, 2 TE', recursosAlocados: '3 HE, 2 TE', tempoAtividade: '12 min' },
];

const ongoingOccurrences: Occurrence[] = [
  { id: '#2847562', estado: 'PR', grauSeveridade: '4 AV, 2 TE', recursosAlocados: '4 AV, 2 TE', tempoAtividade: '42 min' },
  { id: '#1567234', estado: 'SP', grauSeveridade: '5 HE, 4 TE', recursosAlocados: '5 HE, 4 TE', tempoAtividade: '1h 05 min' },
  { id: '#9823451', estado: 'RS', grauSeveridade: '2 AV, 1 TE', recursosAlocados: '2 AV, 1 TE', tempoAtividade: '28 min' },
  { id: '#4728193', estado: 'MG', grauSeveridade: '3 HE, 3 TE', recursosAlocados: '3 HE, 3 TE', tempoAtividade: '37 min' },
  { id: '#3829471', estado: 'SC', grauSeveridade: '4 AV, 2 TE', recursosAlocados: '4 AV, 2 TE', tempoAtividade: '52 min' },
  { id: '#7192834', estado: 'RJ', grauSeveridade: '6 HE, 5 TE', recursosAlocados: '6 HE, 5 TE', tempoAtividade: '1h 23 min' },
  { id: '#5628374', estado: 'SP', grauSeveridade: '3 AV, 2 TE', recursosAlocados: '3 AV, 2 TE', tempoAtividade: '45 min' },
  { id: '#9283746', estado: 'GO', grauSeveridade: '2 HE, 2 TE', recursosAlocados: '2 HE, 2 TE', tempoAtividade: '33 min' },
];

export default function Home() {
  return (
    <GoogleMapsAPIProvider>
      <MapFiltersProvider>
        <MapSearchProvider>
          <main className='w-4/5 min-w-2xl m-auto flex flex-col gap-12 px-8 py-12'>
            <section className='flex flex-col'>
              <h1 className='text-4xl font-semibold'>
                Bem vindo(a), <span className='text-green-accent'>{'Usuário'}!</span>
              </h1>

              <div className='grid grid-cols-1 md:grid-cols-2 lg:grid-cols-4 gap-4 mt-8'>
                <InfoCard
                  title="Ocorrências não atendidas"
                  value="13"
                  icon={<Icon name="Bell1Solid" size={18} />}
                  trend={{ value: "10.1%", isPositive: true }}
                  variant="primary"
                  hasDropdown
                  dropdownType="menu"
                />
                
                <InfoCard
                  title="Ocorrências em andamento"
                  value="09"
                  icon={<Icon name="User4Solid" size={18} />}
                  variant="default"
                  hasDropdown
                  dropdownType="menu"
                />
                
                <InfoCard
                  title="Recursos em uso"
                  value="22"
                  percentage="40%"
                  icon={<Icon name="BoxArchive1Solid" size={18} />}
                  variant="default"
                  hasDropdown
                  dropdownType="chevron"
                />
                
                <InfoCard
                  title="Recursos disponíveis"
                  value="64"
                  icon={<Icon name="BoxArchive1Solid" size={18} />}
                  variant="default"
                  hasDropdown
                  dropdownType="chevron"
                />
              </div>

              <div className='m-auto pt-14'>
                <Button variant='primary'>Nova ocorrência</Button>
              </div>
            </section>

            <section>
              <h2 className='text-white text-lg font-semibold mb-4'>
                Ocorrências não atendidas
              </h2>
              <Table
                columns={occurrenceColumns}
                data={unattendedOccurrences}
                keyExtractor={(row) => row.id}
              />
            </section>

            <section>
              <h2 className='text-white text-lg font-semibold mb-4'>
                Ocorrências em andamento
              </h2>
              <Table
                columns={occurrenceColumns}
                data={ongoingOccurrences}
                keyExtractor={(row) => row.id}
              />
            </section>

            <section className='w-full m-auto'>
              <div className='flex justify-between gap-8 pb-8'>
                <div className="bg-[#004D4D] px-6 pt-3 pb-10 rounded-t-2xl">
                  <h2 className='text-white text-lg font-semibold'>
                    Visualização
                  </h2>
                </div>

                <div className='flex-1'>
                  <MapSearchFilters />
                </div>
              </div>

              <div className='rounded-t-4xl rounded-b-2xl overflow-hidden w-full aspect-video -mt-15'>
                <MapComponent />
              </div>
            </section>
          </main>
        </MapSearchProvider>
      </MapFiltersProvider>
    </GoogleMapsAPIProvider>
  )
}