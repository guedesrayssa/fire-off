"use client";

import { Icon } from "@/components/ui/icon";

export default function AccountLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <div className="flex flex-col min-h-0">
      <header className="flex items-center justify-between gap-4 py-4 px-6 border-b border-[var(--color-dark-secondary)] shrink-0">
        <h2 className="text-lg font-semibold text-[var(--color-light)]">
          Conta
        </h2>
        <div className="relative w-64">
          <div className="absolute left-3 top-1/2 -translate-y-1/2 text-[var(--color-gray)]">
            <Icon name="Search1Outlined" size={18} />
          </div>          
        </div>
      </header>

      <main className="flex-1 overflow-y-auto scrollbar-custom p-6">
        {children}
      </main>
    </div>
  );
}
