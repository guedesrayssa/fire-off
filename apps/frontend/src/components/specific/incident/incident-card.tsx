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
          <div className="flex items-center gap-1">
            <svg
              width="14"
              height="14"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              strokeWidth="2"
              strokeLinecap="round"
              strokeLinejoin="round"
              className="opacity-70"
            >
              <path d="M21 11.5a8.38 8.38 0 0 1-.9 3.8 8.5 8.5 0 0 1-7.6 4.7 8.38 8.38 0 0 1-3.8-.9L3 21l1.9-5.7a8.38 8.38 0 0 1-.9-3.8 8.5 8.5 0 0 1 4.7-7.6 8.38 8.38 0 0 1 3.8-.9h.5a8.48 8.48 0 0 1 8 8v.5z"></path>
            </svg>
          </div>
          <div className="flex items-center gap-1">
            <svg
              width="14"
              height="14"
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              strokeWidth="2"
              strokeLinecap="round"
              strokeLinejoin="round"
              className="opacity-70"
            >
              <path d="M21.44 11.05l-9.19 9.19a6 6 0 0 1-8.49-8.49l9.19-9.19a4 4 0 0 1 5.66 5.66l-9.2 9.19a2 2 0 0 1-2.83-2.83l8.49-8.48"></path>
            </svg>
          </div>
        </div>
      </div>

      <div className="flex flex-col gap-1">
        <div className="flex justify-between items-center text-base">
          <span className="font-bold text-gray-200">ID {data.id}</span>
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
        <button className="text-gray-400 hover:text-white transition-colors cursor-pointer">
          <svg
            width="20"
            height="20"
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            strokeWidth="2"
            strokeLinecap="round"
            strokeLinejoin="round"
          >
            <circle cx="12" cy="12" r="1"></circle>
            <circle cx="19" cy="12" r="1"></circle>
            <circle cx="5" cy="12" r="1"></circle>
          </svg>
        </button>
      </div>
    </div>
  );
}
