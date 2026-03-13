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
  Bell1Solid,
  Aeroplane1Solid,
  Helicopter2Solid,
  TruckDelivery1Solid,
  Car2Solid,
  Car4Solid,
  Car6Solid,
  // Outlined icons
  User4Outlined,
  Gear1Outlined,
  EyeOutlined,
  CalendarDaysOutlined,
  ArrowUpwardOutlined,
  ChevronDownOutlined,
  OutdentOutlined,
  Search1Outlined,
  MenuHamburger1Outlined,
  MinusOutlined,
  PlusOutlined,
  MenuMeatballs1Outlined,
  Envelope1Solid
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
  Bell1Solid,
  Aeroplane1Solid,
  Helicopter2Solid,
  TruckDelivery1Solid,
  Car2Solid,
  Car4Solid,
  Car6Solid,
  // Outlined icons
  User4Outlined,
  Gear1Outlined,
  EyeOutlined,
  CalendarDaysOutlined,
  ArrowUpwardOutlined,
  ChevronDownOutlined,
  OutdentOutlined,
  Search1Outlined,
  MenuHamburger1Outlined,
  MinusOutlined,
  PlusOutlined,
  MenuMeatballs1Outlined,
  Envelope1Solid
};

export type IconName = keyof typeof icons;

interface IconProps extends Omit<React.ComponentProps<typeof Lineicons>, 'icon'> {
  name: IconName;
}

export function Icon({ name, size = 32, ...props }: IconProps) {
  const icon = icons[name];

  return <Lineicons icon={icon} size={size} {...props} />;
}
