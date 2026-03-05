'use client';

import { useState } from 'react';
import { type IconName } from '../icon';
import { SidebarItem } from './sidebar-item';
import { Icon } from '../icon';

const navItems: { label: string; href: string; icon: IconName }[] = [
  { label: 'Início', href: '/home', icon: 'Home2Solid' },
  { label: 'Recursos', href: '/resources', icon: 'BoxArchive1Solid' },
  { label: 'Ocorrências', href: '/occurrences', icon: 'User4Solid' },
  { label: 'Mapa', href: '/map', icon: 'MapMarker1Solid' },
  { label: 'Atualizações', href: '/updates', icon: 'FileMultipleSolid' },
];

const settingsItems = [
  { label: 'Conta', href: '/settings/account' },
  { label: 'Segurança', href: '/settings/security' },
  { label: 'Algoritmo', href: '/settings/algorithm' },
];

export function Sidebar() {
  const [isSettingsOpen, setIsSettingsOpen] = useState(false);

  return (
    <aside className="flex h-full flex-col gap-6 bg-[#1a2332] p-6 text-gray-300 w-72 shadow-[0_8px_28px_0_rgba(1,5,17,0.30)]">
      {/* Logo */}
      <div className="flex items-center justify-between">
        <div className="flex items-center gap-2">
          <div className="relative w-10 h-10">
            <div className="absolute inset-0 rounded-full bg-linear-to-br from-emerald-500 to-teal-500 flex items-center justify-center">
              <span className="text-white text-xl font-bold">🌲</span>
            </div>
          </div>
          <h1 className="text-white text-2xl font-bold">
            Fire<span className="text-emerald-500">Off</span>
          </h1>
        </div>
        <button className="text-gray-400 hover:text-white">
          <Icon name="MenuHamburger1Outlined" size={24} />
        </button>
      </div>

      {/* Search */}
      <div className="relative">
        <div className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-300">
          <Icon name="Search1Outlined" size={20} />
        </div>
        <input
          type="text"
          placeholder="Buscar"
          className="w-full bg-[#202C3F] border border-gray-700/50 rounded-3xl py-2.5 pl-10 pr-4 text-sm text-gray-300 placeholder-gray-300 focus:outline-none focus:border-emerald-500/50 focus:ring-1 focus:ring-emerald-500/50"
        />
      </div>

      {/* Navigation */}
      <nav className="flex flex-col gap-1 flex-1">
        {navItems.map((item) => (
          <SidebarItem key={item.href} {...item} />
        ))}

        {/* Settings Section */}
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
              className={isSettingsOpen ? "text-gray-300" : "text-gray-300 -rotate-90"}
            />
          </button>
          
          {isSettingsOpen && (
            <div className="ml-9 mt-1 flex flex-col gap-1">
              {settingsItems.map((item) => (
                <SidebarItem 
                  key={item.href} 
                  {...item} 
                  isSubItem 
                />
              ))}
            </div>
          )}
        </div>
      </nav>

      {/* User Profile */}
      <div className="border-t border-gray-700/50 pt-4">
        <button className="flex items-center justify-between w-full text-gray-300 hover:text-white py-2 px-3 rounded-lg hover:bg-[#0f1419] transition-colors">
          <div className="flex items-center gap-3">
            <div className="w-10 h-10 rounded-full bg-linear-to-br from-pink-500 to-orange-400 flex items-center justify-center text-white text-sm font-semibold">
              BM
            </div>
            <div className="text-left">
              <div className="text-sm font-medium text-white">Bruna Mayer</div>
              <div className="text-xs text-gray-400">Configurar Conta</div>
            </div>
          </div>
          <Icon name="ChevronDownOutlined" size={16} className="-rotate-90" />
        </button>
      </div>
    </aside>
  );
}
