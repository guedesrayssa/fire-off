import type { Metadata } from 'next';
import { RiskLevelConfiguration } from "@/components/algorithm";

export const metadata: Metadata = {
  title: 'Níveis de Risco',
};

export default function NiveisRiscoPage() {
  return <RiskLevelConfiguration />;
}
