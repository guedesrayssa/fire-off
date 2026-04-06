'use client';

import { useState, useEffect } from 'react';
import { type IconName } from '../icon';
import { SidebarItem } from './sidebar-item';
import { Icon } from '../icon';
import Image from 'next/image';
import { useSidebar } from '@/contexts/sidebar-context';
import { getMe, type User } from '@/services/auth';
import Link from 'next/link';

const navItems: { label: string; href: string; icon: IconName }[] = [
  { label: 'Início', href: '/home', icon: 'Home2Solid' },
  { label: 'Recursos', href: '/resources', icon: 'BoxArchive1Solid' },
  { label: 'Ocorrências', href: '/incidents', icon: 'User4Solid' },
  { label: 'Mapa', href: '/map', icon: 'MapMarker1Solid' },
  { label: 'Bases', href: '/bases', icon: 'Car6Solid' },
  { label: 'Unidades', href: '/productive-units', icon: 'FileMultipleSolid' },
];

const settingsItems = [
  { label: 'Conta', href: '/settings/account' },
  { label: 'Algoritmo', href: '/settings/algorithm' },
];

export function Sidebar() {
  const [isSettingsOpen, setIsSettingsOpen] = useState(false);
  const { close } = useSidebar();
  const [user, setUser] = useState<User | null>(null);

  useEffect(() => {
    getMe()
      .then(setUser)
      .catch((err) => console.error('Erro ao buscar usuário:', err));
  }, []);

  const getInitials = (name: string) => {
    const parts = name.trim().split(/\s+/);
    if (parts.length >= 2) {
      return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase();
    }
    return parts[0].substring(0, 2).toUpperCase();
  };

  const initials = user?.name ? getInitials(user.name) : '...';

  return (
    <aside className="flex h-full flex-col gap-6 bg-[#1a2332] p-6 text-gray-300 w-72 shadow-[0_8px_28px_0_rgba(1,5,17,0.30)]">
      <div className="flex items-center justify-between">
        <Link href="/home">
          <Image
            src="/logo.svg"
            alt="logo"
            width={100}
            height={46}
            loading="eager"
            className="cursor-pointer transition-opacity hover:opacity-80"
          />
        </Link>
        <button
          onClick={close}
          className="flex h-9 w-9 items-center justify-center rounded-full border border-white/10 bg-white/5 text-gray-400 transition-all duration-200 hover:border-white/20 hover:bg-white/10 hover:text-white"
          aria-label="Fechar menu"
          type="button"
        >
          <Icon name="OutdentOutlined" size={18} />
        </button>
      </div>

      <nav className="flex flex-col gap-1 flex-1">
        {navItems.map((item) => (
          <SidebarItem key={item.href} {...item} />
        ))}

        <div className="mt-2">
          <button
            onClick={() => setIsSettingsOpen(!isSettingsOpen)}
            className="flex items-center justify-between w-full text-gray-300 hover:text-white py-2.5 px-3 rounded-lg hover:bg-[#121824] transition-colors"
          >
            <div className="flex items-center gap-3">
              <Icon name="Gear1Solid" size={20} />
              <span className="text-sm">Configurações</span>
            </div>
            <Icon
              name="ChevronDownOutlined"
              size={16}
              className={
                isSettingsOpen ? 'text-gray-300' : 'text-gray-300 -rotate-90'
              }
            />
          </button>

          {isSettingsOpen && (
            <div className="ml-9 mt-1 flex flex-col gap-1">
              {settingsItems.map((item) => (
                <SidebarItem key={item.href} {...item} isSubItem />
              ))}
            </div>
          )}
        </div>
      </nav>

      <div className="flex flex-col gap-2 border-t border-gray-700/50 pt-4">
        <button
          type="button"
          onClick={() => {
            if (window.confirm('Tem certeza que deseja sair?')) {
              import('@/services/auth').then(({ handleUnauthorized }) => {
                handleUnauthorized();
              });
            }
          }}
          className="flex items-center justify-between w-full text-red-400 hover:text-red-300 py-2 px-3 rounded-lg hover:bg-red-500/10 transition-colors"
        >
          <div className="flex items-center gap-3 px-1">
            <Icon name="OutdentOutlined" size={18} />
            <span className="text-sm font-medium">Sair da conta</span>
          </div>
        </button>
        <Link
          href="/settings/account"
          className="flex items-center justify-between w-full text-gray-300 hover:text-white py-2 px-3 rounded-lg hover:bg-[#0f1419] transition-colors"
        >
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-full bg-linear-to-br from-pink-500 to-orange-400 flex items-center justify-center text-white text-sm font-semibold">
              {initials}
            </div>
            <div className="text-left">
              <div className="text-sm font-medium text-white">
                {user?.name || 'Carregando...'}
              </div>
              <div className="text-xs text-gray-400">Configurar Conta</div>
            </div>
          </div>
          <Icon name="ChevronDownOutlined" size={16} className="-rotate-90" />
        </Link>
      </div>
    </aside>
  );
}
