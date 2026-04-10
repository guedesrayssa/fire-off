import type { Metadata } from 'next';
import { AccountSettingsPage } from '@/components/account';

export const metadata: Metadata = {
  title: 'Conta',
};

export default function AccountPage() {
  return <AccountSettingsPage />;
}
