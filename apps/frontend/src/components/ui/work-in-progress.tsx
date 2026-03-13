import { Icon } from '@/components/ui/icon';

export function WorkInProgress() {
  return (
    <div className="flex flex-col items-center justify-center flex-1 h-full w-full p-8 text-center min-h-[70vh] animate-in fade-in duration-500">
      <div className="bg-[#202C3F] p-6 rounded-3xl mb-8 shadow-2xl border border-gray-700/50 flex items-center justify-center relative overflow-hidden group">
        <div className="absolute inset-0 bg-linear-to-tr from-emerald-500/10 to-transparent opacity-0 group-hover:opacity-100 transition-opacity duration-300"></div>
        <div className="text-emerald-400 opacity-90 transition-transform duration-700 group-hover:rotate-180">
          <Icon name="Gear1Outlined" size={64} />
        </div>
      </div>
      <h2 className="text-3xl font-bold text-white mb-4 tracking-tight">
        Em Construção
      </h2>
      <p className="text-gray-400 text-lg max-w-md mx-auto leading-relaxed">
        Esta página ainda está em desenvolvimento, volte mais tarde :)
      </p>
    </div>
  );
}
