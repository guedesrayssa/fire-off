"use client";

import { usePathname } from "next/navigation";
import {
  AlteracoesMenu,
  type AlgorithmSettingsItem,
} from "@/components/algorithm";
import { Icon } from "@/components/ui/icon";

function getActiveItem(pathname: string): AlgorithmSettingsItem {
  if (pathname.includes("/niveis-risco")) return "niveis-risco";
  if (pathname.includes("/pesos-algoritmo")) return "pesos-algoritmo";
  if (pathname.includes("/opcoes-algoritmo")) return "opcoes-algoritmo";
  if (pathname.includes("/benchmark")) return "benchmark";
  return "pesos-algoritmo";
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