"use client";

import { useState, useEffect } from "react";

export function SettingsAlgorithmOptions() {
  const [algoritmoSelecionado, setAlgoritmoSelecionado] = useState<"ssp" | "simplex" | "ortools">("ssp");
  const [isLoading, setIsLoading] = useState(false);

  // 1. Busca a configuração atual assim que a tela carrega
  useEffect(() => {
    async function carregarConfiguracao() {
      try {
        // ATENÇÃO: Troque "/api/algoritmo" pela rota real da sua API
        const response = await fetch("/api/algoritmo");
        if (response.ok) {
          const data = await response.json();
          // Supondo que a API retorne algo como { algoritmo: "simplex" }
          if (data.algoritmo) {
            setAlgoritmoSelecionado(data.algoritmo);
          }
        }
      } catch (error) {
        console.error("Erro ao carregar o algoritmo atual:", error);
      }
    }
    carregarConfiguracao();
  }, []);

  // 2. Salva a nova configuração no banco de dados
  const handleSalvar = async () => {
    setIsLoading(true);
    
    try {
      // ATENÇÃO: Troque "/api/algoritmo" pela rota real da sua API
      const response = await fetch("/api/algoritmo", {
        method: "PUT", 
        headers: {
          "Content-Type": "application/json",
        },
        body: JSON.stringify({ algoritmo: algoritmoSelecionado }),
      });

      if (!response.ok) {
        throw new Error("Falha ao salvar a configuração");
      }


      alert(`Sucesso! O algoritmo definido foi: ${algoritmoSelecionado.toUpperCase()}`);
      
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