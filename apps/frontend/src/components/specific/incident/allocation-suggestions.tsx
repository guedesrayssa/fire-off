'use client';

import { useState, useEffect } from 'react';
import { toast } from 'sonner';
import {
  IncidentResponseDTO,
  AllocationSuggestionDTO,
  AllocateManuallyRequestDTO,
  IncidentStatus,
} from '@/types';
import { allocationService } from '@/services/allocation.service';
import { getToken, checkUnauthorized, getMe } from '@/services/auth';

const API_URL = process.env.NEXT_PUBLIC_API_URL;

interface DemandResponse {
  resourceType: string;
  quantity: number;
}

interface AllocationSuggestionsProps {
  incident: IncidentResponseDTO;
  onAllocated: () => void;
}

export function AllocationSuggestions({ incident, onAllocated }: AllocationSuggestionsProps) {
  const [suggestions, setSuggestions] = useState<AllocationSuggestionDTO[]>([]);
  const [demands, setDemands] = useState<DemandResponse[]>([]);
  const [loading, setLoading] = useState(true);
  const [isManual, setIsManual] = useState(false);
  const [processing, setProcessing] = useState(false);
  
  // Manual allocation state
  const [manualAllocations, setManualAllocations] = useState<{ [key: string]: number }>({});
  
  useEffect(() => {
    async function fetchData() {
      try {
        setLoading(true);
        let suggestionsData = await allocationService.getSuggestions(incident.id);

        // If no suggestions yet, trigger generation and refetch
        if (suggestionsData.length === 0) {
          const genRes = await fetch(`${API_URL}/incidents/${incident.id}/suggestions/generate`, {
            method: 'POST',
            headers: { Authorization: `Bearer ${getToken()}` },
            cache: 'no-store',
          });
          if (genRes.ok) {
            suggestionsData = await genRes.json();
          }
        }

        const demandsRes = await fetch(`${API_URL}/config/demand?level=${incident.level}`, {
          headers: { Authorization: `Bearer ${getToken()}` },
        });

        setSuggestions(suggestionsData);

        if (demandsRes.ok) {
          const demandsData: DemandResponse[] = await demandsRes.json();
          setDemands(demandsData);

          const initManual: { [key: string]: number } = {};
          demandsData.forEach((d) => {
            initManual[d.resourceType] = d.quantity;
          });
          setManualAllocations(initManual);
        }
      } catch (err) {
        console.error('Error fetching allocation data', err);
      } finally {
        setLoading(false);
      }
    }
    
    // Only fetch if it's open/pending (WAITING_OPERATOR, etc.)
    if (incident.status === IncidentStatus.OPEN || incident.status === "WAITING_OPERATOR") {
       fetchData();
    } else {
       setLoading(false);
    }
  }, [incident.id, incident.level, incident.status]);

  if (incident.status === IncidentStatus.SOLVED || incident.status === IncidentStatus.IN_PROGRESS) {
    return null; // Don't show if already in progress or solved
  }

  if (loading) {
    return <div className="text-gray-400 italic text-sm py-4 border-t border-gray-700/50">Carregando sugestões de alocação...</div>;
  }

  if (suggestions.length === 0) {
    return (
      <div className="py-4 border-t border-gray-700/50">
        <h3 className="text-gray-200 font-semibold mb-2 text-sm uppercase tracking-wider">Alocação de Recursos</h3>
        <p className="text-gray-500 text-sm">Nenhuma sugestão encontrada para este incidente.</p>
      </div>
    );
  }

  // Check which resource types have insufficient supply
  const deficits = demands
    .map((demand) => {
      const suggestedTotal = suggestions
        .filter((s) => s.resourceType === demand.resourceType)
        .reduce((sum, s) => sum + s.suggestedQuantity, 0);
      const deficit = demand.quantity - suggestedTotal;
      return { resourceType: demand.resourceType, demanded: demand.quantity, suggested: suggestedTotal, deficit };
    })
    .filter((d) => d.deficit > 0);

  const underAllocated = deficits.length > 0;

  const handleAccept = async () => {
    try {
      setProcessing(true);
      const user = await getMe().catch(() => null);
      if (!user) {
        toast.error("Erro: Não foi possível obter sua identificação. Faça login novamente.");
        return;
      }

      const validSuggestions = suggestions.filter(s => s.id && s.id.length > 0);
      if (validSuggestions.length === 0) {
        toast.warning("Nenhuma sugestão válida encontrada. Tente clicar em 'Recalcular Risco' na ocorrência primeiro.");
        return;
      }

      for (const suggestion of validSuggestions) {
         await allocationService.acceptSuggestion(incident.id, { suggestionId: suggestion.id }, user.id);
      }

      onAllocated();
    } catch (err) {
      console.error(err);
      toast.error('Falha ao aceitar sugestão do evento.');
    } finally {
      setProcessing(false);
    }
  };

  const handleManual = async () => {
    try {
      setProcessing(true);
      const user = await getMe().catch(() => null);
      if (!user) {
        toast.error("Erro: Não foi possível obter sua identificação. Faça login novamente.");
        return;
      }

      const payload: AllocateManuallyRequestDTO = {
        resources: Object.entries(manualAllocations)
          .filter(([_, qty]) => qty > 0)
          .map(([type, qty]) => ({ resourceType: type as any, quantity: qty }))
      };

      await allocationService.allocateManually(incident.id, payload, user.id);
      onAllocated();
    } catch (err) {
      console.error(err);
      toast.error('Falha ao alocar manualmente.');
    } finally {
      setProcessing(false);
    }
  };

  return (
    <div className="pt-6 border-t border-gray-700/50 mt-2">
      <h3 className="text-gray-200 font-semibold mb-4 text-sm uppercase tracking-wider">
        Sugestões de Alocação
      </h3>

      {underAllocated && (
        <div className="mb-4 bg-yellow-500/10 border border-yellow-500/30 text-yellow-500 rounded-lg p-3 text-sm flex gap-3 items-start">
          <span className="text-lg">⚠️</span>
          <div>
            <p className="font-bold">Atenção: Oferta Insuficiente</p>
            <p className="text-yellow-500/80 mt-1">
              A demanda por recursos não foi completamente atendida. Recursos foram priorizados por nível de risco entre todas as ocorrências ativas.
            </p>
            <ul className="mt-2 space-y-1">
              {deficits.map((d) => (
                <li key={d.resourceType} className="text-yellow-400/90">
                  <span className="font-semibold">{d.resourceType}</span>: faltam{' '}
                  <span className="font-bold">{d.deficit}</span> (sugerido {d.suggested} de {d.demanded} necessários)
                </li>
              ))}
            </ul>
            <p className="text-yellow-500/60 mt-2 text-xs">
              Você pode aceitar a sugestão parcial ou ajustar manualmente a alocação.
            </p>
          </div>
        </div>
      )}

      {isManual ? (
        <div className="bg-[#202c3f] rounded-lg p-5 border border-gray-700/50">
          <h4 className="text-gray-300 font-semibold mb-3">Definir Quantidades Manualmente</h4>
          
          <div className="grid grid-cols-2 gap-4 mb-5">
            {demands.length > 0 ? (
              demands.map(d => (
                <div key={d.resourceType} className="flex flex-col gap-1.5">
                  <label className="text-gray-400 text-xs tracking-wider">{d.resourceType}</label>
                  <input
                    type="number"
                    min="0"
                    value={manualAllocations[d.resourceType] || 0}
                    onChange={(e) => setManualAllocations(prev => ({...prev, [d.resourceType]: parseInt(e.target.value) || 0}))}
                    className="bg-[#1a2332] border border-gray-600 rounded-md px-3 py-2 text-gray-100 text-sm focus:outline-none focus:border-emerald-500 transition-colors w-full"
                  />
                </div>
              ))
            ) : (
              <p className="text-gray-500 text-sm col-span-2">Nenhuma configuração de demanda encontrada para este nível.</p>
            )}
          </div>

          <div className="flex gap-3">
            <button
              onClick={() => setIsManual(false)}
              disabled={processing}
              className="px-4 py-2 rounded-lg text-sm text-gray-400 hover:text-gray-200 border border-gray-600 transition-colors disabled:opacity-50"
            >
              Voltar
            </button>
            <button
              onClick={handleManual}
              disabled={processing}
              className="px-4 py-2 rounded-lg text-sm font-semibold bg-emerald-500 hover:bg-emerald-600 text-black transition-colors disabled:opacity-50"
            >
              {processing ? 'Salvando...' : 'Confirmar Alocação Manual'}
            </button>
          </div>
        </div>
      ) : (
        <div className="flex flex-col gap-4">
          <div className="bg-[#202c3f] border border-gray-700/50 rounded-lg overflow-hidden">
            <table className="w-full text-sm text-left">
              <thead className="text-xs text-gray-400 uppercase bg-[#283548]">
                <tr>
                  <th className="px-4 py-3 font-medium">Recurso</th>
                  <th className="px-4 py-3 font-medium">Quantidade</th>
                  <th className="px-4 py-3 font-medium">Algoritmo</th>
                </tr>
              </thead>
              <tbody className="divide-y divide-gray-700/50 text-gray-200">
                {suggestions.map((s) => (
                  <tr key={s.id} className="hover:bg-[#283548] transition-colors">
                    <td className="px-4 py-3 font-medium">{s.resourceTypeDisplayName || s.resourceType}</td>
                    <td className="px-4 py-3">
                      <span className="bg-blue-500/20 text-blue-400 px-2 py-1 rounded font-bold">
                        {s.suggestedQuantity}
                      </span>
                    </td>
                    <td className="px-4 py-3 text-gray-400 text-xs font-mono">{s.algorithmDisplayName || s.algorithm}</td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>

          <div className="flex gap-3 mt-2">
            <button
              onClick={handleAccept}
              disabled={processing}
              className="flex-1 px-4 py-2.5 rounded-lg text-sm font-bold bg-emerald-500 hover:bg-emerald-600 text-black transition-colors disabled:opacity-50 shadow-lg shadow-emerald-500/20"
            >
              {processing ? 'Processando...' : 'Aceitar Sugestão'}
            </button>
            <button
              onClick={() => setIsManual(true)}
              disabled={processing}
              className="px-4 py-2.5 rounded-lg text-sm font-semibold text-gray-300 bg-[#283548] hover:bg-[#32445E] transition-colors disabled:opacity-50"
            >
              Alocar Manualmente...
            </button>
          </div>
        </div>
      )}
    </div>
  );
}
