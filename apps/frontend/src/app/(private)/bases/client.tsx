'use client';

import { useEffect, useState } from 'react';
import Link from 'next/link';
import { Icon } from '@/components/ui/icon';
import { baseStationService } from '@/services/base-station.service';
import { BaseStationResponseDTO } from '@/types/base-station';

function formatDate(dateString: string) {
  return new Date(dateString).toLocaleDateString('pt-BR', {
    day: '2-digit',
    month: '2-digit',
    year: 'numeric',
  });
}

function formatCoordinate(value: number) {
  return value.toFixed(6);
}

export default function BasesClient() {
  const [bases, setBases] = useState<BaseStationResponseDTO[]>([]);
  const [loading, setLoading] = useState(true);

  async function loadBases() {
    try {
      const data = await baseStationService.findAll();
      setBases(data);
    } catch (error) {
      console.error('Erro ao carregar bases:', error);
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadBases();
  }, []);

  async function handleDelete(id: string) {
    if (!confirm('Tem certeza que deseja excluir esta base?')) return;

    try {
      await baseStationService.delete(id);
      await loadBases();
    } catch (error) {
      console.error('Erro ao excluir base:', error);
    }
  }

  if (loading) {
    return (
      <div className="flex-1 flex items-center justify-center text-gray-400">
        Carregando...
      </div>
    );
  }

  return (
    <main className="mx-auto w-full max-w-6xl px-6 py-8">
      <div className="mb-6 flex flex-wrap items-center justify-between gap-4">
        <h1 className="text-4xl font-semibold tracking-tight text-white">
          Bases
        </h1>

        <Link
          href="/bases/new"
          className="rounded-lg bg-emerald-500 px-5 py-3 text-sm font-semibold text-slate-950 transition-colors hover:bg-emerald-400"
        >
          Nova Base
        </Link>
      </div>

      <section className="mt-6 rounded-[15px] border border-white/50 bg-[#2A3B54] p-6 shadow-[0_4px_4px_0_rgba(0,0,0,0.25)]">
        <div className="overflow-x-auto">
          <div className="min-w-[700px]">
            <div className="grid grid-cols-[1fr_180px_180px_140px_80px] gap-4 px-2 text-xl text-white/70">
              <div>Nome</div>
              <div>Latitude</div>
              <div>Longitude</div>
              <div>Criado em</div>
              <div className="text-right">Ações</div>
            </div>

            <div className="mt-4 flex flex-col gap-3">
              {bases.map((base) => (
                <div
                  key={base.id}
                  className="grid grid-cols-[1fr_180px_180px_140px_80px] items-center gap-4 rounded-[15px] border border-white/5 px-2 py-3 text-white"
                >
                  <div className="font-semibold tracking-tight">
                    {base.name}
                  </div>
                  <div>{formatCoordinate(base.latitude)}</div>
                  <div>{formatCoordinate(base.longitude)}</div>
                  <div>{formatDate(base.createdAt)}</div>
                  <div className="flex justify-end">
                    <button
                      type="button"
                      onClick={() => handleDelete(base.id)}
                      className="flex h-10 w-10 items-center justify-center rounded-full border border-red-500/30 bg-red-500/10 text-red-400 transition-colors hover:border-red-500/50 hover:bg-red-500/20"
                      title="Excluir"
                    >
                      <Icon name="MinusOutlined" size={16} />
                    </button>
                  </div>
                </div>
              ))}

              {bases.length === 0 && (
                <div className="rounded-2xl border border-white/30 px-4 py-6 text-base text-white opacity-70">
                  Nenhuma base cadastrada.
                </div>
              )}
            </div>
          </div>
        </div>
      </section>
    </main>
  );
}
