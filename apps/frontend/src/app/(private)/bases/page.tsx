import { Metadata } from 'next';
import BasesClient from './client';

export const metadata: Metadata = {
  title: 'Bases',
};

export default function BasesPage() {
  return <BasesClient />;
}
