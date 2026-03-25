import { FilterInput } from '@/components/ui/filter-input';

export function MapSearchFilters() {
  return (
    <div className="w-full">
      <div className="flex justify-start xl:justify-end">
        <FilterInput
          type="select"
          options={['Todas as regiões', 'Norte', 'Sul', 'Leste', 'Oeste']}
          value="Todas as regiões"
          bgColor="bg-dark-secondary"
          className="min-w-[11rem] text-[0.82rem]"
          borderRadius="rounded-full"
        />
      </div>
    </div>
  );
}
