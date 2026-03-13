'use client';

import { usePathname } from 'next/navigation';
import { Header } from '@/components/ui/header/header';
import { Sidebar } from '@/components/ui/sidebar';
import { SidebarProvider, useSidebar } from '@/contexts/sidebar-context';

export default function PrivateLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <SidebarProvider>
      <div className="w-dvw h-dvh overflow-hidden text-foreground">
        <MainRoutesLayout>{children}</MainRoutesLayout>
      </div>
    </SidebarProvider>
  );
}

function MainRoutesLayout({ children }: { children: React.ReactNode }) {
  const { isOpen, close } = useSidebar();
  const pathname = usePathname();
  const isSettingsAlgorithm = pathname?.includes('/settings/algorithm');

  return (
    <div className={`flex h-full overflow-hidden ${isOpen ? 'lg:gap-8' : ''}`}>
      {/* Desktop Sidebar - com animação de slide */}
      <div
        className={`hidden lg:block transition-all duration-300 ease-in-out relative z-30 ${
          isOpen ? 'w-64' : 'w-0'
        }`}
      >
        <div className={`w-64 h-full ${isOpen ? '' : 'invisible'}`}>
          <Sidebar />
        </div>
      </div>

      {/* Mobile Sidebar - com overlay e animação */}
      {isOpen && (
        <>
          <div
            className="fixed inset-0 bg-black/50 z-40 lg:hidden animate-in fade-in duration-300"
            onClick={close}
          />
          <div className="fixed left-0 top-0 h-full z-50 lg:hidden animate-in slide-in-from-left duration-300">
            <Sidebar />
          </div>
        </>
      )}

      <div
        id="main-scroll-container"
        className="flex-1 overflow-y-auto scrollbar-custom transition-all duration-300 relative z-10"
      >
        {!isSettingsAlgorithm && <Header />}
        {children}
      </div>
    </div>
  );
}
