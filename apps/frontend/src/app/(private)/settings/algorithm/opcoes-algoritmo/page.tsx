import type { Metadata } from 'next';
import { SettingsAlgorithmOptions } from "@/components/algorithm/settings-algorithm-options";

export const metadata: Metadata = {
  title: 'Opções do Algoritmo',
};

export default function OpcoesAlgoritmoPage() {
  return (
    <div className="w-full">
      <SettingsAlgorithmOptions />
    </div>
  );
}
