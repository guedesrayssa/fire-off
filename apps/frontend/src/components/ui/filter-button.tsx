import * as React from 'react';
import { Icon } from '@/components/ui/icon';

interface FilterButtonProps extends React.ButtonHTMLAttributes<HTMLButtonElement> {
  label: string;
}

export function FilterButton({
  label,
  className,
  ...props
}: FilterButtonProps) {
  return (
    <button
      className={`flex items-center gap-4 bg-[#202C3F] rounded-full pl-4 pr-1 py-1 text-sm text-[#F7F7F7] hover:bg-[#2a3850] transition-colors focus:outline-none focus:ring-2 focus:ring-[#32445E] ${className || ''}`}
      {...props}
    >
      <span className="font-medium">{label}</span>
      <div className="flex items-center justify-center w-7 h-7 rounded-full bg-[#32445E] text-white">
        <Icon name="ChevronDownOutlined" size={16} />
      </div>
    </button>
  );
}
