import { ButtonHTMLAttributes, ReactNode } from 'react';

interface ButtonProps extends ButtonHTMLAttributes<HTMLButtonElement> {
  children: ReactNode;
  variant?: 'default' | 'primary';
  size?: 'sm' | 'md' | 'lg';
  fullWidth?: boolean;
  rounded?: 'none' | 'sm' | 'md' | 'lg' | 'full';
  bgColor?: string;
  textColor?: string;
  borderColor?: string;
  borderWidth?: string;
}

export function Button({
  children,
  variant = 'default',
  size = 'md',
  fullWidth = false,
  rounded = 'md',
  bgColor,
  textColor,
  borderColor,
  borderWidth,
  className = '',
  disabled = false,
  ...props
}: ButtonProps) {
  // Definir cores baseadas na variante
  const variantStyles = {
    default: {
      bg: bgColor || 'bg-[#4d5358]',
      text: textColor || 'text-white',
      hover: 'hover:bg-[#5d6368]',
    },
    primary: {
      bg: bgColor || 'bg-[#3aff8f]',
      text: textColor || 'text-[#2D3142]',
      hover: 'hover:bg-[#2feb7f]',
    },
  };

  // Definir tamanhos
  const sizeStyles = {
    sm: 'px-3 py-1.5 text-sm',
    md: 'px-4 py-2 text-base',
    lg: 'px-6 py-3 text-lg',
  };

  // Definir border radius
  const roundedStyles = {
    none: 'rounded-none',
    sm: 'rounded-sm',
    md: 'rounded-md',
    lg: 'rounded-lg',
    full: 'rounded-full',
  };

  const styles = variantStyles[variant];
  const widthClass = fullWidth ? 'w-full' : '';
  const borderStyles = borderColor 
    ? `border ${borderWidth || 'border-2'} ${borderColor}` 
    : '';
  
  const disabledStyles = disabled 
    ? 'opacity-50 cursor-not-allowed' 
    : 'cursor-pointer transition-all duration-200';

  return (
    <button
      className={`
        ${styles.bg}
        ${styles.text}
        ${!disabled && styles.hover}
        ${sizeStyles[size]}
        ${roundedStyles[rounded]}
        ${widthClass}
        ${borderStyles}
        ${disabledStyles}
        font-medium
        active:scale-95
        ${className}
      `.trim().replace(/\s+/g, ' ')}
      disabled={disabled}
      {...props}
    >
      {children}
    </button>
  );
}
