'use client';

import Image from 'next/image';
import Link from 'next/link';
import { useState } from 'react';
import type { ChangeEvent, SyntheticEvent } from 'react';
import { login, saveToken, type LoginPayload } from '@/services/auth';

export default function LoginPage() {
  const [form, setForm] = useState<LoginPayload>({
    email: '',
    password: '',
    remember: false,
  });
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [showDevWarning, setShowDevWarning] = useState(false);
  const [role, setRole] = useState<'operador' | 'executivo'>('operador');

  function handleChange(e: ChangeEvent<HTMLInputElement>) {
    const { name, value, type, checked } = e.target;
    setForm((prev) => ({
      ...prev,
      [name]: type === 'checkbox' ? checked : value,
    }));
  }

  async function handleSubmit(e: SyntheticEvent<HTMLFormElement>) {
    e.preventDefault();
    setError('');
    setLoading(true);

    try {
      const res = await login(form);
      saveToken(res.token, form.remember);
      localStorage.setItem('user_role', role);
      window.location.href = '/home';
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : 'Erro ao realizar login');
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="flex min-h-screen w-full flex-col lg:flex-row">
      <div className="relative hidden h-[40vh] min-h-70 w-full lg:block lg:h-auto lg:min-h-screen lg:w-[42%]">
        <Image
          src="/beautiful-natural-landscape.jpg"
          alt="Paisagem florestal"
          fill
          priority
          className="object-cover"
        />
        <div className="pointer-events-none absolute inset-0 bg-linear-to-r from-transparent via-transparent to-dark-primary" />
      </div>

      <div className="relative flex min-h-screen flex-1 flex-col items-center justify-center bg-dark-primary px-6 py-12 sm:px-8 sm:py-16 lg:w-[58%] lg:px-12 lg:py-20">
        <div className="pointer-events-none absolute -top-20 right-0 h-72 w-72 rounded-full bg-green-accent opacity-15 blur-[120px]" />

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

          <div className="mb-6 text-center">
            <h1 className="mb-2 text-3xl font-bold leading-tight text-light sm:text-4xl">
              Seja Bem Vindo(a)
            </h1>
            <p className="text-base text-light/70 sm:text-lg">
              Por favor, faça login para continuar
            </p>
          </div>

          <div className="mb-6 flex bg-[#1A2332] rounded-lg p-1 w-full max-w-110">
            <button
              type="button"
              onClick={() => setRole('operador')}
              className={`flex-1 py-2 text-sm font-semibold rounded-md transition-colors cursor-pointer ${
                role === 'operador' ? 'bg-[#25B583] text-[#0f172a]' : 'text-gray-400 hover:text-white'
              }`}
            >
              Visão Operador
            </button>
            <button
              type="button"
              onClick={() => setRole('executivo')}
              className={`flex-1 py-2 text-sm font-semibold rounded-md transition-colors cursor-pointer ${
                role === 'executivo' ? 'bg-[#25B583] text-[#0f172a]' : 'text-gray-400 hover:text-white'
              }`}
            >
              Visão Executivo
            </button>
          </div>

          <form
            onSubmit={handleSubmit}
            className="flex w-full max-w-110 flex-col gap-5"
          >
            {error && (
              <div className="rounded-md bg-red-500/10 px-4 py-3 text-sm text-red-400">
                {error}
              </div>
            )}

            <div className="flex flex-col gap-2">
              <label htmlFor="email" className="text-sm font-medium text-light">
                Email
              </label>
              <div className="relative">
                <i className="lni lni-envelope absolute left-4 top-1/2 -translate-y-1/2 text-gray pointer-events-none" />
                <input
                  id="email"
                  name="email"
                  type="email"
                  required
                  placeholder="Email@email.com"
                  value={form.email}
                  onChange={handleChange}
                  autoComplete="email"
                  className="h-11 w-full rounded-md bg-light px-4 py-2.5 pl-14 text-base text-dark-primary placeholder-gray outline-none transition-shadow focus:ring-2 focus:ring-green-accent focus:ring-offset-2 focus:ring-offset-dark-primary"
                />
              </div>
            </div>

            <div className="flex flex-col gap-2">
              <label
                htmlFor="password"
                className="text-sm font-medium text-light"
              >
                Senha
              </label>
              <div className="relative">
                <i className="lni lni-lock absolute left-4 top-1/2 -translate-y-1/2 text-gray pointer-events-none" />
                <input
                  id="password"
                  name="password"
                  type={showPassword ? 'text' : 'password'}
                  required
                  placeholder="Sua senha"
                  value={form.password}
                  onChange={handleChange}
                  autoComplete="current-password"
                  className="h-11 w-full rounded-md bg-light px-4 py-2.5 pl-14 pr-11 text-base text-dark-primary placeholder-gray outline-none transition-shadow focus:ring-2 focus:ring-green-accent focus:ring-offset-2 focus:ring-offset-dark-primary"
                />
                <button
                  type="button"
                  onClick={(e) => {
                    e.preventDefault();
                    setShowPassword((v) => !v);
                  }}
                  className="absolute right-2 top-1/2 z-10 flex h-8 min-w-8 -translate-y-1/2 cursor-pointer items-center justify-center rounded text-gray transition-colors hover:text-dark-primary focus:outline-none focus:ring-2 focus:ring-green-accent focus:ring-offset-2 focus:ring-offset-dark-primary"
                  aria-label={showPassword ? 'Ocultar senha' : 'Mostrar senha'}
                  tabIndex={0}
                >
                  <i
                    className={
                      showPassword
                        ? 'lni lni-eye-close text-lg'
                        : 'lni lni-eye text-lg'
                    }
                  />
                </button>
              </div>
            </div>

            {/* Lembrar-me e link esqueceu senha */}
            <div className="flex items-center justify-between">
              <label className="flex cursor-pointer items-center gap-2.5 text-sm text-light">
                <input
                  name="remember"
                  type="checkbox"
                  checked={form.remember}
                  onChange={handleChange}
                  className="h-4 w-4 cursor-pointer rounded border-[1.5px] border-gray bg-transparent accent-green-accent focus:ring-2 focus:ring-green-accent focus:ring-offset-2 focus:ring-offset-dark-primary"
                />
                Lembrar
              </label>
              <button
                type="button"
                onClick={(e) => {
                  e.preventDefault();
                  setShowDevWarning(true);
                  setTimeout(() => setShowDevWarning(false), 3000);
                }}
                className="text-sm font-medium text-green-accent transition-opacity hover:opacity-80 focus:outline-none focus:ring-2 focus:ring-green-accent focus:ring-offset-2 focus:ring-offset-dark-primary rounded cursor-pointer"
              >
                Esqueceu a senha?
              </button>
            </div>

            {/* Botão de submit centralizado */}
            <div className="flex w-full justify-center">
              <button
                type="submit"
                disabled={loading}
                className="h-11 w-2/3 rounded-md bg-green-accent px-6 py-2.5 text-base font-semibold text-dark-primary transition-all hover:opacity-90 focus:outline-none focus:ring-2 focus:ring-green-accent focus:ring-offset-2 focus:ring-offset-dark-primary active:scale-[0.98] disabled:cursor-not-allowed disabled:opacity-50"
              >
                {loading ? 'Entrando...' : 'Log In'}
              </button>
            </div>
          </form>

          <div className="mt-8 w-full border-t border-dark-secondary" />

          <p className="mt-5 text-center text-sm text-green-accent">
            Não possui conta?{' '}
            <Link
              href="/register"
              className="font-semibold transition-opacity hover:opacity-80 focus:outline-none focus:ring-2 focus:ring-green-accent focus:ring-offset-2 focus:ring-offset-dark-primary rounded"
            >
              Cadastre-se
            </Link>
          </p>
        </div>
      </div>

      {showDevWarning && (
        <div className="fixed bottom-6 right-6 z-50 flex items-center gap-3 rounded-lg border border-yellow-500/20 bg-yellow-500/10 px-4 py-3 text-sm font-medium text-yellow-400 shadow-xl backdrop-blur-md transition-all">
          <i className="lni lni-warning text-xl" />
          <span>Em desenvolvimento</span>
        </div>
      )}
    </div>
  );
}
