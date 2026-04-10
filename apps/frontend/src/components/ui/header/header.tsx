'use client';

import Link from 'next/link';
import { Icon } from '../icon';
import { Navbar } from './navbar';
import { useSidebar } from '@/contexts/sidebar-context';

export function Header() {
  const { isOpen, toggle } = useSidebar();

  if (isOpen) {
    return null;
  }

  return (
    <header className="sticky top-0 z-30 px-4 pt-4 sm:px-6 lg:px-8">
      <div className="dashboard-panel grid grid-cols-[2.75rem_minmax(0,1fr)_auto] items-center gap-3 px-3 py-2.5 shadow-[0_18px_38px_rgba(5,10,19,0.16)] backdrop-blur-sm">
        <button
          onClick={toggle}
          className="flex h-11 w-11 items-center justify-center rounded-full border border-white/8 bg-white/4 text-gray-300 transition-all duration-200 hover:border-[#3AFF8F]/30 hover:bg-white/8 hover:text-white"
          aria-label="Abrir menu"
          type="button"
        >
          <Icon name="MenuHamburger1Outlined" size={20} />
        </button>

        <div className="flex justify-center">
          <Navbar />
        </div>

        <div className="flex items-center gap-2 justify-self-end">
          <Link
            href="/incidents/new"
            className="flex h-11 w-11 items-center justify-center rounded-full bg-[#2ED87A] text-[#111a24] transition-all duration-200 hover:-translate-y-0.5 hover:bg-[#3AFF8F]"
            aria-label="Criar ocorrência"
          >
            <Icon name="PlusOutlined" size={20} />
          </Link>

          <Link
            href="/settings/account"
            className="flex h-11 w-11 items-center justify-center rounded-full border border-white/8 bg-[#202C3F] text-white transition-all duration-200 hover:-translate-y-0.5 hover:border-[#3AFF8F]/25 hover:bg-[#26344b]"
            aria-label="Abrir configurações da conta"
          >
            <Icon name="User4Outlined" size={20} />
          </Link>
        </div>
      </div>
    </header>
  );
}
