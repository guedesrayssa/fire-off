import { IncidentResponseDTO } from '@/types';

interface IncidentCardProps {
  data: IncidentResponseDTO;
  onView: () => void;
}

export function IncidentCard({ data, onView }: IncidentCardProps) {
  return (
    <div
      draggable
      onDragStart={(e) => {
        e.dataTransfer.setData('incidentId', data.id);
      }}
      className="bg-[#202C3F] border border-gray-700/50 rounded-xl p-5 flex flex-col gap-5 cursor-grab active:cursor-grabbing hover:border-gray-500 transition-colors"
    >
      <div className="flex justify-between items-start">
        <div
          className={`px-3 py-1.5 rounded-md text-base font-semibold ${
            data.level === 5
              ? 'bg-red-500/20 text-red-500'
              : data.level === 3
                ? 'bg-yellow-500/20 text-yellow-500'
                : 'bg-emerald-500/20 text-emerald-500'
          }`}
        >
          Nível {data.level}
        </div>
        <div className="flex gap-3 text-gray-400 text-base">
          <div className="flex items-center gap-1"></div>
          <div className="flex items-center gap-1"></div>
        </div>
      </div>

      <div className="flex flex-col gap-1">
        <div className="flex justify-between items-center text-base">
          <span className="font-bold text-gray-200">ID {data.id}</span>
        </div>
        <span className="text-gray-300 text-base">
          {data.productiveUnit?.name || 'Unidade'}
        </span>
      </div>

      <div className="grid grid-cols-2 gap-2">
        <div className="rounded-lg border border-white/8 bg-black/10 px-2.5 py-2">
          <p className="text-[0.64rem] uppercase tracking-[0.12em] text-white/42">
            Status
          </p>
          <p className="mt-0.5 text-[0.76rem] font-semibold text-white/80">
            {data.statusDisplayName}
          </p>
        </div>
        <div className="rounded-lg border border-white/8 bg-black/10 px-2.5 py-2">
          <p className="text-[0.64rem] uppercase tracking-[0.12em] text-white/42">
            Criado em
          </p>
          <p className="mt-0.5 text-[0.76rem] font-semibold text-white/80">
            {new Date(data.createdAt).toLocaleDateString("pt-BR")}
          </p>
        </div>
        <span className="text-gray-300 text-base">{data.productiveUnit?.name || 'Unidade'}</span>
      </div>

      <div className="grid grid-cols-2 gap-2">
        <div className="rounded-lg border border-white/8 bg-black/10 px-2.5 py-2">
          <p className="text-[0.64rem] uppercase tracking-[0.12em] text-white/42">
            FWI
          </p>
          <p className="mt-0.5 text-[0.76rem] font-semibold text-white/80">
            {Number.isFinite(Number(data.riskFactor))
              ? Number(data.riskFactor).toFixed(2)
              : "-"}
          </p>
        </div>
        <div className="rounded-lg border border-white/8 bg-black/10 px-2.5 py-2">
          <p className="text-[0.64rem] uppercase tracking-[0.12em] text-white/42">
            Área estimada
          </p>
          <p className="mt-0.5 text-[0.76rem] font-semibold text-white/80">
            {data.estimatedAreaHectares != null
              ? `${data.estimatedAreaHectares.toFixed(1)} ha`
              : "N/D"}
          </p>
        </div>
      </div>

      <div className="flex justify-between items-center mt-2">
        <button
          onClick={onView}
          className="bg-[#32445E] hover:bg-[#3a506b] text-gray-200 text-base px-3 py-1.5 rounded transition-colors cursor-pointer"
        >
          Visualizar
        </button>
        <button className="text-gray-400 hover:text-white transition-colors cursor-pointer"></button>
      </div>
    </div>
  );
}
