"use client";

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
    { value: IncidentStatus.OPEN, label: "Pendente" },
    { value: IncidentStatus.WAITING_OPERATOR, label: "Aguardando Operador" },
    { value: IncidentStatus.IN_PROGRESS, label: "Em Andamento" },
    { value: IncidentStatus.SOLVED, label: "Finalizada" },
  ];

  const formatDate = (dateStr?: string | null) => {
    if (!dateStr) return "—";
    return new Date(dateStr).toLocaleString("pt-BR", {
      day: "2-digit",
      month: "2-digit",
      year: "numeric",
      hour: "2-digit",
      minute: "2-digit",
    });
  };

  const getSeverityStyles = (level: number) => {
    if (level >= 5) return "border-[#ff4d5e]/60 bg-[#ff4d5e]/10 text-[#ff6978]";
    if (level >= 4) return "border-[#ff922b]/60 bg-[#ff922b]/10 text-[#ffad5a]";
    if (level >= 3) return "border-[#ffd43b]/55 bg-[#ffd43b]/10 text-[#ffe066]";
    return "border-[#20c997]/55 bg-[#20c997]/10 text-[#44e0b1]";
  };

  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-sm p-5">
      <div className="dashboard-panel relative flex max-h-[90vh] w-full max-w-2xl flex-col overflow-hidden">
        {/* Header */}
        <div className="flex shrink-0 items-center justify-between border-b border-white/10 px-5 py-4">
          <div>
            <h2 className="text-[1.04rem] font-semibold tracking-[-0.02em] text-white">
              Detalhes da Ocorrência
            </h2>
            <p className="mt-0.5 select-all font-mono text-[0.68rem] text-white/45">
              {item.id}
            </p>
          </div>
          <button
            onClick={onClose}
            className="text-white/55 transition-colors hover:text-white"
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
        <div className="scrollbar-custom flex flex-1 flex-col gap-5 overflow-y-auto px-5 py-4 text-sm">
          {/* Status */}
          <div className="flex flex-col gap-2">
            <span className="text-[0.64rem] font-semibold uppercase tracking-[0.14em] text-white/45">
              Status
            </span>
            <select
              value={item.status}
              onChange={(e) =>
                handleStatusChange(e.target.value as IncidentStatus)
              }
              disabled={isLoading}
              className="h-9 w-fit rounded-lg border border-white/12 bg-[#182334] px-3 text-[0.78rem] font-semibold text-white/88 transition-colors focus:border-[#3AFF8F]/30 focus:outline-none disabled:opacity-50"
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
            <div className="grid grid-cols-1 gap-3 text-white/78 sm:grid-cols-2">
              <div className="flex flex-col gap-1">
                <span className="text-[0.68rem] uppercase tracking-[0.12em] text-white/42">
                  Localização Central
                </span>
                <span className="text-[0.82rem] font-semibold text-white/92">
                  {item.latitude?.toFixed(4) ?? 0},{" "}
                  {item.longitude?.toFixed(4) ?? 0}
                </span>
              </div>

              <div className="flex flex-col gap-1">
                <span className="text-[0.68rem] uppercase tracking-[0.12em] text-white/42">
                  Fazenda
                </span>
                <span className="text-[0.82rem] font-semibold text-white/92">
                  {item.productiveUnit?.name || "Sem Unidade"}
                </span>
              </div>

              <div className="flex flex-col gap-1">
                <span className="text-[0.68rem] uppercase tracking-[0.12em] text-white/42">
                  Fator de Risco Base
                </span>
                <span className="text-[0.82rem] font-semibold text-white/92">
                  {item.riskFactor ?? "N/A"}
                </span>
              </div>

              <div className="flex flex-col gap-1">
                <span className="text-[0.68rem] uppercase tracking-[0.12em] text-white/42">
                  Nível de Severidade
                </span>
                <span
                  className={`inline-flex h-8 min-w-8 items-center justify-center rounded-full border px-2 text-[0.72rem] font-bold tracking-[-0.02em] ${getSeverityStyles(item.level)}`}
                >
                  {item.level}
                </span>
              </div>

              <div className="flex flex-col gap-1">
                <span className="text-[0.68rem] uppercase tracking-[0.12em] text-white/42">
                  Área Estimada
                </span>
                <span className="text-[0.82rem] font-semibold text-white/92">
                  {item.estimatedAreaHectares != null
                    ? `${item.estimatedAreaHectares} ha`
                    : "—"}
                </span>
              </div>

              <div className="flex flex-col gap-1">
                <span className="text-[0.68rem] uppercase tracking-[0.12em] text-white/42">
                  Confirmado em Campo
                </span>
                <span
                  className={`text-[0.82rem] font-semibold ${
                    item.confirmed ? "text-[#73f5b4]" : "text-[#ffe066]"
                  }`}
                >
                  {item.confirmed ? "Sim" : "Não"}
                </span>
              </div>

              <div className="flex flex-col gap-1">
                <span className="text-[0.68rem] uppercase tracking-[0.12em] text-white/42">
                  Criado em
                </span>
                <span className="text-[0.82rem] font-semibold text-white/92">
                  {formatDate(item.createdAt)}
                </span>
              </div>

              <div className="flex flex-col gap-1">
                <span className="text-[0.68rem] uppercase tracking-[0.12em] text-white/42">
                  Resolvido em
                </span>
                <span className="text-[0.82rem] font-semibold text-white/92">
                  {formatDate(item.solvedAt)}
                </span>
              </div>
            </div>
          )}

          {/* Edit mode */}
          {isEditing && (
            <div className="dashboard-panel-soft flex flex-col gap-4 rounded-lg p-4">
              <h3 className="text-[0.82rem] font-semibold text-white/86">
                Editar ocorrência
              </h3>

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
                    className="h-9 rounded-md border border-white/12 bg-[#182334] px-3 text-[0.78rem] text-white/90 transition-colors focus:border-[#3AFF8F]/30 focus:outline-none"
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
                    className="h-9 rounded-md border border-white/12 bg-[#182334] px-3 text-[0.78rem] text-white/90 transition-colors focus:border-[#3AFF8F]/30 focus:outline-none"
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
                            ? "bg-[#3AFF8F] text-[#0d1c16]"
                            : "border border-white/12 bg-[#182334] text-white/55 hover:bg-[#202f44]"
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
                    value={editData.estimatedAreaHectares ?? ""}
                    onChange={(e) =>
                      setEditData((prev) => ({
                        ...prev,
                        estimatedAreaHectares: e.target.value
                          ? parseFloat(e.target.value)
                          : undefined,
                      }))
                    }
                    className="h-9 rounded-md border border-white/12 bg-[#182334] px-3 text-[0.78rem] text-white/90 transition-colors focus:border-[#3AFF8F]/30 focus:outline-none"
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
                            ? "border border-[#3AFF8F]/32 bg-[#3AFF8F]/10 text-[#73f5b4]"
                            : "border border-white/12 bg-[#182334] text-white/58 hover:text-white/80"
                        }`}
                      >
                        {val ? "Sim" : "Não"}
                      </button>
                    ))}
                  </div>
                </div>
              </div>

              <div className="flex gap-3 pt-2">
                <button
                  onClick={() => setIsEditing(false)}
                  disabled={isLoading}
                  className="h-9 rounded-lg border border-white/12 px-4 text-[0.78rem] font-medium text-white/70 transition-colors hover:text-white disabled:opacity-50"
                >
                  Cancelar
                </button>
                <button
                  onClick={handleSaveEdit}
                  disabled={isLoading}
                  className="h-9 rounded-lg bg-[#3AFF8F] px-4 text-[0.78rem] font-semibold text-[#0d1c16] transition-colors hover:bg-[#5cffaa] disabled:opacity-50"
                >
                  {isLoading ? "Salvando..." : "Salvar Alterações"}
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
            <div className="flex flex-wrap gap-2.5 border-t border-white/10 pt-2">
              <button
                onClick={() => setIsEditing(true)}
                disabled={isLoading}
                className="inline-flex h-9 items-center rounded-lg border border-white/12 bg-[#182334] px-3.5 text-[0.78rem] font-medium text-white/80 transition-colors hover:bg-[#22324a] disabled:opacity-50"
              >
                Editar
              </button>

              {!item.confirmed && (
                <button
                  onClick={handleConfirm}
                  disabled={isLoading}
                  className="inline-flex h-9 items-center rounded-lg border border-[#ffd43b]/24 bg-[#ffd43b]/10 px-3.5 text-[0.78rem] font-medium text-[#ffe066] transition-colors hover:bg-[#ffd43b]/16 disabled:opacity-50"
                >
                  Confirmar incidente
                </button>
              )}

              <button
                onClick={handleRecalculate}
                disabled={isLoading}
                className="inline-flex h-9 items-center rounded-lg border border-[#53b7ff]/24 bg-[#53b7ff]/10 px-3.5 text-[0.78rem] font-medium text-[#7fd1ff] transition-colors hover:bg-[#53b7ff]/16 disabled:opacity-50"
              >
                Recalcular risco
              </button>

              {item.status !== IncidentStatus.SOLVED && (
                <button
                  onClick={handleSolve}
                  disabled={isLoading}
                  className="inline-flex h-9 items-center rounded-lg border border-[#3AFF8F]/24 bg-[#3AFF8F]/10 px-3.5 text-[0.78rem] font-medium text-[#73f5b4] transition-colors hover:bg-[#3AFF8F]/16 disabled:opacity-50"
                >
                  Marcar como resolvida
                </button>
              )}

              {isLoading && (
                <span className="self-center text-[0.74rem] italic text-white/45">
                  Processando...
                </span>
              )}
            </div>
          )}
        </div>

        {/* Footer */}
        <div className="flex shrink-0 justify-end border-t border-white/10 px-5 py-4">
          <button
            onClick={onClose}
            className="h-9 rounded-lg bg-[#3AFF8F] px-4 text-[0.78rem] font-semibold text-[#0d1c16] transition-colors hover:bg-[#5cffaa]"
          >
            Concluir
          </button>
        </div>
      </div>
    </div>
  );
}
