import { Metadata } from 'next';
import ProductiveUnitsClient from './client';

export const metadata: Metadata = {
  title: 'Unidades Produtivas',
};

export default function ProductiveUnitsPage() {
  return <ProductiveUnitsClient />;
}
