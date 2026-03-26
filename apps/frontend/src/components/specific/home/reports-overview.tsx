'use client';
import * as React from 'react';
import { PieChart, Pie, Cell, ResponsiveContainer } from 'recharts';
import { Calendar } from '@/components/ui/filterButton/filter-calendar';

interface ReportsOverviewProps {
  data: { name: string; value: number; color: string }[];
}

export function ReportsOverview({ data }: ReportsOverviewProps) {
  const totalReports = data.reduce((acc, curr) => acc + curr.value, 0);
  const [date, setDate] = React.useState('');

  return (
    <div className="dashboard-panel flex h-full w-full flex-col gap-5 p-5 sm:p-6">
      <div className="flex flex-col gap-4 lg:flex-row lg:items-start lg:justify-between">
        <div>
          <span className="dashboard-eyebrow">Visão executiva</span>
          <h2 className="dashboard-section-title mt-3 text-white">
            Panorama de reports
          </h2>
          <p className="dashboard-section-description mt-1.5 max-w-md">
            Distribuição consolidada dos acionamentos por categoria para apoiar
            priorização e leitura rápida do cenário.
          </p>
        </div>

        <div className="w-full max-w-52">
          <Calendar value={date} onChange={(e) => setDate(e.target.value)} />
        </div>
      </div>

      <div className="grid gap-5 lg:grid-cols-[minmax(0,1.2fr)_minmax(16rem,0.9fr)] lg:items-end">
        <div className="dashboard-panel-soft flex min-h-[288px] flex-col justify-between p-4 sm:p-5">
          <div className="flex items-start justify-between gap-4">
            <div>
              <span className="text-[0.66rem] font-semibold uppercase tracking-[0.14em] text-white/45">
                Total do período
              </span>
              <div className="mt-2.5 flex items-end gap-2">
                <span className="text-4xl font-bold tracking-[-0.05em] text-white">
                  {totalReports}
                </span>
                <span className="pb-1 text-xs font-medium text-white/56">
                  reports
                </span>
              </div>
            </div>

            <div className="rounded-full bg-white/6 px-3 py-1 text-[0.64rem] font-semibold uppercase tracking-[0.12em] text-white/55">
              Atualizado
            </div>
          </div>

          <div className="relative h-48 w-full">
            <ResponsiveContainer width="100%" height="100%">
              <PieChart>
                <Pie
                  data={data}
                  dataKey="value"
                  cx="50%"
                  cy="100%"
                  startAngle={180}
                  endAngle={0}
                  innerRadius={95}
                  outerRadius={115}
                  stroke="none"
                  cornerRadius={4}
                >
                  {data.map((entry, index) => (
                    <Cell key={`cell-${index}`} fill={entry.color} />
                  ))}
                </Pie>
              </PieChart>
            </ResponsiveContainer>

            <div className="absolute bottom-1 left-0 flex w-full flex-col items-center">
              <span className="text-[0.66rem] uppercase tracking-[0.18em] text-white/42">
                volume monitorado
              </span>
            </div>
          </div>
        </div>

        <div className="dashboard-panel-soft flex h-full flex-col justify-center gap-2.5 p-3.5 sm:p-4">
          {data.map((item) => (
            <div
              key={item.name}
              className="rounded-xl border border-white/6 bg-white/[0.03] px-3.5 py-3 transition-colors duration-200 hover:bg-white/[0.05]"
            >
              <div className="flex items-center justify-between gap-4">
                <div className="flex items-center gap-3">
                  <div
                    className="h-2 w-2 rounded-full"
                    style={{ backgroundColor: item.color }}
                  />
                  <div className="flex flex-col">
                    <span className="text-sm font-medium text-gray-100">
                      {item.name}
                    </span>
                    <span className="text-[0.66rem] uppercase tracking-[0.12em] text-white/38">
                      {totalReports > 0
                        ? `${Math.round((item.value / totalReports) * 100)}% do total`
                        : '0% do total'}
                    </span>
                  </div>
                </div>

                <span className="text-base font-semibold text-white">
                  {item.value}
                </span>
              </div>
            </div>
          ))}
        </div>
      </div>
    </div>
  );
}
