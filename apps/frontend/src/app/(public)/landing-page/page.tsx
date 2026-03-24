'use client';

import Image from 'next/image';
import Link from 'next/link';

export default function LandingPage() {
  return (
    <div className="flex min-h-screen w-full flex-col">
      {/* Primeira div: Nome do projeto, botão e imagem de fundo */}
      <div className="relative h-screen w-full">
        <Image
          src="/beautiful-natural-landscape.jpg"
          alt="Paisagem florestal"
          fill
          priority
          className="object-cover"
        />
        <div className="pointer-events-none absolute inset-0 bg-linear-to-r from-transparent via-transparent to-dark-primary" />
        <div className="absolute inset-0 flex flex-col items-center justify-center text-center px-6 py-12 sm:px-8 sm:py-16">
          <div className="z-10 flex w-full max-w-110 flex-col items-center">
            <div className="mb-5 flex justify-center">
              <Image
                src="/logo-fireoff.svg"
                alt="FireOff"
                width={160}
                height={48}
                priority
                className="h-10 w-auto sm:h-12"
              />
            </div>
            <h1 className="mb-6 text-4xl font-bold leading-tight text-light sm:text-5xl">
              FireOff
            </h1>
            <p className="mb-8 text-lg text-light/70 sm:text-xl">
              Solução avançada para gestão de incêndios florestais
            </p>
            <Link href="/login">
              <button className="h-12 rounded-md bg-green-accent px-8 py-3 text-lg font-semibold text-dark-primary transition-all hover:opacity-90 focus:outline-none focus:ring-2 focus:ring-green-accent focus:ring-offset-2 focus:ring-offset-dark-primary active:scale-[0.98]">
                Usar nossa solução
              </button>
            </Link>
          </div>
        </div>
      </div>

      {/* Segunda div: Texto explicativo */}
      <div className="flex min-h-screen flex-1 flex-col items-center justify-center bg-dark-primary px-6 py-12 sm:px-8 sm:py-16">
        <div className="z-10 flex w-full max-w-4xl flex-col items-center text-center">
          <h2 className="mb-6 text-3xl font-bold leading-tight text-light sm:text-4xl">
            O que é o FireOff?
          </h2>
          <p className="text-base text-light/70 sm:text-lg leading-relaxed">
            O FireOff é uma plataforma inovadora para monitoramento e resposta rápida a incêndios florestais. 
            Utilizando algoritmos avançados de inteligência artificial, mapas interativos e dados em tempo real, 
            nossa solução ajuda operadores e executivos a alocar recursos de forma eficiente, reduzir tempos de resposta 
            e minimizar danos ambientais. Com visualizações intuitivas, relatórios detalhados e integração com dados 
            geoespaciais, o FireOff transforma a gestão de emergências em uma experiência precisa e colaborativa, 
            protegendo florestas e comunidades de forma sustentável e eficaz.
          </p>
        </div>
      </div>

      {/* Terceira div: Botão centralizado */}
      <div className="flex min-h-screen flex-1 flex-col items-center justify-center bg-dark-primary px-6 py-12 sm:px-8 sm:py-16">
        <div className="z-10 flex w-full max-w-110 flex-col items-center text-center">
          <Link href="/login">
            <button className="h-12 rounded-md bg-green-accent px-8 py-3 text-lg font-semibold text-dark-primary transition-all hover:opacity-90 focus:outline-none focus:ring-2 focus:ring-green-accent focus:ring-offset-2 focus:ring-offset-dark-primary active:scale-[0.98]">
              Usar nossa solução
            </button>
          </Link>
        </div>
      </div>
    </div>
  );
}