'use client';

import Image from 'next/image';
import Link from 'next/link';

export default function Home() {
  return (
    <div className="flex w-full flex-col">
      {/* Primeira div: Logo, texto e botão */}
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
                width={400}
                height={120}
                priority
                className="h-24 w-auto sm:h-32"
              />
            </div>
            <p className="mb-8 text-xl text-light/70 sm:text-2xl">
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

      {/* Segunda div: Texto esquerda, imagem direita */}
      <div className="flex flex-1 flex-col items-center justify-center bg-dark-primary px-6 py-12 sm:px-8 sm:py-16">
        <div className="z-10 grid w-full max-w-6xl grid-cols-1 md:grid-cols-2 gap-8 items-center">
          <div className="flex flex-col text-left">
            <h2 className="mb-6 text-3xl font-bold leading-tight text-light sm:text-4xl">
              O que é o FireOff?
            </h2>
            <p className="text-base text-light/70 sm:text-lg leading-relaxed">
              O FireOff é uma plataforma inovadora para monitoramento e resposta rápida a incêndios florestais. 
              Utilizando algoritmos avançados de inteligência artificial, mapas interativos e dados em tempo real, 
              nossa solução ajuda operadores e executivos a alocar recursos de forma eficiente, reduzir tempos de resposta 
              e minimizar danos ambientais.
            </p>
          </div>
          <div className="flex justify-end">
            <Image
              src="/floresta-de-cima.png"
              alt="Monitoramento de incêndios"
              width={600}
              height={450}
              className="rounded-lg object-cover -mr-6"
            />
          </div>
        </div>
      </div>

      {/* Quarta div: Imagem esquerda, texto direita */}
      <div className="flex flex-1 flex-col items-center justify-center bg-dark-primary px-6 py-12 sm:px-8 sm:py-16">
        <div className="z-10 grid w-full max-w-6xl grid-cols-1 md:grid-cols-2 gap-8 items-center">
          <div className="flex justify-start">
            <Image
              src="/floresta-de-cima.png"
              alt="Gestão de recursos"
              width={600}
              height={450}
              className="rounded-lg object-cover -ml-6"
            />
          </div>
          <div className="flex flex-col text-left">
            <h2 className="mb-6 text-3xl font-bold leading-tight text-light sm:text-4xl">
              Como funciona?
            </h2>
            <p className="text-base text-light/70 sm:text-lg leading-relaxed">
              Nossa plataforma integra dados geoespaciais com algoritmos de machine learning para prever riscos de incêndio. 
              Operadores recebem alertas em tempo real, visualizam ocorrências em mapas interativos e alocam recursos automaticamente. 
              Executivos acessam dashboards com métricas de performance, relatórios de eficiência e análises preditivas. 
              Tudo isso em uma interface intuitiva que acelera decisões e protege vidas e florestas.
            </p>
          </div>
        </div>
      </div>

      {/* Terceira div: Botão centralizado */}
      <div className="flex flex-1 flex-col items-center justify-center bg-dark-primary px-6 py-12 sm:px-8 sm:py-16">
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