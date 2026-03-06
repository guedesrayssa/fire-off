import { ViewToggle } from '../../../components/specific/ocorrencias/view-toggle';
import { Icon } from '@/components/ui/icon';

export default function Ocorrencias() {
  return (
    <main className="flex-1 p-8 h-full flex flex-col gap-8 bg-background">
      {/*TOP */}
      <div className="flex justify-between items-center w-full">
        <h1 className="text-white text-3xl font-bold tracking-tight">
          Ocorrências
        </h1>
        <ViewToggle />
      </div>

      {/* MIDDLE*/}
      <div className="flex items-center gap-6 w-full">
        {/* Navbar */}
        <div className="relative w-full max-w-md">
          <div className="absolute left-3 top-1/2 -translate-y-1/2 text-gray-300">
            <Icon name="Search1Outlined" size={20} />
          </div>
          <input
            type="text"
            placeholder="Buscar"
            className="w-full bg-[#202C3F] border border-gray-700/50 rounded-3xl py-2.5 pl-10 pr-4 text-sm text-gray-300 placeholder-gray-300 focus:outline-none focus:border-emerald-500/50 focus:ring-1 focus:ring-emerald-500/50"
          />
        </div>

        {/* Filtros */}
        <div className="flex items-center gap-4">
          <button className="bg-[#202C3F] border border-gray-700/50 rounded-3xl py-2.5 px-4 text-sm text-gray-300 placeholder-gray-300 focus:outline-none focus:border-emerald-500/50 focus:ring-1 focus:ring-emerald-500/50">
            Filtros
          </button>
        </div>
      </div>

      {/* BUTTON */}
      <div className="flex-1 w-full bg-[#1a2332] border border-gray-700/50 rounded-xl p-6">
        <p className="text-gray-400">
          Aqui entrará o seu conteúdo sendo exibido como Lista ou Quadro!
        </p>
      </div>
    </main>
  );
}
