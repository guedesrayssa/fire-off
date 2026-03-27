import { IncidentResponseDTO } from '@/types';

interface IncidentCardProps {
  data: IncidentResponseDTO;
  onView: () => void;
}

function getSeverityStyles(level: number) {
  if (level >= 5) return "border-[#ff4d5e]/50 bg-[#ff4d5e]/15 text-[#ff6978]";
  if (level >= 4) return "border-[#ff922b]/50 bg-[#ff922b]/15 text-[#ffad5a]";
  if (level >= 3) return "border-[#ffd43b]/45 bg-[#ffd43b]/15 text-[#ffe066]";
  return "border-[#20c997]/45 bg-[#20c997]/15 text-[#44e0b1]";
}

export function IncidentCard({ data, onView }: IncidentCardProps) {
  return (
    <div
      draggable
      onDragStart={(e) => {
        e.dataTransfer.setData('incidentId', data.id);
      }}
      className="dashboard-panel-soft rounded-xl p-4 flex flex-col gap-3 cursor-grab active:cursor-grabbing hover:border-white/20 transition-all duration-200"
    >
      <div className="flex items-center justify-between gap-3">
        <span className="font-semibold text-[0.88rem] text-white/90 leading-tight">
          {data.productiveUnit?.name || 'Unidade desconhecida'}
        </span>
        <span
          className={`inline-flex h-7 min-w-7 items-center justify-center rounded-full border px-2 text-[0.68rem] font-bold ${getSeverityStyles(data.level)}`}
        >
          {data.level}
        </span>
      </div>

      <div className="grid grid-cols-2 gap-2">
        <div className="rounded-lg border border-white/8 bg-black/15 px-2.5 py-2">
          <p className="text-[0.6rem] uppercase tracking-[0.1em] text-white/40">
            Status
          </p>
          <p className="mt-0.5 text-[0.74rem] font-medium text-white/80">
            {data.statusDisplayName}
          </p>
        </div>
        <div className="rounded-lg border border-white/8 bg-black/15 px-2.5 py-2">
          <p className="text-[0.6rem] uppercase tracking-[0.1em] text-white/40">
            Criado em
          </p>
          <p className="mt-0.5 text-[0.74rem] font-medium text-white/80">
            {new Date(data.createdAt).toLocaleDateString("pt-BR")}
          </p>
        </div>
      </div>

      <div className="grid grid-cols-2 gap-2">
        <div className="rounded-lg border border-white/8 bg-black/15 px-2.5 py-2">
          <p className="text-[0.6rem] uppercase tracking-[0.1em] text-white/40">
            FWI
          </p>
          <p className="mt-0.5 text-[0.74rem] font-medium text-[#7fd1ff]">
            {Number.isFinite(Number(data.riskFactor))
              ? Number(data.riskFactor).toFixed(2)
              : "-"}
          </p>
        </div>
        <div className="rounded-lg border border-white/8 bg-black/15 px-2.5 py-2">
          <p className="text-[0.6rem] uppercase tracking-[0.1em] text-white/40">
            Última atualização
          </p>
          <p className="mt-0.5 text-[0.74rem] font-medium text-white/80">
            {data.solvedAt
              ? new Date(data.solvedAt).toLocaleDateString("pt-BR")
              : data.statusHistory?.length > 0
                ? new Date(data.statusHistory[data.statusHistory.length - 1].changedAt).toLocaleDateString("pt-BR")
                : new Date(data.createdAt).toLocaleDateString("pt-BR")}
          </p>
        </div>
      </div>

      <button
        onClick={onView}
        className="mt-1 w-full inline-flex h-9 items-center justify-center rounded-lg border border-[#53b7ff]/25 bg-[#243247] text-[0.78rem] font-semibold text-[#9edcff] transition-colors hover:border-[#53b7ff]/40 hover:bg-[#2c3d56]"
      >
        Visualizar
      </button>
    </div>
  );
}
