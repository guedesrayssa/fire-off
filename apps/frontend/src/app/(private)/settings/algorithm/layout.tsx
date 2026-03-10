'use client';

import { usePathname } from 'next/navigation';
import { AlteracoesMenu, type AlteracaoItem } from '@/components/algoritmo/AlteracoesMenu';
import { Icon } from '@/components/ui/icon';

function getActiveItem(pathname: string): AlteracaoItem {
  if (pathname.includes('/niveis-risco')) return 'niveis-risco';
  if (pathname.includes('/recursos-nivel')) return 'recursos-nivel';
  if (pathname.includes('/alocacao-personalizada')) return 'alocacao-personalizada';
  if (pathname.includes('/pesos-algoritmo')) return 'pesos-algoritmo';
  return 'niveis-risco';
}

export default function AlgorithmLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  const pathname = usePathname();
  const activeItem = getActiveItem(pathname);

  return (
    <div className="flex flex-col min-h-0">
      <header className="flex items-center justify-between gap-4 py-4 px-6 border-b border-[var(--color-dark-secondary)] shrink-0">
        <h2 className="text-lg font-semibold text-[var(--color-light)]">
          Algoritmo
        </h2>
        <div className="relative w-64">
          <div className="absolute left-3 top-1/2 -translate-y-1/2 text-[var(--color-gray)]">
            <Icon name="Search1Outlined" size={18} />
          </div>
          <input
            type="search"
            placeholder="Pesquisar"
            className="w-full bg-[var(--color-dark-secondary)] border border-[var(--color-dark-secondary)] rounded-lg py-2 pl-9 pr-4 text-sm text-[var(--color-light)] placeholder-[var(--color-gray)] focus:outline-none focus:ring-2 focus:ring-[var(--color-teal)]"
            aria-label="Pesquisar"
          />
        </div>
      </header>

      <div className="flex flex-1 min-h-0 overflow-hidden">
        <aside className="flex flex-col py-6 px-4 border-r border-[var(--color-dark-secondary)] shrink-0">
          <AlteracoesMenu activeItem={activeItem} />
        </aside>

        <main className="flex-1 overflow-y-auto scrollbar-custom p-6">
          {children}
        </main>
      </div>
    </div>
  );
}
