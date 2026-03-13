import React from 'react';

export type RecursosConfig = {
  aviao: number;
  helicoptero: number;
  caminhao_pipa: number;
  veiculo_4x2: number;
  veiculo_multiuso: number;
  veiculo_4x4: number;
};
export type RecursoKey = keyof RecursosConfig;

export function NivelRiscoCard({
  nivel,
  descricao,
  recursos,
  onRecursoChange
}: {
  nivel: number;
  descricao: string;
  recursos: RecursosConfig;
  onRecursoChange: (key: RecursoKey, value: number) => void;
}) {
  return <div className="p-4 border border-gray-700 bg-gray-800 rounded-lg">Card for nivel {nivel}: {descricao}</div>;
}
