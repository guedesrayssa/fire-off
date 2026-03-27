'use client';

import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { useEffect, useState } from 'react';
import { Icon } from '../icon';

const navItems = [
  { href: '/home', label: 'Início', icon: 'Home2Solid' as const },
  { href: '/resources', label: 'Recursos', icon: 'BoxArchive1Solid' as const },
  { href: '/incidents', label: 'Ocorrências', icon: 'User4Solid' as const },
  { href: '/map', label: 'Mapa', icon: 'MapMarker1Solid' as const },
  { href: '/bases', label: 'Bases', icon: 'Car6Solid' as const },
  { href: '/productive-units', label: 'Unidades', icon: 'FileMultipleSolid' as const },
  { href: '/settings/algorithm', label: 'Configurações', icon: 'Gear1Solid' as const },
];

export function Navbar() {
  const pathname = usePathname();
  const [isMounted, setIsMounted] = useState(false);

  useEffect(() => {
    setIsMounted(true);
  }, []);

  return (
    <nav className="mx-auto flex items-center gap-1 rounded-full border border-white/10 bg-[#202C3F]/90 p-1 text-white shadow-[0_10px_22px_rgba(5,10,19,0.18)] backdrop-blur-sm">
      {navItems.map((item) => {
        const isActive =
          isMounted &&
          (pathname === item.href || pathname.startsWith(item.href + '/'));

        return (
          <Link
            key={item.href}
            href={item.href}
            aria-current={isActive ? 'page' : undefined}
            className={`flex min-w-0 items-center justify-center gap-2 rounded-full px-3 py-1.5 text-[0.76rem] font-medium transition-all duration-200 sm:px-3.5 ${
              isActive
                ? 'bg-[#3AFF8F] text-[#111a24] shadow-[0_8px_16px_rgba(58,255,143,0.16)]'
                : 'text-white/72 hover:bg-white/6 hover:text-white'
            }`}
          >
            <span
              className={`flex h-6.5 w-6.5 items-center justify-center rounded-full ${
                isActive ? 'bg-[#111a24]/12 text-[#111a24]' : 'bg-white/6 text-white'
              }`}
            >
              <Icon
                name={item.icon}
                size={15}
                color={isActive ? '#111a24' : undefined}
              />
            </span>
            <span className={isActive ? 'text-[#111a24]' : ''}>
              {item.label}
            </span>
          </Link>
        );
      })}
    </nav>
  );
}
