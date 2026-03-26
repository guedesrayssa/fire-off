'use client';

import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { useEffect, useState } from 'react';
import { Icon, type IconName } from '../icon';

interface SidebarItemProps {
  label: string;
  href: string;
  icon?: IconName;
  isSubItem?: boolean;
}

export function SidebarItem({ label, href, icon, isSubItem }: SidebarItemProps) {
  const pathname = usePathname();
  const [isMounted, setIsMounted] = useState(false);

  useEffect(() => {
    setIsMounted(true);
  }, []);

  const isActive =
    isMounted && (pathname === href || pathname.startsWith(href + '/'));

  return (
    <Link
      href={href}
      className={`flex items-center gap-3 py-2.5 px-3 rounded-lg transition-colors ${
        isActive
          ? 'bg-[#007f74] text-white'
          : 'text-gray-300 hover:text-white hover:bg-[#121824]'
      } ${isSubItem ? 'text-sm' : ''}`}
    >
      {icon && <Icon name={icon} size={20} />}
      <span className={isSubItem ? 'text-sm' : 'text-sm'}>{label}</span>
    </Link>
  );
}
