'use client';

import { useState } from 'react';
import { toast } from 'sonner';
import { IncidentStatus } from '@/types';
import { IncidentResponseDTO, UpdateIncidentRequestDTO } from '@/types';
import { incidentService } from '@/services/incident.service';
import { AllocationSuggestions } from './allocation-suggestions';

interface IncidentDetailsModalProps {
  item: IncidentResponseDTO;
  onClose: () => void;
  onUpdate: (updated: IncidentResponseDTO) => void;
}

export function incidentDetailsModal({
  item,
  onClose,
  onUpdate,
}: IncidentDetailsModalProps) {
  const [isEditing, setIsEditing] = useState(false);
  const [isLoading, setIsLoading] = useState(false);
  const [editData, setEditData] = useState<UpdateIncidentRequestDTO>({
    latitude: item.latitude,
    longitude: item.longitude,
    level: item.level,
    confirmed: item.confirmed,
    estimatedAreaHectares: item.estimatedAreaHectares,
    productiveUnitId: item.productiveUnit?.id,
  });

  async function withLoading(fn: () => Promise<IncidentResponseDTO>) {
    setIsLoading(true);
    try {
      const updated = await fn();
      onUpdate(updated);
    } catch (err) {
      console.error(err);
    } finally {
      setIsLoading(false);
    }
  }

  const handleStatusChange = (newStatus: IncidentStatus) =>
    withLoading(() => incidentService.updateStatus(item.id, newStatus));

  const handleConfirm = () =>
    withLoading(() => incidentService.confirm(item.id));

  const handleSolve = () => withLoading(() => incidentService.solve(item.id));

  const handleRecalculate = () =>
    withLoading(() => incidentService.recalculateRisk(item.id));

  const handleSaveEdit = () =>
    withLoading(async () => {
      const updated = await incidentService.update(item.id, editData);
      setIsEditing(false);
      return updated;
    });

  const statusOptions = [
    { value: IncidentStatus.OPEN, label: 'Pendente' },
    { value: IncidentStatus.WAITING_OPERATOR, label: 'Aguardando Operador' },
    { value: IncidentStatus.IN_PROGRESS, label: 'Em Andamento' },
    { value: IncidentStatus.SOLVED, label: 'Finalizada' },
  ];

  const formatDate = (dateStr?: string | null) => {
    if (!dateStr) return '—';
    return new Date(dateStr).toLocaleString('pt-BR', {
      day: '2-digit',
      month: '2-digit',
      year: 'numeric',
      hour: '2-digit',
      minute: '2-digit',
    });
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-sm p-5">
      <div className="bg-[#1a2332] border border-gray-700/50 w-full max-w-2xl rounded-xl shadow-2xl relative flex flex-col max-h-[90vh]">
        {/* Header */}
        <div className="flex justify-between items-center p-8 pb-6 border-b border-gray-700/50 shrink-0">
          <div>
            <h2 className="text-xl font-bold text-white tracking-tight">
              Detalhes da Ocorrência
            </h2>
            <p className="text-gray-500 text-xs font-mono mt-0.5 select-all">
              {item.id}
            </p>
          </div>
          <button
            onClick={onClose}
            className="text-gray-400 hover:text-white transition-colors cursor-pointer"
          >
            <svg
              width="24"
              height="24"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              strokeWidth="2"
            >
              <line x1="18" y1="6" x2="6" y2="18"></line>
              <line x1="6" y1="6" x2="18" y2="18"></line>
            </svg>
          </button>
        </div>

        {/* Scrollable body */}
        <div className="overflow-y-auto flex-1 p-8 flex flex-col gap-6 text-sm">
          {/* Status */}
          <div className="flex flex-col gap-2">
            <span className="text-gray-500 text-xs font-medium uppercase tracking-wider">
              Status
            </span>
            <select
              value={item.status}
              onChange={(e) =>
                handleStatusChange(e.target.value as IncidentStatus)
              }
              disabled={isLoading}
              className="bg-[#2A3850] text-[#f7f7f7] font-semibold border border-gray-600 rounded-md px-3 py-2 focus:outline-none focus:border-emerald-500 transition-colors cursor-pointer w-fit disabled:opacity-50"
            >
              {statusOptions.map((opt) => (
                <option key={opt.value} value={opt.value}>
                  {opt.label}
                </option>
              ))}
            </select>
          </div>

          {/* View mode */}
          {!isEditing && (
            <div className="grid grid-cols-2 gap-5 text-gray-300">
              <div className="flex flex-col gap-1">
                <span className="text-gray-500">Localização Central</span>
                <span className="font-semibold text-gray-100">
                  {item.latitude?.toFixed(4) ?? 0},{' '}
                  {item.longitude?.toFixed(4) ?? 0}
                </span>
              </div>

              <div className="flex flex-col gap-1">
                <span className="text-gray-500">Fazenda</span>
                <span className="font-semibold text-gray-100">
                  {item.productiveUnit?.name || 'Sem Unidade'}
                </span>
              </div>

              <div className="flex flex-col gap-1">
                <span className="text-gray-500">Fator de Risco Base</span>
                <span className="font-semibold text-gray-100">
                  {item.riskFactor ?? 'N/A'}
                </span>
              </div>

              <div className="flex flex-col gap-1">
                <span className="text-gray-500">Nível de Severidade</span>
                <span
                  className={`font-bold inline-flex w-fit px-2.5 py-1 rounded-md ${
                    item.level >= 5
                      ? 'bg-red-500/20 text-red-400'
                      : item.level >= 3
                        ? 'bg-yellow-500/20 text-yellow-400'
                        : 'bg-emerald-500/20 text-emerald-400'
                  }`}
                >
                  Nível {item.level}
                </span>
              </div>

              <div className="flex flex-col gap-1">
                <span className="text-gray-500">Área Estimada</span>
                <span className="font-semibold text-gray-100">
                  {item.estimatedAreaHectares != null
                    ? `${item.estimatedAreaHectares} ha`
                    : '—'}
                </span>
              </div>

              <div className="flex flex-col gap-1">
                <span className="text-gray-500">Confirmado em Campo</span>
                <span
                  className={`font-semibold ${
                    item.confirmed ? 'text-emerald-400' : 'text-yellow-400'
                  }`}
                >
                  {item.confirmed ? 'Sim' : 'Não'}
                </span>
              </div>

              <div className="flex flex-col gap-1">
                <span className="text-gray-500">Criado em</span>
                <span className="font-semibold text-gray-100">
                  {formatDate(item.createdAt)}
                </span>
              </div>

              <div className="flex flex-col gap-1">
                <span className="text-gray-500">Resolvido em</span>
                <span className="font-semibold text-gray-100">
                  {formatDate(item.solvedAt)}
                </span>
              </div>
            </div>
          )}

          {/* Edit mode */}
          {isEditing && (
            <div className="flex flex-col gap-4 bg-[#202c3f] rounded-lg p-5 border border-gray-700/50">
              <h3 className="text-gray-200 font-semibold">Editar Ocorrência</h3>

              <div className="grid grid-cols-2 gap-4">
                <div className="flex flex-col gap-1.5">
                  <label className="text-gray-400 text-xs uppercase tracking-wider">
                    Latitude
                  </label>
                  <input
                    type="number"
                    value={editData.latitude}
                    onChange={(e) =>
                      setEditData((prev) => ({
                        ...prev,
                        latitude: parseFloat(e.target.value) || 0,
                      }))
                    }
                    className="bg-[#1a2332] border border-gray-600 rounded-md px-3 py-2 text-gray-100 text-sm focus:outline-none focus:border-emerald-500 transition-colors"
                    step="0.0001"
                  />
                </div>

                <div className="flex flex-col gap-1.5">
                  <label className="text-gray-400 text-xs uppercase tracking-wider">
                    Longitude
                  </label>
                  <input
                    type="number"
                    value={editData.longitude}
                    onChange={(e) =>
                      setEditData((prev) => ({
                        ...prev,
                        longitude: parseFloat(e.target.value) || 0,
                      }))
                    }
                    className="bg-[#1a2332] border border-gray-600 rounded-md px-3 py-2 text-gray-100 text-sm focus:outline-none focus:border-emerald-500 transition-colors"
                    step="0.0001"
                  />
                </div>

                <div className="flex flex-col gap-1.5 col-span-2">
                  <label className="text-gray-400 text-xs uppercase tracking-wider">
                    Nível de Severidade (1–5)
                  </label>
                  <div className="flex gap-2">
                    {[1, 2, 3, 4, 5].map((lvl) => (
                      <button
                        key={lvl}
                        type="button"
                        onClick={() =>
                          setEditData((prev) => ({ ...prev, level: lvl }))
                        }
                        className={`w-10 h-10 rounded-md font-bold text-sm transition-colors cursor-pointer ${
                          editData.level === lvl
                            ? 'bg-emerald-500 text-black'
                            : 'bg-[#1a2332] text-gray-400 hover:bg-gray-700 border border-gray-600'
                        }`}
                      >
                        {lvl}
                      </button>
                    ))}
                  </div>
                </div>

                <div className="flex flex-col gap-1.5">
                  <label className="text-gray-400 text-xs uppercase tracking-wider">
                    Área Estimada (ha)
                  </label>
                  <input
                    type="number"
                    value={editData.estimatedAreaHectares ?? ''}
                    onChange={(e) =>
                      setEditData((prev) => ({
                        ...prev,
                        estimatedAreaHectares: e.target.value
                          ? parseFloat(e.target.value)
                          : undefined,
                      }))
                    }
                    className="bg-[#1a2332] border border-gray-600 rounded-md px-3 py-2 text-gray-100 text-sm focus:outline-none focus:border-emerald-500 transition-colors"
                    placeholder="Opcional"
                    min="0"
                    step="0.1"
                  />
                </div>

                <div className="flex flex-col gap-1.5">
                  <label className="text-gray-400 text-xs uppercase tracking-wider">
                    Confirmado em Campo
                  </label>
                  <div className="flex gap-2">
                    {([true, false] as const).map((val) => (
                      <button
                        key={String(val)}
                        type="button"
                        onClick={() =>
                          setEditData((prev) => ({ ...prev, confirmed: val }))
                        }
                        className={`px-4 py-2 rounded-md text-sm font-semibold transition-colors cursor-pointer ${
                          editData.confirmed === val
                            ? 'bg-emerald-500/20 text-emerald-400 border border-emerald-500/40'
                            : 'bg-[#1a2332] text-gray-400 border border-gray-600 hover:border-gray-500'
                        }`}
                      >
                        {val ? 'Sim' : 'Não'}
                      </button>
                    ))}
                  </div>
                </div>
              </div>

              <div className="flex gap-3 pt-2">
                <button
                  onClick={() => setIsEditing(false)}
                  disabled={isLoading}
                  className="px-4 py-2 rounded-lg text-sm text-gray-400 hover:text-gray-200 border border-gray-600 transition-colors disabled:opacity-50 cursor-pointer"
                >
                  Cancelar
                </button>
                <button
                  onClick={handleSaveEdit}
                  disabled={isLoading}
                  className="px-4 py-2 rounded-lg text-sm font-semibold bg-emerald-500 hover:bg-emerald-600 text-black transition-colors disabled:opacity-50 cursor-pointer"
                >
                  {isLoading ? 'Salvando...' : 'Salvar Alterações'}
                </button>
              </div>
            </div>
          )}

          {/* Allocation Suggestions */}
          {!isEditing && (
            <AllocationSuggestions
              incident={item}
              onAllocated={() => {
                // Refresh modal data if needed, but for now we just close it or let the user know. 
                // Wait, withLoading isn't fetching by id here. incidentService doesn't have findById. 
                // Ah! Before, I tried `incidentService.findById(item.id)` but the API wasn't implemented or I just threw it there.
                // Wait, let's just trigger onUpdate since the user clicks accept.
                // Or maybe just show an alert or let them close.
                toast.success("Alocação salva! Feche a janela para atualizar o quadro.");
              }}
            />
          )}

          {/* Action buttons */}
          {!isEditing && (
            <div className="flex flex-wrap gap-2.5 pt-2 border-t border-gray-700/50">
              <button
                onClick={() => setIsEditing(true)}
                disabled={isLoading}
                className="flex items-center gap-1.5 px-3.5 py-2 rounded-lg text-sm font-medium text-gray-300 bg-[#202c3f] hover:bg-[#283548] border border-gray-700/50 transition-colors disabled:opacity-50 cursor-pointer"
              >
                ✏️ Editar
              </button>

              {!item.confirmed && (
                <button
                  onClick={handleConfirm}
                  disabled={isLoading}
                  className="flex items-center gap-1.5 px-3.5 py-2 rounded-lg text-sm font-medium text-yellow-400 bg-yellow-500/10 hover:bg-yellow-500/20 border border-yellow-500/20 transition-colors disabled:opacity-50 cursor-pointer"
                >
                  ✅ Confirmar Incidente
                </button>
              )}

              <button
                onClick={handleRecalculate}
                disabled={isLoading}
                className="flex items-center gap-1.5 px-3.5 py-2 rounded-lg text-sm font-medium text-blue-400 bg-blue-500/10 hover:bg-blue-500/20 border border-blue-500/20 transition-colors disabled:opacity-50 cursor-pointer"
              >
                🔄 Recalcular Risco
              </button>

              {item.status !== IncidentStatus.SOLVED && (
                <button
                  onClick={handleSolve}
                  disabled={isLoading}
                  className="flex items-center gap-1.5 px-3.5 py-2 rounded-lg text-sm font-medium text-emerald-400 bg-emerald-500/10 hover:bg-emerald-500/20 border border-emerald-500/20 transition-colors disabled:opacity-50 cursor-pointer"
                >
                  ✔ Marcar como Resolvida
                </button>
              )}

              {isLoading && (
                <span className="text-gray-500 text-sm self-center italic">
                  Processando...
                </span>
              )}
            </div>
          )}
        </div>

        {/* Footer */}
        <div className="p-8 pt-4 border-t border-gray-700/50 flex justify-end shrink-0">
          <button
            onClick={onClose}
            className="bg-emerald-500 hover:bg-emerald-600 text-background px-4 py-2 rounded-lg font-bold transition-colors cursor-pointer"
          >
            Concluir
          </button>
        </div>
      </div>
    </div>
  );
}
