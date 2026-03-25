'use client';

export interface TableColumn<T> {
  key: string;
  header: string;
  width?: string;
  align?: 'left' | 'center' | 'right';
  render?: (row: T, index: number) => React.ReactNode;
  sortable?: boolean;
}

export interface TableProps<T> {
  columns: TableColumn<T>[];
  data: T[];
  keyExtractor: (row: T, index: number) => string | number;
  className?: string;
  loading?: boolean;
  emptyMessage?: string;
  striped?: boolean;
  hoverable?: boolean;
  bordered?: boolean;
  compact?: boolean;
  onRowClick?: (row: T, index: number) => void;
}

export function Table<T>({
  columns,
  data,
  keyExtractor,
  className = '',
  loading = false,
  emptyMessage = 'Nenhum dado disponível',
  striped = true,
  hoverable = true,
  bordered = false,
  compact = false,
  onRowClick,
}: TableProps<T>) {
  const getCellValue = (row: T, column: TableColumn<T>, index: number) => {
    if (column.render) {
      return column.render(row, index);
    }
    return (row as any)[column.key] ?? '-';
  };

  const getAlignmentClass = (align?: 'left' | 'center' | 'right') => {
    switch (align) {
      case 'center':
        return 'text-center';
      case 'right':
        return 'text-right';
      default:
        return 'text-left';
    }
  };

  return (
    <div
      className={`dashboard-panel overflow-x-auto rounded-[1.35rem] border border-white/8 p-1.5 shadow-[0_12px_28px_rgba(5,10,19,0.14)] ${bordered ? 'border-gray-700/70' : ''} ${className}`}
    >
      <table className="w-full min-w-[720px] border-separate border-spacing-y-1.5 text-[0.8rem]">
        <thead className="bg-transparent">
          <tr>
            {columns.map((column) => (
              <th
                key={column.key}
                className={`${compact ? 'px-3 py-2' : 'px-4 py-3'} bg-white/[0.04] text-[0.62rem] font-semibold uppercase tracking-[0.16em] text-white/42 ${getAlignmentClass(column.align)} first:rounded-l-xl last:rounded-r-xl`}
                style={{ width: column.width }}
              >
                {column.header}
              </th>
            ))}
          </tr>
        </thead>
        <tbody>
          {loading ? (
            <tr>
              <td
                colSpan={columns.length}
                className={`${compact ? 'py-5' : 'py-8'} text-center text-gray-400`}
              >
                <div className="flex items-center justify-center gap-3 rounded-xl bg-white/[0.03] px-4 py-5">
                  <div className="h-4 w-4 rounded-full border-2 border-[#3aff8f] border-t-transparent animate-spin"></div>
                  <span>Carregando...</span>
                </div>
              </td>
            </tr>
          ) : data.length === 0 ? (
            <tr>
              <td
                colSpan={columns.length}
                className={`${compact ? 'py-5' : 'py-8'} text-center text-gray-400`}
              >
                <div className="rounded-xl bg-white/[0.03] px-4 py-5">
                  {emptyMessage}
                </div>
              </td>
            </tr>
          ) : (
            data.map((row, index) => (
              <tr
                key={keyExtractor(row, index)}
                className={`
                  ${striped && index % 2 === 1 ? 'bg-[#253249]' : 'bg-[#212d42]'}
                  ${hoverable ? 'hover:-translate-y-0.5 hover:bg-[#2a364c] transition-all duration-200' : ''}
                  ${onRowClick ? 'cursor-pointer' : ''}
                `}
                onClick={() => onRowClick?.(row, index)}
              >
                {columns.map((column) => (
                  <td
                    key={column.key}
                    className={`${compact ? 'px-3 py-2.5' : 'px-4 py-3'} border-y border-white/5 text-gray-200 first:rounded-l-xl first:border-l first:border-white/5 last:rounded-r-xl last:border-r last:border-white/5 ${getAlignmentClass(column.align)}`}
                  >
                    {getCellValue(row, column, index)}
                  </td>
                ))}
              </tr>
            ))
          )}
        </tbody>
      </table>
    </div>
  );
}
