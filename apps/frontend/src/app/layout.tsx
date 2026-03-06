import type { Metadata } from "next";
import { Poppins } from "next/font/google";
import "./globals.css";

const poppins = Poppins({
  variable: "--font-poppins",
  subsets: ["latin"],
  weight: ["400", "500", "600", "700"],
});

export const metadata: Metadata = {
  title: {
    default: 'FireOff',
    template: '%s | FireOff'
  },
  description: 'https://git.inteli.edu.br/graduacao/2026-1a/t15/g04',
}

/* para editar esse %s para cada pagina use:

import type { Metadata } from 'next'

export const metadata: Metadata = {
  title: 'Página',
}
  */

export default function RootLayout({
  children,
}: Readonly<{
  children: React.ReactNode;
}>) {
  return (
    <html lang="pt-br">
      <body
        suppressHydrationWarning className={`${geistSans.variable} ${geistMono.variable} antialiased`}
      >
        {children}
      </body>
    </html>
  );
}
