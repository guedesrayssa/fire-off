'use client';

import type { ReactNode } from 'react';
import { Icon } from '@/components/ui/icon';

type AccumulativeWizardStepProps = {
  stepNumber: number;
  totalSteps: number;
  title: string;
  description: string;
  isActive: boolean;
  isComplete: boolean;
  isLocked: boolean;
  onEdit?: () => void;
  summary?: ReactNode;
  children?: ReactNode;
  lockedMessage?: string;
};

export function AccumulativeWizardStep({
  stepNumber,
  totalSteps,
  title,
  description,
  isActive,
  isComplete,
  isLocked,
  onEdit,
  summary,
  children,
  lockedMessage = 'Disponivel apos concluir a etapa anterior.',
}: AccumulativeWizardStepProps) {
  return (
    <section className="flex gap-4">
      <div className="flex flex-col items-center">
        <div
          className={`flex h-10 w-10 items-center justify-center rounded-full text-sm font-semibold ${
            isActive
              ? 'bg-emerald-500 text-slate-950'
              : isComplete
                ? 'border border-white/10 bg-white/5 text-white/55'
                : 'border border-white/10 bg-white/5 text-white/55'
          }`}
        >
          {stepNumber}
        </div>
        {stepNumber < totalSteps && (
          <div className="mt-3 h-full min-h-12 w-px bg-white/10" />
        )}
      </div>

      <div className="min-w-0 flex-1 pb-8">
        <div className="rounded-[15px] border border-white/10 bg-[#243247] p-5">
          <div className="flex flex-wrap items-start justify-between gap-3">
            <div>
              <h2 className="text-lg font-semibold text-white">{title}</h2>
              <p className="mt-1 text-sm text-white/60">{description}</p>
            </div>

            {isComplete && !isActive && onEdit && (
              <button
                type="button"
                onClick={onEdit}
                className="inline-flex items-center gap-2 rounded-3xl border border-white/10 px-4 py-2 text-sm font-semibold text-gray-300 transition-colors hover:border-white/20 hover:text-white"
              >
                <Icon name="PenToSquareSolid" size={14} />
                Editar
              </button>
            )}
          </div>

          {isComplete && !isActive && summary && (
            <div className="mt-5 rounded-2xl border border-white/8 bg-[#202C3F] px-4 py-4 text-sm text-white/75">
              {summary}
            </div>
          )}

          {isActive && children}

          {isLocked && (
            <div className="mt-5 rounded-2xl border border-dashed border-white/10 px-4 py-4 text-sm text-white/40">
              {lockedMessage}
            </div>
          )}
        </div>
      </div>
    </section>
  );
}
