import { Icon } from '@/components/ui/icon';

interface InfoCardProps {
  title: string;
  value: string | number;
  icon?: React.ReactNode;
  percentage?: string;
  trend?: {
    value: string;
    isPositive?: boolean;
  };
  variant?: 'primary' | 'default';
  hasDropdown?: boolean;
  dropdownType?: 'menu' | 'chevron';
  onDropdownClick?: () => void;
}

export function InfoCard({
  title,
  value,
  icon,
  percentage,
  trend,
  variant = 'default',
  hasDropdown = false,
  dropdownType = 'menu',
  onDropdownClick,
}: InfoCardProps) {
  const bgColor = variant === 'primary' 
    ? 'bg-[#00D9A3]' 
    : 'bg-[#2D3142]';
  
  const textColor = variant === 'primary' 
    ? 'text-[#1A1A1A]' 
    : 'text-white';

  return (
    <div className={`${bgColor} ${textColor} rounded-2xl p-5 flex flex-col justify-between min-h-[120px] relative`}>
      {/* Header with icon and optional dropdown */}
      <div className="flex items-start justify-between mb-3">
        <div className="flex items-center gap-2">
          {icon && (
            <div className="flex items-center justify-center">
              {icon}
            </div>
          )}
          <span className="text-xs font-medium">{title}</span>
        </div>
        
        {hasDropdown && (
          <button 
            onClick={onDropdownClick}
            className="hover:opacity-80 transition-opacity"
            aria-label="Toggle menu"
          >
            {dropdownType === 'chevron' ? (
              <Icon name="ChevronDownOutlined" size={20} />
            ) : (
              <Icon name="MenuMeatballs1Outlined" size={20} />
            )}
          </button>
        )}
      </div>

      {/* Value section */}
      <div className="flex items-baseline gap-2">
        <span className="text-4xl font-bold leading-none">
          {value}
        </span>
        {percentage && (
          <span className="text-lg font-medium opacity-70">
            ({percentage})
          </span>
        )}
      </div>

      {/* Trend indicator */}
      {trend && (
        <div className="flex items-center gap-1 mt-1">
          <span className={`text-xs font-medium ${trend.isPositive ? 'text-inherit' : 'text-red-400'}`}>
            {trend.value}
          </span>
          <Icon 
            name="ArrowUpwardOutlined" 
            size={12}
            className={trend.isPositive ? '' : 'rotate-180'}
          />
        </div>
      )}
    </div>
  );
}