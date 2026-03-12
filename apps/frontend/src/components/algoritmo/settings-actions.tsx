'use client';

import { Icon } from '@/components/ui/icon';

interface SettingsActionsProps {
  onRestore: () => void;
  onSave: () => void;
  isSaving?: boolean;
}

export function SettingsActions({
  onRestore,
  onSave,
  isSaving = false,
}: SettingsActionsProps) {
  return (
    <div className="flex flex-wrap gap-4 pt-2 justify-end">
      <button
        type="button"
        onClick={onRestore}
        className="flex items-center gap-2 px-5 py-3 rounded-lg text-sm font-medium min-h-[44px] bg-[var(--color-dark-secondary)] text-[var(--color-light)] hover:bg-[var(--color-dark-secondary)]/80 transition-colors duration-200 border border-[var(--color-gray)]"
      >
        <Icon name="Gear1Solid" size={18} aria-hidden />
        Restaurar padrão
      </button>
      <button
        type="button"
        onClick={onSave}
        disabled={isSaving}
        className="flex items-center gap-2 px-5 py-3 rounded-lg text-sm font-medium min-h-[44px] bg-[var(--color-green-accent)] text-[var(--color-dark-primary)] hover:bg-[var(--color-green-accent)]/90 disabled:opacity-70 disabled:cursor-not-allowed transition-colors duration-200"
      >
        <Icon name="BoxArchive1Solid" size={18} aria-hidden />
        {isSaving ? 'Salvando...' : 'Salvar configuração'}
      </button>
    </div>
  );
}
