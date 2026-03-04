import { ToggleGroup, ToggleGroupItem } from '@/components/ui/toggle-group';

export default function Ocorrencias() {
  return (
    <div className="min-h-screen bg-background p-8">
      <div className="flex justify-between items-center w-full">
        <h1 className="text-white text-3xl font-bold tracking-tight">
          Ocorrências
        </h1>

        <ToggleGroup
          defaultValue={['quadro']}
          spacing={2}
          className="bg-[#202C3F] py-1 px-2 rounded-[10px]! flex items-center"
        >
          <ToggleGroupItem
            value="quadro"
            className="px-3 py-2.5 rounded-[10px]! text-sm cursor-pointer font-medium transition-colors data-pressed:bg-[#32445E] data-pressed:text-[#F7F7F7] text-[#9BA1AA] hover:text-[#F7F7F7] "
          >
            Quadro
          </ToggleGroupItem>
          <ToggleGroupItem
            value="lista"
            className="px-3 py-2.5 rounded-[10px]! text-sm cursor-pointer font-medium transition-colors data-pressed:bg-[#32445E] data-pressed:text-[#F7F7F7] text-[#9BA1AA] hover:text-[#F7F7F7]"
          >
            Lista
          </ToggleGroupItem>
        </ToggleGroup>
      </div>

      <div className="mt-8"></div>
    </div>
  );
}
