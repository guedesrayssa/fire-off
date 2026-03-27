'use client';

export default function AccountLayout({
  children,
}: {
  children: React.ReactNode;
}) {
  return (
    <div className="flex flex-col min-h-0">
      <header className="flex items-center justify-between gap-4 py-4 px-6 border-b border-dark-secondary shrink-0">
        <div className="max-w-4xl mx-auto w-full flex items-center justify-between">
          <h2 className="text-lg font-semibold text-light">Conta</h2>
        </div>
      </header>

      <main className="flex-1 overflow-y-auto scrollbar-custom p-6">
        {children}
      </main>
    </div>
  );
}
