// apps/frontend/src/app/(private)/benchmark/benchmark-data.ts

export interface BenchmarkDataPoint {
  flow: number;
  ssp: number;
  networkSimplex: number;
  orTools: number;
}

export const benchmarkData: BenchmarkDataPoint[] = [
  { flow: 50, ssp: 1.65, networkSimplex: 10.69, orTools: 0.65 },
  { flow: 200, ssp: 6.58, networkSimplex: 14.07, orTools: 1.20 },
  { flow: 500, ssp: 12.93, networkSimplex: 14.58, orTools: 1.90 },
  { flow: 1000, ssp: 18.01, networkSimplex: 14.16, orTools: 2.46 },
];

export const algorithmInfo = {
  ssp: {
    name: "Successive Shortest Path (SSP)",
    color: "#3b82f6", // blue
    description: "Complexidade: O(U × (V+E) × log V). Melhor para fluxo baixo (< 500 unidades).",
  },
  networkSimplex: {
    name: "Network Simplex",
    color: "#22c55e", // green
    description: "Complexidade: Θ(V × E). Melhor para fluxo alto (> 500 unidades).",
  },
  orTools: {
    name: "OR-Tools (Referência)",
    color: "#6b7280", // gray
    description: "Google OR-Tools Cost Scaling. Usado como referência para validação.",
  },
};
