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
    <div className={`w-full overflow-x-auto rounded-lg ${bordered ? 'border border-gray-700' : ''} ${className}`}>
      <table className="w-full">
        <thead className="bg-[#202C3F]">
          <tr>
            {columns.map((column) => (
              <th
                key={column.key}
                className={`${compact ? 'py-2 px-3' : 'py-4 px-6'} font-semibold text-gray-300 ${getAlignmentClass(column.align)}`}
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
                className={`${compact ? 'py-4' : 'py-8'} text-center text-gray-400`}
              >
                <div className="flex items-center justify-center gap-2">
                  <div className="w-5 h-5 border-2 border-[#3aff8f] border-t-transparent rounded-full animate-spin"></div>
                  <span>Carregando...</span>
                </div>
              </td>
            </tr>
          ) : data.length === 0 ? (
            <tr>
              <td
                colSpan={columns.length}
                className={`${compact ? 'py-4' : 'py-8'} text-center text-gray-400`}
              >
                {emptyMessage}
              </td>
            </tr>
          ) : (
            data.map((row, index) => (
              <tr
                key={keyExtractor(row, index)}
                className={`
                  ${striped && index % 2 === 1 ? 'bg-[#26344b99]' : 'bg-[#26344b]'}
                  ${hoverable ? 'hover:bg-[#26344b77] transition-colors' : ''}
                  ${onRowClick ? 'cursor-pointer' : ''}
                `}
                onClick={() => onRowClick?.(row, index)}
              >
                {columns.map((column) => (
                  <td
                    key={column.key}
                    className={`${compact ? 'py-2 px-3' : 'py-3 px-6'} text-gray-200 ${getAlignmentClass(column.align)}`}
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
