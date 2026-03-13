'use client';

export type RecursoKey =
  | 'aviao'
  | 'helicoptero'
  | 'caminhao_pipa'
  | 'veiculo_4x2'
  | 'veiculo_multiuso'
  | 'veiculo_4x4';

export type RecursosConfig = Record<RecursoKey, number>;

type NivelRiscoCardProps = {
  nivel: number;
  descricao: string;
  recursos: RecursosConfig;
  onRecursoChange: (key: RecursoKey, value: number) => void;
};

const recursoLabels: Record<RecursoKey, string> = {
  aviao: 'Aviao',
  helicoptero: 'Helicoptero',
  caminhao_pipa: 'Caminhao-pipa',
  veiculo_4x2: 'Veiculo 4x2',
  veiculo_multiuso: 'Veiculo multiuso',
  veiculo_4x4: 'Veiculo 4x4',
};

const recursosOrder: RecursoKey[] = [
  'aviao',
  'helicoptero',
  'caminhao_pipa',
  'veiculo_4x2',
  'veiculo_multiuso',
  'veiculo_4x4',
];

export function NivelRiscoCard({
  nivel,
  descricao,
  recursos,
  onRecursoChange,
}: NivelRiscoCardProps) {
  return (
    <article className="rounded-xl border border-dark-secondary bg-dark-primary/40 p-5">
      <header className="mb-4">
        <h2 className="text-lg font-semibold text-light">Nivel {nivel}</h2>
        <p className="text-sm text-gray">{descricao}</p>
      </header>

      <div className="grid gap-3 md:grid-cols-2 lg:grid-cols-3">
        {recursosOrder.map((key) => (
          <label key={key} className="flex flex-col gap-2">
            <span className="text-sm text-gray">{recursoLabels[key]}</span>
            <input
              type="number"
              min={0}
              value={recursos[key]}
              onChange={(event) =>
                onRecursoChange(key, Number(event.target.value || 0))
              }
              className="h-10 rounded-md border border-dark-secondary bg-background px-3 text-light outline-none focus:border-teal"
            />
          </label>
        ))}
      </div>
    </article>
  );
}
