"use client";

import {
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  ResponsiveContainer,
} from "recharts";
import { benchmarkData, algorithmInfo } from "./benchmark-data";

export default function BenchmarkPage() {
  return (
    <main className="flex flex-col gap-8 p-6">
      {/* Header */}
      <section className="dashboard-panel px-5 py-5">
        <h1 className="text-[1.55rem] font-semibold tracking-[-0.07em] text-white sm:text-[1.82rem]">
          Comparacao de Algoritmos
        </h1>
        <p className="mt-2 max-w-3xl text-[0.74rem] leading-5 text-white/62">
          Comparacao de tempo de execucao entre os algoritmos de fluxo de custo
          minimo implementados. Todos os algoritmos retornam a solucao otima
          (mesmo custo), diferindo apenas no tempo de execucao.
        </p>
      </section>

      {/* Chart */}
      <section className="dashboard-panel px-5 py-5">
        <h2 className="mb-4 text-lg font-semibold text-white">
          Tempo de Execucao vs Fluxo Total
        </h2>
        <div className="h-[400px] w-full">
          <ResponsiveContainer width="100%" height="100%">
            <LineChart
              data={benchmarkData}
              margin={{ top: 20, right: 30, left: 20, bottom: 20 }}
            >
              <CartesianGrid strokeDasharray="3 3" stroke="#334155" />
              <XAxis
                dataKey="flow"
                stroke="#94a3b8"
                label={{
                  value: "Fluxo (unidades)",
                  position: "insideBottom",
                  offset: -10,
                  fill: "#94a3b8",
                }}
              />
              <YAxis
                stroke="#94a3b8"
                label={{
                  value: "Tempo (ms)",
                  angle: -90,
                  position: "insideLeft",
                  fill: "#94a3b8",
                }}
              />
              <Tooltip
                contentStyle={{
                  backgroundColor: "#1e293b",
                  border: "1px solid #334155",
                  borderRadius: "8px",
                }}
                labelStyle={{ color: "#f8fafc" }}
              />
              <Legend />
              <Line
                type="monotone"
                dataKey="ssp"
                name={algorithmInfo.ssp.name}
                stroke={algorithmInfo.ssp.color}
                strokeWidth={2}
                dot={{ fill: algorithmInfo.ssp.color }}
              />
              <Line
                type="monotone"
                dataKey="networkSimplex"
                name={algorithmInfo.networkSimplex.name}
                stroke={algorithmInfo.networkSimplex.color}
                strokeWidth={2}
                dot={{ fill: algorithmInfo.networkSimplex.color }}
              />
              <Line
                type="monotone"
                dataKey="orTools"
                name={algorithmInfo.orTools.name}
                stroke={algorithmInfo.orTools.color}
                strokeWidth={2}
                dot={{ fill: algorithmInfo.orTools.color }}
              />
            </LineChart>
          </ResponsiveContainer>
        </div>
      </section>

      {/* Explanation */}
      <section className="dashboard-panel px-5 py-5">
        <h2 className="mb-4 text-lg font-semibold text-white">
          Analise dos Resultados
        </h2>
        <div className="space-y-3 text-[0.82rem] leading-6 text-white/80">
          <p>
            <strong className="text-[#3b82f6]">SSP</strong> e mais rapido para
            fluxo baixo (&lt; 500 unidades) devido a sua complexidade linear em
            U.
          </p>
          <p>
            <strong className="text-[#22c55e]">Network Simplex</strong> mantem
            tempo aproximadamente constante independente do fluxo, sendo mais
            estavel para fluxo alto (&gt; 500 unidades).
          </p>
          <p>
            O <strong>ponto de cruzamento</strong> ocorre em aproximadamente
            400-500 unidades de fluxo.
          </p>
          <p className="text-white/60">
            Configuracao do benchmark: 50 clusters, 100 incidentes. Dados de{" "}
            <code className="rounded bg-white/10 px-1.5 py-0.5">
              artefatos/alg_complexidade.md
            </code>
          </p>
        </div>
      </section>

      {/* Table */}
      <section className="dashboard-panel px-5 py-5">
        <h2 className="mb-4 text-lg font-semibold text-white">
          Dados do Benchmark
        </h2>
        <div className="overflow-x-auto">
          <table className="w-full text-left text-[0.82rem]">
            <thead>
              <tr className="border-b border-white/10">
                <th className="px-4 py-3 font-semibold text-white/80">
                  Fluxo (U)
                </th>
                <th className="px-4 py-3 font-semibold text-[#3b82f6]">
                  SSP (ms)
                </th>
                <th className="px-4 py-3 font-semibold text-[#22c55e]">
                  Network Simplex (ms)
                </th>
                <th className="px-4 py-3 font-semibold text-[#6b7280]">
                  OR-Tools (ms)
                </th>
              </tr>
            </thead>
            <tbody>
              {benchmarkData.map((row) => (
                <tr
                  key={row.flow}
                  className="border-b border-white/5 text-white/70"
                >
                  <td className="px-4 py-3">{row.flow}</td>
                  <td className="px-4 py-3">{row.ssp.toFixed(2)}</td>
                  <td className="px-4 py-3">{row.networkSimplex.toFixed(2)}</td>
                  <td className="px-4 py-3">{row.orTools.toFixed(2)}</td>
                </tr>
              ))}
            </tbody>
          </table>
        </div>
      </section>

      {/* Algorithm Cards */}
      <section className="grid gap-4 md:grid-cols-3">
        {Object.entries(algorithmInfo).map(([key, info]) => (
          <div
            key={key}
            className="dashboard-panel px-5 py-5"
            style={{ borderLeft: `3px solid ${info.color}` }}
          >
            <h3 className="mb-2 font-semibold text-white">{info.name}</h3>
            <p className="text-[0.78rem] leading-5 text-white/60">
              {info.description}
            </p>
          </div>
        ))}
      </section>
    </main>
  );
}
