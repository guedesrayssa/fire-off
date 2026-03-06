'use client';

import { useState } from 'react';

export function ViewToggle() {
  const [view, setView] = useState<'quadro' | 'lista'>('quadro');

  return (
    <div className="bg-[#202C3F] py-1 px-2 rounded-[10px] flex items-center gap-2">
      <button
        onClick={() => setView('quadro')}
        className={`px-3 py-2.5 rounded-[10px] text-sm cursor-pointer font-medium transition-colors ${
          view === 'quadro'
            ? 'bg-[#32445E] text-[#F7F7F7]'
            : 'text-[#9BA1AA] hover:text-[#F7F7F7] bg-transparent border-0'
        }`}
      >
        Quadro
      </button>
      <button
        onClick={() => setView('lista')}
        className={`px-3 py-2.5 rounded-[10px] text-sm cursor-pointer font-medium transition-colors ${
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
