import * as React from 'react';
import { Icon } from '@/components/ui/icon';

interface CalendarProps extends React.InputHTMLAttributes<HTMLInputElement> {}

export function Calendar({ className, value, ...props }: CalendarProps) {
  const selectedDate = value as string;

  return (
    <div className="relative">
      <input
        type="date"
        value={value}
        className={`absolute inset-0 w-full h-full opacity-0 cursor-pointer ${className || ''}`}
        onClick={(e) => {
          try {
            if ('showPicker' in HTMLInputElement.prototype) {
              e.currentTarget.showPicker();
            }
          } catch (err) {}
        }}
        {...props}
      />
      <div className="flex items-center h-[52px] justify-between gap-4 bg-[#202C3F] rounded-full pl-5 pr-1 py-1 text-base text-[#F7F7F7] hover:bg-[#2a3850] transition-colors focus:outline-none focus:ring-2 focus:ring-[#32445E] pointer-events-none">
        <span className="font-medium whitespace-nowrap">
          {selectedDate
            ? new Date(selectedDate + 'T12:00:00Z').toLocaleDateString('pt-BR')
            : 'Selecione uma Data'}
        </span>
        <div className="flex items-center justify-center w-10 h-10 rounded-full bg-[#32445E] text-white shrink-0">
          <Icon name="CalendarDaysOutlined" size={20} />
        </div>
      </div>
    </div>
  );
}
