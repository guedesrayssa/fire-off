import { ReactNode } from 'react';

interface FilterInputProps {
  type: 'search' | 'select' | 'date';
  placeholder?: string;
  options?: string[];
  value?: string;
  icon?: ReactNode;
  className?: string;
  bgColor?: string;
  disabled?: boolean;
  borderRadius?: string;
}

export function FilterInput({ 
  type, 
  placeholder = '', 
  options = [], 
  value = '',
  icon,
  className = '',
  bgColor = 'bg-white',
  disabled = false,
  borderRadius = 'rounded-2xl'
}: FilterInputProps) {
  
  if (type === 'search') {
    return (
      <div className="relative flex-1 min-w-50">
        <span className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-400">
          <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M21 21l-6-6m2-5a7 7 0 11-14 0 7 7 0 0114 0z" />
          </svg>
        </span>
        <input
          type="text"
          placeholder={placeholder}
          disabled={disabled}
          className={`w-full ${bgColor} border border-gray-700 ${borderRadius} py-2.5 pl-10 pr-4 text-sm text-gray-200 placeholder-gray-500 focus:outline-none focus:border-emerald-500/50 focus:ring-1 focus:ring-emerald-500/50 disabled:opacity-50 disabled:cursor-not-allowed ${className}`}
        />
      </div>
    );
  }

  if (type === 'select') {
    return (
      <div className="relative min-w-37.5">
        <select
          disabled={disabled}
          className={`w-full appearance-none ${bgColor} border border-gray-700 ${borderRadius} py-2.5 px-4 pr-10 text-sm text-gray-200 focus:outline-none focus:border-emerald-500/50 focus:ring-1 focus:ring-emerald-500/50 cursor-pointer disabled:opacity-50 disabled:cursor-not-allowed ${className}`}
          defaultValue={value}
        >
          {options.map((option, index) => (
            <option key={index} value={option}>
              {option}
            </option>
          ))}
        </select>
        <span className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 pointer-events-none">
          <svg className="w-4 h-4" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M19 9l-7 7-7-7" />
          </svg>
        </span>
      </div>
    );
  }

  if (type === 'date') {
    return (
      <div className="relative min-w-45">
        <input
          type="text"
          placeholder={placeholder}
          defaultValue={value}
          disabled={disabled}
          className={`w-full ${bgColor} border border-gray-700 ${borderRadius} py-2.5 pl-4 pr-10 text-sm text-gray-200 placeholder-gray-500 focus:outline-none focus:border-emerald-500/50 focus:ring-1 focus:ring-emerald-500/50 cursor-pointer disabled:opacity-50 disabled:cursor-not-allowed ${className}`}
          readOnly
        />
        <span className="absolute right-3 top-1/2 -translate-y-1/2 text-gray-400 pointer-events-none">
          <svg className="w-5 h-5" fill="none" stroke="currentColor" viewBox="0 0 24 24">
            <path strokeLinecap="round" strokeLinejoin="round" strokeWidth={2} d="M8 7V3m8 4V3m-9 8h10M5 21h14a2 2 0 002-2V7a2 2 0 00-2-2H5a2 2 0 00-2 2v12a2 2 0 002 2z" />
          </svg>
        </span>
      </div>
    );
  }

  return null;
}
