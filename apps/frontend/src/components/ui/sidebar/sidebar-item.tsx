'use client';

import Link from 'next/link';
import { Icon, IconName } from '../icon/icon';
import { usePathname } from 'next/navigation';

interface SidebarProps {
  label: string;
  icon?: IconName;
  href: string;
  isSubItem?: boolean;
}

export function SidebarItem({ icon, label, href, isSubItem = false }: SidebarProps) {
  const pathname = usePathname();
  const isActive = pathname.startsWith(href);

  return (
    <Link
      href={href}
      className={`flex items-center justify-between py-2.5 px-3 rounded-lg text-sm transition-colors ${
        isActive
          ? 'text-emerald-400 font-medium'
          : 'text-gray-300 hover:text-white hover:bg-[#0f1419]'
      } ${isSubItem ? 'pl-0' : ''}`}
    >
      <div className="flex items-center gap-3">
        {icon && <Icon name={icon} size={20} aria-hidden />}
        <span>{label}</span>
      </div>
      {!isSubItem && (
        <Icon name="ChevronDownOutlined" size={16} className="text-gray-500 -rotate-90" />
      )}
    </Link>
  );
}
