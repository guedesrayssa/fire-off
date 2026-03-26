'use client';
import { LineChart, Line, XAxis, YAxis, CartesianGrid, ResponsiveContainer } from 'recharts';

interface ResponseTimeChartProps {
  data: { time: string; value: number }[];
}

export function ResponseTimeChart({ data }: ResponseTimeChartProps) {
  const average =
    data.length > 0
      ? `${Math.round(
          data.reduce((acc, item) => acc + item.value, 0) / data.length,
        )} min`
      : '0 min';
  const peak =
    data.length > 0 ? `${Math.max(...data.map((item) => item.value))} min` : '0 min';

  return (
    <div className="dashboard-panel flex h-full w-full flex-col gap-5 p-5 sm:p-6">
      <div>
        <span className="dashboard-eyebrow">Desempenho</span>
        <h2 className="dashboard-section-title mt-3 text-white">
          Tempo médio de resposta
        </h2>
        <p className="dashboard-section-description mt-1.5 max-w-md">
          Evolução do tempo operacional ao longo do período, com foco em
          estabilidade e leitura comparativa.
        </p>
      </div>

      <div className="grid gap-3 sm:grid-cols-2">
        <div className="dashboard-panel-soft p-3.5">
          <span className="text-[0.66rem] font-semibold uppercase tracking-[0.14em] text-white/45">
            Média atual
          </span>
          <div className="mt-2.5 flex items-center gap-2">
            <div className="h-2.5 w-2.5 rounded-full bg-[#00D194] opacity-90" />
            <span className="text-xl font-bold text-white">{average}</span>
          </div>
        </div>

        <div className="dashboard-panel-soft p-3.5">
          <span className="text-[0.66rem] font-semibold uppercase tracking-[0.14em] text-white/45">
            Pico registrado
          </span>
          <div className="mt-2.5 text-xl font-bold text-white">{peak}</div>
        </div>
      </div>

      <div className="dashboard-panel-soft relative min-h-[288px] flex-1 p-4 sm:p-5">
        <div className="h-full w-full">
          <ResponsiveContainer width="100%" height="100%">
            <LineChart
              data={data}
              margin={{ top: 10, right: 10, left: -20, bottom: 0 }}
            >
              <CartesianGrid strokeDasharray="3 3" vertical={false} stroke="#32445E" />
              <XAxis
                dataKey="time"
                axisLine={false}
                tickLine={false}
                tick={{ fill: '#9ca3af', fontSize: 11 }}
                dy={10}
              />
              <YAxis
                axisLine={false}
                tickLine={false}
                tick={{ fill: '#9ca3af', fontSize: 11 }}
                dx={-10}
              />
              <Line
                type="monotone"
                dataKey="value"
                stroke="#00D194"
                strokeWidth={2.5}
                dot={false}
                activeDot={{ r: 5, fill: '#00D194', stroke: '#fff', strokeWidth: 2 }}
              />
            </LineChart>
          </ResponsiveContainer>
        </div>

        <div className="absolute bottom-4 right-4 rounded-full border border-[#00D194]/25 bg-[#00D194]/10 px-3 py-1 text-[0.64rem] font-semibold uppercase tracking-[0.14em] text-[#6ef0c0]">
          Monitoramento contínuo
        </div>
      </div>
    </div>
  );
}
