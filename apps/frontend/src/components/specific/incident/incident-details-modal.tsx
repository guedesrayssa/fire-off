import { IncidentStatus } from '@/types';
import { IncidentResponseDTO } from '@/types/incident';

interface incidentDetailsModalProps {
  item: IncidentResponseDTO;
  onClose: () => void;
  onStatusChange: (newStatus: IncidentStatus) => void;
}

export function incidentDetailsModal({
  item,
  onClose,
  onStatusChange,
}: incidentDetailsModalProps) {
  return (
    <div className="fixed inset-0 z-50 flex items-center justify-center bg-black/60 backdrop-blur-sm p-5">
      <div className="bg-[#1a2332] border border-gray-700/50 w-full max-w-2xl rounded-xl shadow-2xl relative flex flex-col">
        <div className="flex justify-between items-center p-8 border-b border-gray-700/50">
          <h2 className="text-xl font-bold text-white tracking-tight">
            Detalhes da Ocorrência
          </h2>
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
                {item.productiveUnit?.name || 'Não informada'}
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
          </div>
        </div>
        <div className="p-8 pt-0 flex justify-end">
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
