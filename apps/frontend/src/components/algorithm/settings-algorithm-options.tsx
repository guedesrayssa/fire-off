"use client";

import { useState, useEffect } from "react";
import { getToken, checkUnauthorized } from "@/services/auth";

type AlgorithmOption = "ssp" | "simplex" | "ortools";

const API_URL = process.env.NEXT_PUBLIC_API_URL;

const ALGORITHM_MAP: Record<AlgorithmOption, string> = {
  ssp: "SUCCESSIVE_SHORTEST_PATH",
  simplex: "NETWORK_SIMPLEX",
  ortools: "OR_TOOLS",
};

const REVERSE_ALGORITHM_MAP: Record<string, AlgorithmOption> = {
  SUCCESSIVE_SHORTEST_PATH: "ssp",
  NETWORK_SIMPLEX: "simplex",
  OR_TOOLS: "ortools",
};

function getHeaders(): Record<string, string> {
  const headers: Record<string, string> = {
    "Content-Type": "application/json",
  };

  if (typeof window !== "undefined") {
    const token = getToken();
    if (token) {
      headers["Authorization"] = `Bearer ${token}`;
    }
  }
  return headers;
}

export function SettingsAlgorithmOptions() {
  const [algoritmoSelecionado, setAlgoritmoSelecionado] = useState<AlgorithmOption>("ssp");
  const [clusterSize, setClusterSize] = useState<number>(5);
  const [isLoading, setIsLoading] = useState(false);

  useEffect(() => {
    async function carregarConfiguracao() {
      try {
        const response = await fetch(`${API_URL}/config/algorithm`, {
          headers: getHeaders(),
        });
        if (checkUnauthorized(response)) return;
        if (response.ok) {
          const data = await response.json();
          if (data.algorithmType && REVERSE_ALGORITHM_MAP[data.algorithmType]) {
            setAlgoritmoSelecionado(REVERSE_ALGORITHM_MAP[data.algorithmType]);
          }
          if (data.clusterSize) {
            setClusterSize(data.clusterSize);
          }
        }
      } catch (error) {
        console.error("Erro ao carregar o algoritmo atual:", error);
      }
    }
    carregarConfiguracao();
  }, []);

  const handleSalvar = async () => {
    setIsLoading(true);

    try {
      const response = await fetch(`${API_URL}/config/algorithm`, {
        method: "PUT",
        headers: getHeaders(),
        body: JSON.stringify({
          algorithmType: ALGORITHM_MAP[algoritmoSelecionado],
          clusterSize: clusterSize,
        }),
      });

      if (checkUnauthorized(response)) return;

      if (!response.ok) {
        throw new Error("Falha ao salvar a configuração");
      }

      alert("Configurações salvas com sucesso!");

    } catch (error) {
      console.error("Erro ao salvar:", error);
      alert("Ops! Ocorreu um erro ao tentar salvar as configurações.");
    } finally {
      setIsLoading(false);
    }
  };

  return (
    <div className="bg-[#1e293b] rounded-xl border border-slate-700 p-6 w-full">
      <h3 className="text-lg font-semibold text-white mb-2">Opções de algoritmo</h3>
      <p className="text-slate-400 text-sm mb-6">
        Selecione qual motor de cálculo o sistema deve utilizar para despachar as viaturas.
      </p>

      <div className="grid grid-cols-1 md:grid-cols-3 gap-4">
        <div
          onClick={() => setAlgoritmoSelecionado("ssp")}
          className={`p-4 rounded-lg cursor-pointer transition-all ${
            algoritmoSelecionado === "ssp"
              ? "border-2 border-emerald-500 bg-emerald-500/10"
              : "border border-slate-700 hover:border-slate-500"
          }`}
        >
          <div className="flex items-center gap-2 mb-1">
            <div className={`w-4 h-4 rounded-full border-2 flex items-center justify-center ${algoritmoSelecionado === "ssp" ? "border-emerald-500" : "border-slate-500"}`}>
              {algoritmoSelecionado === "ssp" && <div className="w-2 h-2 rounded-full bg-emerald-500" />}
            </div>
            <h4 className="font-bold text-white">SSP (Successive Shortest Path)</h4>
          </div>
          <p className="text-xs text-slate-400 ml-6">
            Calcula as rotas passo a passo, encontrando progressivamente os caminhos de menor custo para cada despacho.
          </p>
        </div>

        <div
          onClick={() => setAlgoritmoSelecionado("simplex")}
          className={`p-4 rounded-lg cursor-pointer transition-all ${
            algoritmoSelecionado === "simplex"
              ? "border-2 border-emerald-500 bg-emerald-500/10"
              : "border border-slate-700 hover:border-slate-500"
          }`}
        >
          <div className="flex items-center gap-2 mb-1">
            <div className={`w-4 h-4 rounded-full border-2 flex items-center justify-center ${algoritmoSelecionado === "simplex" ? "border-emerald-500" : "border-slate-500"}`}>
              {algoritmoSelecionado === "simplex" && <div className="w-2 h-2 rounded-full bg-emerald-500" />}
            </div>
            <h4 className="font-bold text-white">Network Simplex</h4>
          </div>
          <p className="text-xs text-slate-400 ml-6">
            Otimiza a rede inteira de uma só vez, garantindo a distribuição de recursos mais eficiente e de menor custo global.
          </p>
        </div>

        <div
          onClick={() => setAlgoritmoSelecionado("ortools")}
          className={`p-4 rounded-lg cursor-pointer transition-all ${
            algoritmoSelecionado === "ortools"
              ? "border-2 border-emerald-500 bg-emerald-500/10"
              : "border border-slate-700 hover:border-slate-500"
          }`}
        >
          <div className="flex items-center gap-2 mb-1">
            <div className={`w-4 h-4 rounded-full border-2 flex items-center justify-center ${algoritmoSelecionado === "ortools" ? "border-emerald-500" : "border-slate-500"}`}>
              {algoritmoSelecionado === "ortools" && <div className="w-2 h-2 rounded-full bg-emerald-500" />}
            </div>
            <h4 className="font-bold text-white">OR-Tools (Google)</h4>
          </div>
          <p className="text-xs text-slate-400 ml-6">
            Biblioteca oficial da Google para otimização combinatória, usada em produção em projetos de larga escala como logística e roteamento.
          </p>
        </div>
      </div>

      {/* Configuração do tamanho do cluster */}
      <div className="mt-8 pt-6 border-t border-slate-700">
        <h3 className="text-lg font-semibold text-white mb-2">Tamanho do cluster</h3>
        <p className="text-slate-400 text-sm mb-4">
          Define o raio máximo (em km) para agrupar bases de recursos próximas em um cluster durante a otimização.
        </p>

        <div className="flex items-center gap-4">
          <input
            type="range"
            min="1"
            max="10"
            step="1"
            value={clusterSize}
            onChange={(e) => setClusterSize(Number(e.target.value))}
            className="flex-1 h-2 bg-slate-700 rounded-lg appearance-none cursor-pointer accent-emerald-500"
          />
          <div className="flex items-center gap-2 min-w-[100px]">
            <input
              type="number"
              min="1"
              max="10"
              value={clusterSize}
              onChange={(e) => setClusterSize(Math.max(1, Math.min(10, Number(e.target.value))))}
              className="w-16 px-2 py-1 bg-slate-800 border border-slate-600 rounded text-white text-center text-sm"
            />
            <span className="text-slate-400 text-sm">km</span>
          </div>
        </div>
      </div>

      <footer className="mt-8 flex justify-end">
        <button
          type="button"
          onClick={handleSalvar}
          disabled={isLoading}
          className={`px-5 py-2.5 rounded-lg text-sm font-medium text-white transition-colors duration-200 
            ${isLoading ? 'bg-teal/50 cursor-not-allowed' : 'bg-teal hover:bg-teal/90'}`}
        >
          {isLoading ? "Salvando..." : "Salvar configurações"}
        </button>
      </footer>
    </div>
  );
}