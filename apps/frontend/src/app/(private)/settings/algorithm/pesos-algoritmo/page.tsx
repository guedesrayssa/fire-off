import type { Metadata } from 'next';
import { SettingsAlgorithmWeightsPage } from "@/components/algorithm/settings-algorithm-weights-page";

export const metadata: Metadata = {
  title: 'Pesos do Algoritmo',
};

export default function PesosAlgoritmoPage() {
  return <SettingsAlgorithmWeightsPage />;
}
