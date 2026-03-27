'use client';

import Image from 'next/image';
import Link from 'next/link';
import { useState } from 'react';
import type { ChangeEvent, SyntheticEvent } from 'react';
import type { LoginPayload } from '@/services/auth';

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
      const { login, saveToken } = await import('@/services/auth');
      const res = await login(form);
      saveToken(res.accessToken, form.remember);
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
                <svg className="absolute left-4 top-1/2 -translate-y-1/2 text-gray pointer-events-none" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                  <path d="M4 4h16c1.1 0 2 .9 2 2v12c0 1.1-.9 2-2 2H4c-1.1 0-2-.9-2-2V6c0-1.1.9-2 2-2z" />
                  <polyline points="22,6 12,13 2,6" />
                </svg>
                <input
                  id="email"
                  name="email"
                  type="email"
                  required
                  placeholder="example@email.com"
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
                <svg className="absolute left-4 top-1/2 -translate-y-1/2 text-gray pointer-events-none" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                  <rect x="3" y="11" width="18" height="11" rx="2" ry="2" />
                  <path d="M7 11V7a5 5 0 0 1 10 0v4" />
                </svg>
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
                  {showPassword ? (
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                      <path d="M17.94 17.94A10.07 10.07 0 0 1 12 20c-7 0-11-8-11-8a18.45 18.45 0 0 1 5.06-5.94" />
                      <path d="M9.9 4.24A9.12 9.12 0 0 1 12 4c7 0 11 8 11 8a18.5 18.5 0 0 1-2.16 3.19" />
                      <line x1="1" y1="1" x2="23" y2="23" />
                    </svg>
                  ) : (
                    <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" strokeWidth="2" strokeLinecap="round" strokeLinejoin="round">
                      <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" />
                      <circle cx="12" cy="12" r="3" />
                    </svg>
                  )}
                </button>
              </div>
            </div>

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
              {/* <button
                type="button"
                onClick={(e) => {
                  e.preventDefault();
                  setShowDevWarning(true);
                  setTimeout(() => setShowDevWarning(false), 3000);
                }}
                className="text-sm font-medium text-green-accent transition-opacity hover:opacity-80 focus:outline-none focus:ring-2 focus:ring-green-accent focus:ring-offset-2 focus:ring-offset-dark-primary rounded cursor-pointer"
              >
                Esqueceu a senha?
              </button> */}
            </div>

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
