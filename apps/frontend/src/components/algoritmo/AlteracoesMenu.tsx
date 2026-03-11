'use client';

import { Icon, type IconName } from '@/components/ui/icon';

export type AlteracaoItem = 'recursos-nivel' | 'niveis-risco' | 'alocacao-personalizada' | 'pesos-algoritmo';

const MENU_ITEMS: { id: AlteracaoItem; label: string; icon: IconName; href: string }[] = [
  { id: 'recursos-nivel', label: 'Recursos por nível', icon: 'FileMultipleSolid', href: '/settings/algorithm/recursos-nivel' },
  { id: 'niveis-risco', label: 'Níveis de risco', icon: 'PenToSquareSolid', href: '/settings/algorithm/niveis-risco' },
  { id: 'alocacao-personalizada', label: 'Alocação personalizada', icon: 'User4Solid', href: '/settings/algorithm/alocacao-personalizada' },
  { id: 'pesos-algoritmo', label: 'Pesos do algoritmo', icon: 'Bell1Solid', href: '/settings/algorithm/pesos-algoritmo' },
];

interface AlteracoesMenuProps {
  activeItem: AlteracaoItem;
  onChange?: (item: AlteracaoItem) => void;
}

export function AlteracoesMenu({ activeItem }: AlteracoesMenuProps) {
  return (
    <nav className="flex flex-col w-56 shrink-0" aria-label="Alterações do algoritmo">
      <h3 className="text-sm font-semibold text-[var(--color-light)] mb-4 px-3">
        Alterações
      </h3>
      <ul className="flex flex-col gap-1">
        {MENU_ITEMS.map((item) => {
          const isActive = activeItem === item.id;
          return (
            <li key={item.id}>
              <a
                href={item.href}
                className={`flex items-center gap-3 w-full py-3 px-4 rounded-lg transition-all duration-200 min-h-[48px] text-left border-l-4 ${isActive ? 'bg-[var(--color-dark-secondary)] text-[var(--color-green-accent)] border-[var(--color-teal)]' : 'border-transparent bg-[var(--color-dark-secondary)]/80 text-[var(--color-light)]/80 hover:bg-[var(--color-dark-secondary)] hover:text-[var(--color-light)]'}`}
                aria-current={isActive ? 'page' : undefined}
              >
                <Icon name={item.icon} size={20} aria-hidden />
                <span className="text-sm font-medium">{item.label}</span>
              </a>
            </li>
          );
        })}
      </ul>
    </nav>
  );
}
