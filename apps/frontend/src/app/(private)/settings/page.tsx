import type { Metadata } from 'next';
import { WorkInProgress } from '@/components/ui/work-in-progress';

export const metadata: Metadata = {
  title: 'Configurações',
};

export default function SettingsPage() {
  return (
    <main className="flex-1 w-full bg-background flex flex-col h-full overflow-y-auto">
      <WorkInProgress />
    </main>
  );
}
