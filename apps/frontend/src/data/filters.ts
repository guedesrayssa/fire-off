/**
 * Dados mockados de opções de filtros
 * Usado na página: /occurrences
 */

export interface FilterOption {
  id: string;
  label: string;
  value: string;
}

/**
 * Opções de locais/fazendas para filtro
 */
export const mockAvailableLocations: FilterOption[] = [
  { id: 'ALL', label: 'Todos os locais', value: '' },
  { id: '1', label: 'Fazenda Boa Vista', value: 'Fazenda Boa Vista' },
  { id: '2', label: 'Fazenda Rio Preto', value: 'Fazenda Rio Preto' },
  { id: '3', label: 'Fazenda Vale Verde', value: 'Fazenda Vale Verde' },
];

/**
 * Opções de unidades operacionais para filtro
 */
export const mockAvailableUnits: FilterOption[] = [
  { id: 'ALL', label: 'Todas as unidades', value: '' },
  { id: '1', label: 'UP 01', value: 'UP 01' },
  { id: '2', label: 'UP 02', value: 'UP 02' },
  { id: '3', label: 'UP 3', value: 'UP 3' },
];
