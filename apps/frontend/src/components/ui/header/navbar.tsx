'use client';

import Link from 'next/link';
import { usePathname } from 'next/navigation';
import { Icon } from '../icon';

const navItems = [
  { href: '/home', label: 'Início', icon: 'Home2Solid' as const },
  { href: '/resources', label: 'Recursos', icon: 'BoxArchive1Solid' as const },
  { href: '/incidents', label: 'Ocorrências', icon: 'User4Solid' as const },
  { href: '/map', label: 'Mapa', icon: 'MapMarker1Solid' as const },
];

export function Navbar() {
  const pathname = usePathname();

  return (
    <nav className="flex items-center bg-white text-black rounded-3xl overflow-hidden">
      {navItems.map((item) => {
        const isActive = pathname === item.href;

        return (
          <Link
            key={item.href}
            href={item.href}
            className={`flex items-center justify-center gap-2 px-4 py-2 rounded-3xl transition-colors ${
              isActive
                ? 'bg-[#3AFF8F] hover:bg-[#3AFF8F]'
                : 'hover:bg-[#3AFF8F77]'
            }`}
          >
            <Icon name={item.icon} size={20} className="lg:hidden" />
            <span
              className={`hidden lg:inline ${isActive ? 'font-bold' : 'font-medium'}`}
            >
              {item.label}
            </span>
          </Link>
        );
      })}
    </nav>
  );
}
