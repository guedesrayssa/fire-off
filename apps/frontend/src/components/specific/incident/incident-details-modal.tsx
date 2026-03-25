'use client';

import { useState } from 'react';
import { IncidentStatus } from '@/types';
import { IncidentResponseDTO } from '@/types/incident';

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

  const handleSolve = () =>
    withLoading(() => incidentService.solve(item.id));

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
            <p className="text-gray-500 text-xs font-mono mt-0.5 select-all">{item.id}</p>
          </div>
          <button
            onClick={onClose}
            className="text-gray-400 hover:text-white transition-colors cursor-pointer"
          >
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2">
              <line x1="18" y1="6" x2="6" y2="18"></line>
              <line x1="6" y1="6" x2="18" y2="18"></line>
            </svg>
          </button>
        </div>
        <div className="p-8 flex flex-col gap-5 text-base text-gray-300">
          <div className="grid grid-cols-2 gap-5">
            <div className="flex flex-col gap-1">
              <span className="text-gray-500">ID</span>
              <span className="font-semibold text-gray-100">{item.id}</span>
            </div>
            <div className="flex flex-col gap-1">
              <span className="text-gray-500">Status</span>
              <select
                value={item.status || IncidentStatus.OPEN}
                onChange={(e) =>
                  onStatusChange(e.target.value as IncidentStatus)
                }
                className="bg-[#2A3850] text-[#f7f7f7] font-semibold border border-gray-600 rounded-md px-2 py-1 focus:outline-none focus:border-emerald-500 transition-colors cursor-pointer w-fit"
              >
                <option value={IncidentStatus.OPEN}>Pendente</option>
                <option value={IncidentStatus.IN_PROGRESS}>Em andamento</option>
                <option value={IncidentStatus.SOLVED}>Finalizada</option>
              </select>
            </div>
            <div className="flex flex-col gap-1">
              <span className="text-gray-500">Localização Central</span>
              <span className="font-semibold text-gray-100">
                {item.latitude?.toFixed(4) || 0},{' '}
                {item.longitude?.toFixed(4) || 0}
              </span>
            </div>
            <div className="flex flex-col gap-1">
              <span className="text-gray-500">Fazenda</span>
              <span className="font-semibold text-gray-100">
                {item.productiveUnitId}
              </span>
            </div>
            <div className="flex flex-col gap-1 col-span-2">
              <span className="text-gray-500">Fator de Risco Base</span>
              <span className="font-semibold text-gray-100">
                {item.riskFactor || 'N/A'}
              </span>
            </div>
            <div className="flex flex-col gap-2 col-span-2 pt-2 border-t border-gray-700/50 mt-2">
              <span className="text-gray-500">
                Recursos Demandados pelo Algoritmo
              </span>
              <div className="flex flex-wrap gap-2">
                {Object.entries((item as any).resourceDemands || {}).map(
                  ([res, amount], i) => (
                    <span
                      key={i}
                      className="bg-[#32445E]/50 text-[#F7F7F7] px-2.5 py-1 rounded-md text-base border border-gray-600/30"
                    >
                      {amount as React.ReactNode}x {res}
                    </span>
                  ),
                )}
              </div>
            </div>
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
