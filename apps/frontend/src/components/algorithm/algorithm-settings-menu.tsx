'use client';

import { Icon, type IconName } from '@/components/ui/icon';

export type AlgorithmSettingsItem = 'niveis-risco' | 'pesos-algoritmo' | 'opcoes-algoritmo' | 'benchmark';

const MENU_ITEMS: { id: AlgorithmSettingsItem; label: string; icon: IconName; href: string }[] = [
  { id: 'niveis-risco', label: 'Níveis de risco', icon: 'PenToSquareSolid', href: '/settings/algorithm/niveis-risco' },
  { id: 'pesos-algoritmo', label: 'Pesos do algoritmo', icon: 'Bell1Solid', href: '/settings/algorithm/pesos-algoritmo' },
  { id: 'opcoes-algoritmo', label: 'Opções do algoritmo', icon: 'MenuMeatballs1Outlined', href: '/settings/algorithm/opcoes-algoritmo'},
  { id: 'benchmark', label: 'Benchmark', icon: 'Layers1Solid', href: '/settings/algorithm/benchmark'},
];

interface AlgorithmSettingsMenuProps {
  activeItem: AlgorithmSettingsItem;
  onChange?: (item: AlgorithmSettingsItem) => void;
}

export function AlteracoesMenu({ activeItem }: AlgorithmSettingsMenuProps) {
  return (
    <nav className="flex flex-col w-56 shrink-0" aria-label="Configurações do algoritmo">
      <h3 className="text-sm font-semibold text-[var(--color-light)] mb-4 px-3">
        Configurações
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
