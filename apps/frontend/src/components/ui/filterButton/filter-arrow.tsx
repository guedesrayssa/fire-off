import * as React from 'react';
import { Icon } from '@/components/ui/icon';

interface FilterProps extends React.SelectHTMLAttributes<HTMLSelectElement> {}

export function Filter({ className, children, ...props }: FilterProps) {
  return (
    <div className="relative">
      <select
        className={`appearance-none cursor-pointer bg-[#202C3F] rounded-full pl-5 pr-12 py-3 text-base text-[#F7F7F7] font-medium hover:bg-[#2a3850] transition-colors focus:outline-none focus:ring-2 focus:ring-[#32445E] ${className || ''}`}
        style={{ colorScheme: 'dark' }}
        {...props}
      >
        {React.Children.map(children, (child) => {
          if (React.isValidElement(child)) {
            const element = child as React.ReactElement<any>;
            return React.cloneElement(element, {
              className: `bg-[#202C3F] text-[#F7F7F7] ${element.props.className || ''}`,
            });
          }
          return child;
        })}
      </select>
      <div className="absolute right-1 top-1/2 -translate-y-1/2 flex items-center justify-center w-10 h-10 rounded-full bg-[#32445E] text-white pointer-events-none">
        <Icon name="ChevronDownOutlined" size={20} />
      </div>
    </div>
  );
}
