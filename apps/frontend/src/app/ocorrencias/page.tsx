import { ViewToggle } from './components/view-toggle';

export default function Ocorrencias() {
  return (
    <div className="min-h-screen bg-background p-8">
      <div className="flex justify-between items-center w-full">
        <h1 className="text-white text-3xl font-bold tracking-tight">
          Ocorrências
        </h1>

        <ViewToggle />
      </div>

      <div className="mt-8">{/* Content depending on 'view' state */}</div>
    </div>
  );
}
