import { IncidentResponseDTO } from "@/types";

interface IncidentCardProps {
  data: IncidentResponseDTO;
  onView: () => void;
}

export function IncidentCard({ data, onView }: IncidentCardProps) {
  const getSeverityStyles = (level: number) => {
    if (level >= 5) {
      return "border-[#ff4d5e]/60 bg-[#ff4d5e]/10 text-[#ff6978]";
    }
    if (level >= 4) {
      return "border-[#ff922b]/60 bg-[#ff922b]/10 text-[#ffad5a]";
    }
    if (level >= 3) {
      return "border-[#ffd43b]/55 bg-[#ffd43b]/10 text-[#ffe066]";
    }
    return "border-[#20c997]/55 bg-[#20c997]/10 text-[#44e0b1]";
  };

  return (
    <div
      draggable
      onDragStart={(e) => {
        e.dataTransfer.setData("incidentId", data.id);
      }}
      className="dashboard-panel-soft dashboard-panel-hover flex cursor-grab flex-col gap-3 rounded-xl px-3 py-3 active:cursor-grabbing"
    >
      <div className="flex items-start justify-between gap-2">
        <div
          className={`inline-flex h-8 min-w-8 items-center justify-center rounded-full border px-2 text-[0.72rem] font-bold tracking-[-0.02em] ${getSeverityStyles(data.level)}`}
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
      </div>

      <div className="grid grid-cols-2 gap-2">
        <div className="rounded-lg border border-white/8 bg-black/10 px-2.5 py-2">
          <p className="text-[0.64rem] uppercase tracking-[0.12em] text-white/42">
            FWI
          </p>
          <p className="mt-0.5 text-[0.76rem] font-semibold text-white/80">
            {Number.isFinite(Number(data.riskFactor))
              ? Number(data.riskFactor).toFixed(2)
              : '-'}
          </p>
        </div>
        <div className="rounded-lg border border-white/8 bg-black/10 px-2.5 py-2">
          <p className="text-[0.64rem] uppercase tracking-[0.12em] text-white/42">
            Área estimada
          </p>
          <p className="mt-0.5 text-[0.76rem] font-semibold text-white/80">
            {data.estimatedAreaHectares != null
              ? `${data.estimatedAreaHectares.toFixed(1)} ha`
              : 'N/D'}
          </p>
        </div>
      </div>

      <div className="mt-0.5 flex items-center justify-end">
        <button
          onClick={onView}
          className="inline-flex h-8 items-center rounded-lg border border-[#53b7ff]/20 bg-[#243247] px-3 text-[0.76rem] font-semibold text-[#9edcff] transition-colors hover:border-[#53b7ff]/35 hover:bg-[#2c3d56]"
        >
          Visualizar
        </button>
        <button className="text-gray-400 hover:text-white transition-colors cursor-pointer"></button>
      </div>
    </div>
  );
}
