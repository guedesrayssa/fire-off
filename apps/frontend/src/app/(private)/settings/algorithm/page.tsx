import type { Metadata } from 'next';
import { redirect } from 'next/navigation';

export const metadata: Metadata = {
  title: 'Configuração do Algoritmo',
};

export default function AlgorithmPage() {
  redirect('/settings/algorithm/pesos-algoritmo');
}
