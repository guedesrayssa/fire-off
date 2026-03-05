import { Lineicons } from '@lineiconshq/react-lineicons';
import {
  // Solid icons
  Home2Solid,
  BoxArchive1Solid,
  User4Solid,
  MapMarker1Solid,
  FileMultipleSolid,
  Gear1Solid,
  ChevronDownSolid,
  PenToSquareSolid,
  // Outlined icons
  User4Outlined,
  Gear1Outlined,
  EyeOutlined,
  CalendarDaysOutlined,
  ArrowUpwardOutlined,
  ChevronDownOutlined,
  OutdentOutlined,
  Search1Outlined,
  MenuHamburger1Outlined
} from '@lineiconshq/free-icons';

const icons = {
  // Solid icons
  Home2Solid,
  BoxArchive1Solid,
  User4Solid,
  MapMarker1Solid,
  FileMultipleSolid,
  Gear1Solid,
  ChevronDownSolid,
  PenToSquareSolid,
  // Outlined icons
  User4Outlined,
  Gear1Outlined,
  EyeOutlined,
  CalendarDaysOutlined,
  ArrowUpwardOutlined,
  ChevronDownOutlined,
  OutdentOutlined,
  Search1Outlined,
  MenuHamburger1Outlined
};

export type IconName = keyof typeof icons;

interface IconProps extends Omit<React.ComponentProps<typeof Lineicons>, 'icon'> {
  name: IconName;
}

export function Icon({ name, size = 32, ...props }: IconProps) {
  const icon = icons[name];

  return <Lineicons icon={icon} size={size} {...props} />;
}
