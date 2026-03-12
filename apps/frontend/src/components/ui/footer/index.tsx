'use client';

import Image from 'next/image';
import { Icon } from '../icon';
import { Button } from '../button';
import Link from 'next/link';

const navItems = [
  { href: '/home', label: 'Início', icon: 'Home2Solid' as const },
  { href: '/resources', label: 'Recursos', icon: 'BoxArchive1Solid' as const },
  { href: '/occurrences', label: 'Ocorrências', icon: 'User4Solid' as const },
  { href: '/map', label: 'Mapa', icon: 'MapMarker1Solid' as const },
  { href: '/settings', label: 'Configurações', icon: 'Gear1Solid' as const },
];

export function Footer() {
  return (
    <footer className="flex flex-col gap-12 py-12 px-16">
      <div className="flex justify-between items-center">
        <Image
          src="/logo.svg"
          alt="logo"
          width={100}
          height={46}
          loading="eager"
        />

        <nav className='flex gap-4'>
          {navItems.map(n => (
            <Link key={n.href} href={n.href} className='underline'>
              {n.label}
            </Link>
          ))}
        </nav>

        <Button 
          rounded='full' 
          variant='primary' 
          className='aspect-square'
          onClick={() => {
            const scrollContainer = document.getElementById('main-scroll-container');
            if (scrollContainer) {
              scrollContainer.scrollTo({ top: 0, behavior: 'smooth' });
            }
          }}
        >
          <Icon name='ArrowUpwardOutlined' />
        </Button>
      </div>

      <div className="flex justify-between items-center">
        <div className="flex items-center gap-2">
          <Icon name="Envelope1Solid" color='#3aff8f' />
          <span>fireoffsystem@contact.com</span>
        </div>

        <span className='text-white/60'>© 2026 FireOff. Todos os direitos reservados.</span>
      </div>
    </footer>
  )
}