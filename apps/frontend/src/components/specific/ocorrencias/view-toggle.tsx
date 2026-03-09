'use client';

import { useRouter, useSearchParams } from 'next/navigation';

export function ViewToggle() {
  const router = useRouter();
  const searchParams = useSearchParams();
  const view = searchParams.get('view') || 'quadro';

  const setView = (newView: 'quadro' | 'lista') => {
    const params = new URLSearchParams(searchParams.toString());
    params.set('view', newView);
    router.push(`?${params.toString()}`);
  };

  return (
    <div className="bg-[#202C3F] py-1.5 px-2.5 rounded-[14px] flex items-center gap-2">
      <button
        onClick={() => setView('quadro')}
        className={`px-4 py-3 rounded-[12px] text-base cursor-pointer font-bold transition-colors ${
          view === 'quadro'
            ? 'bg-[#32445E] text-[#F7F7F7]'
            : 'text-[#9BA1AA] hover:text-[#F7F7F7] bg-transparent border-0'
        }`}
      >
        Quadro
      </button>
      <button
        onClick={() => setView('lista')}
        className={`px-4 py-3 rounded-[12px] text-base cursor-pointer font-bold transition-colors ${
          view === 'lista'
            ? 'bg-[#32445E] text-[#F7F7F7]'
            : 'text-[#9BA1AA] hover:text-[#F7F7F7] bg-transparent border-0'
        }`}
      >
        Lista
      </button>
    </div>
  );
}
