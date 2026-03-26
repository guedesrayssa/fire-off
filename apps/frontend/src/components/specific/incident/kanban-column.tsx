import { IncidentStatus } from '@/types';
import { IncidentResponseDTO } from '@/types';
import { IncidentCard } from './incident-card';

interface KanbanColumnProps {
  title: string;
  count: number;
  status: IncidentStatus;
  items: IncidentResponseDTO[];
  onDrop: (e: React.DragEvent, status: IncidentStatus) => void;
  onDragOver: (e: React.DragEvent) => void;
  onViewItem: (item: IncidentResponseDTO) => void;
}

export function KanbanColumn({
  title,
  count,
  status,
  items,
  onDrop,
  onDragOver,
  onViewItem,
}: KanbanColumnProps) {
  return (
    <div
      className="dashboard-panel flex min-w-[19.8rem] flex-1 flex-col gap-3 rounded-xl px-3 py-3"
      onDragOver={onDragOver}
      onDrop={(e) => onDrop(e, status)}
    >
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-2">
          <h2 className="text-[0.95rem] font-semibold text-white">{title}</h2>
          <span className="inline-flex h-6 min-w-6 items-center justify-center rounded-full bg-[#3AFF8F]/12 px-2 text-[0.72rem] font-semibold text-[#73f5b4]">
            {count}
          </span>
        </div>
        <svg
          width="20"
          height="20"
          viewBox="0 0 24 24"
          fill="none"
          stroke="currentColor"
          strokeWidth="2"
          strokeLinecap="round"
          strokeLinejoin="round"
          className="text-white/42"
        >
          <circle cx="12" cy="12" r="1"></circle>
          <circle cx="19" cy="12" r="1"></circle>
          <circle cx="5" cy="12" r="1"></circle>
        </svg>
      </div>

      <div className="flex min-h-80 flex-1 flex-col gap-2.5">
        {items.map((item) => (
          <IncidentCard
            key={item.id}
            data={item}
            onView={() => onViewItem(item)}
          />
        ))}
      </div>

      <div className="flex min-h-[3.2rem] items-center justify-center rounded-lg border border-dashed border-white/10 text-[0.74rem] text-white/42">
        Arraste e solte aqui
      </div>
    </div>
  );
}
