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
  const isPrimary = variant === 'primary';
  const containerStyles = isPrimary
    ? 'bg-[#14d3ad] text-[#16202C] border border-[#3AFF8F]/28 shadow-[0_12px_24px_rgba(0,217,163,0.1)]'
    : 'bg-[#202C3F] text-white border border-white/8 shadow-[0_12px_24px_rgba(5,10,19,0.14)]';

  return (
    <div
      className={`${containerStyles} dashboard-panel-hover relative flex min-h-[126px] flex-col justify-between gap-4 overflow-hidden rounded-[1.2rem] p-3.5 sm:p-4`}
    >
      <div className="pointer-events-none absolute right-0 top-0 h-16 w-16 rounded-full bg-white/6 blur-3xl" />

      <div className="relative flex items-start justify-between gap-3">
        <div className="flex min-w-0 items-start gap-2.5">
          {icon && (
            <div
              className={`flex h-8 w-8 shrink-0 items-center justify-center rounded-xl ${
                isPrimary ? 'bg-black/8 text-[#16202C]' : 'bg-white/6 text-[#3AFF8F]'
              }`}
            >
              {icon}
            </div>
          )}

          <div className="min-w-0">
            <span
              className={`block text-[0.8rem] font-medium leading-5 ${
                isPrimary ? 'text-[#16202C]/92' : 'text-white/80'
              }`}
            >
              {title}
            </span>
          </div>
        </div>

      </div>

      <div className="relative flex items-end justify-between gap-3">
        <div className="flex min-w-0 flex-col gap-2">
          <div className="flex items-baseline gap-1.5">
            <span className="text-[1.8rem] font-bold leading-none tracking-[-0.05em] sm:text-[2rem]">
              {value}
            </span>
            {percentage && (
              <span
                className={`text-[0.72rem] font-semibold ${
                  isPrimary ? 'text-[#16202C]/68' : 'text-white/52'
                }`}
              >
                {percentage}%
              </span>
            )}
          </div>

          {trend ? (
            <div
              className={`inline-flex w-fit items-center gap-1.5 rounded-full px-2.5 py-1 text-[0.64rem] font-semibold ${
                trend.isPositive
                  ? isPrimary
                    ? 'bg-black/10 text-[#16202C]'
                    : 'bg-[#3AFF8F]/10 text-[#3AFF8F]'
                  : 'bg-red-500/10 text-red-300'
              }`}
            >
              <Icon
                name="ArrowUpwardOutlined"
                size={10}
                className={trend.isPositive ? '' : 'rotate-180'}
              />
              <span>{trend.value}</span>
            </div>
          ) : null}
        </div>

        {percentage && (
          <div
            className={`hidden rounded-xl px-2.5 py-1.5 text-right text-[0.64rem] font-semibold xl:block ${
              isPrimary ? 'bg-black/8 text-[#16202C]/72' : 'bg-white/6 text-white/62'
            }`}
          >
            Capacidade
          </div>
        )}
      </div>
    </div>
  );
}
