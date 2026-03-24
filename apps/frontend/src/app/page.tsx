'use client';

import Image from 'next/image';
import Link from 'next/link';

export default function Home() {
  return (
    <div className="flex w-full flex-col">
      <div className="relative h-[70vh] w-full">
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
            <p className="mb-8 text-3xl text-light/70 sm:text-4xl">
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

      <div className="flex flex-1 flex-col items-center justify-center bg-dark-primary px-6 py-10 sm:px-8 sm:py-16">
        <div className="z-10 grid w-full max-w-[90rem] grid-cols-1 md:grid-cols-2 gap-8 items-center">
          <div className="flex flex-col text-left">
            <h2 className="mb-6 text-3xl font-bold leading-tight text-light sm:text-4xl">
              O que é o FireOff?
            </h2>
            <p className="text-base text-light/70 sm:text-lg leading-relaxed">
              O FireOff é uma plataforma inovadora para monitoramento e resposta rápida a incêndios florestais.
              Utilizando algoritmos avançados de de caminho mínimo e fluxo de rede para otimizar a alocação de recursos, 
              garantindo que venham do lugar certo e que todas as ocorrências sejam atendidas com suas respectivas necessidades.
              Com uma interface intuitiva e dados em tempo real, o FireOff capacita equipes de resposta a tomar decisões informadas, 
              protegendo vidas e preservando ecossistemas vulneráveis.
            </p>
          </div>
          <div className="flex w-full justify-end">
            <div className="w-full max-w-[912px]">
              <Image
                src="/floresta-de-cima.png"
                alt="Monitoramento de incêndios"
                width={760}
                height={512}
                className="w-full h-auto object-cover"
              />
            </div>
          </div>
        </div>
      </div>

      <div className="flex flex-1 flex-col items-center justify-center bg-dark-primary px-6 py-10 sm:px-8 sm:py-16">
        <div className="z-10 grid w-full max-w-[90rem] grid-cols-1 md:grid-cols-2 gap-8 items-center">
          <div className="flex w-full justify-start">
            <div className="w-full max-w-[912px]">
              <Image
                src="/floresta-de-cima.png"
                alt="Gestão de recursos"
                width={760}
                height={512}
                className="w-full h-auto object-cover"
              />
            </div>
          </div>
          <div className="flex flex-col text-left">
            <h2 className="mb-6 text-3xl font-bold leading-tight text-light sm:text-4xl">
              Como funciona?
            </h2>
            <p className="text-base text-light/70 sm:text-lg leading-relaxed">
              Nossa plataforma integra dados geoespaciais com algoritmos de fluxo de rede para otimizar a alocação de recursos em tempo real.
              Quando uma ocorrência de incêncio é confirmada, o sistema calcula o nível de ameaça do incêndio através do FWI (Fire Weather Index),
              o tempo estimado para a chegada de todos os tipos de recursos disponíveis até o local da ocorrência e utiliza esses dados para sugerir
              uma demanda de recursos para a ocorrência para definir prioridades de atendimento, garantindo a alocação
              que permite a neutralização das ocorrências de maneira otimizada.
            </p>
          </div>
        </div>
      </div>

      <div className="flex flex-1 flex-col items-center justify-center bg-dark-primary px-8 py-20 sm:px-12 sm:py-24">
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