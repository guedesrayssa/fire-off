import { IncidentStatus } from '@/types';
import { OccurrencesResponseDTO } from '@/types/occurrences';
import { OccurrenceCard } from './occurrence-card';

interface KanbanColumnProps {
  title: string;
  count: number;
  status: IncidentStatus;
  items: OccurrencesResponseDTO[];
  onDrop: (e: React.DragEvent, status: IncidentStatus) => void;
  onDragOver: (e: React.DragEvent) => void;
  onViewItem: (item: OccurrencesResponseDTO) => void;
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
      className="flex-1 min-w-95 flex flex-col gap-5 bg-transparent rounded-xl border-2 border-transparent transition-colors"
      onDragOver={onDragOver}
      onDrop={(e) => onDrop(e, status)}
    >
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-2">
          <h2 className="text-white font-bold text-xl">{title}</h2>
          <span className="bg-emerald-500/20 text-emerald-500 px-2 py-0.5 rounded text-base font-bold">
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
          className="text-gray-400"
        >
          <circle cx="12" cy="12" r="1"></circle>
          <circle cx="19" cy="12" r="1"></circle>
          <circle cx="5" cy="12" r="1"></circle>
        </svg>
      </div>
      {items.map((item) => (
        <OccurrenceCard
          key={item.id}
          data={item}
          onView={() => onViewItem(item)}
        />
      ))}
      <div className="flex-1 min-h-[100px] rounded-lg border border-dashed border-gray-700/50 flex flex-col justify-center items-center text-gray-500 text-sm">
        Arraste aqui
      </div>
    </div>
  );
}
