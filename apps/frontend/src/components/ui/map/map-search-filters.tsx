import { SearchAutocomplete } from '@/components/ui/search-autocomplete';
import { FilterInput } from '@/components/ui/filter-input';

export function MapSearchFilters() {
  return (
    <div className="rounded-2xl flex-1 shrink-0">
      <div className="flex items-center gap-4 flex-wrap">
        <SearchAutocomplete
          bgColor="bg-dark-secondary"
          borderRadius="rounded-2xl"
        />

        <FilterInput
          type="select"
          options={['Todos os locais', 'São Paulo', 'Rio de Janeiro', 'Minas Gerais']}
          value="Todos os locais"
          bgColor="bg-dark-secondary"
        />

        <FilterInput
          type="select"
          options={['Todos os locais', 'Norte', 'Sul', 'Leste', 'Oeste']}
          value="Todos os locais"
          bgColor="bg-dark-secondary"
        />

        <FilterInput
          type="date"
          value="Janeiro 2026"
          bgColor="bg-dark-secondary"
        />
      </div>
    </div>
  );
}
