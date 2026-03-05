import Link from 'next/link';
import Image from 'next/image';
import { Icon } from '../icon';
import { Navbar } from './navbar';

export function Header() {
  return (
    <header className='flex items-center justify-between py-4 px-6'>
      <div className="flex items-center gap-3">
        <button className="text-gray-400 hover:text-white">
          <Icon name="MenuHamburger1Outlined" size={24} />
        </button>
      </div>

      <Navbar />

      <div className='flex gap-3'>
        <Link href='/settings' className='p-3 bg-[#202C3F] hover:bg-[#26344b] transition-colors rounded-full'>
          <Icon name='Gear1Outlined' />
        </Link>
        <Link href='/settings' className='p-3 bg-[#202C3F] hover:bg-[#26344b] transition-colors rounded-full'>
          <Icon name='User4Outlined' />
        </Link>
      </div>
    </header>
  )
}