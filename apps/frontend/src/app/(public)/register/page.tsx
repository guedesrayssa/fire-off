"use client";

import Image from "next/image";
import Link from "next/link";
import { useState, type SyntheticEvent } from "react";
import { register, saveToken, type RegisterPayload } from "@/services/auth";

export default function RegisterPage() {
  const [form, setForm] = useState<RegisterPayload>({
    name: "",
    email: "",
    password: "",
    confirmPassword: "",
    role: "",
  });
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirm, setShowConfirm] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  function handleChange(e: React.ChangeEvent<HTMLInputElement>) {
    const { name, value } = e.target;
    setForm((prev) => ({ ...prev, [name]: value }));

  }

  async function handleSubmit(e: SyntheticEvent<HTMLFormElement>) {
    e.preventDefault();
    setError("");

    if (form.password !== form.confirmPassword) {
      setError("As senhas não coincidem");
      return;
    }

    setLoading(true);

    try {
      const res = await register(form);
      saveToken(res.accessToken);

      window.location.href = "/home";
    } catch (err: unknown) {
      setError(
        err instanceof Error ? err.message : "Erro ao realizar cadastro",
      );
    } finally {
      setLoading(false);
    }
  }

  return (
    <div className="flex min-h-screen w-full flex-col lg:flex-row">
      
      <div className="relative hidden h-[40vh] min-h-[280px] w-full lg:block lg:h-auto lg:min-h-screen lg:w-[42%]">
        <Image
          src="/beautiful-natural-landscape.jpg"
          alt="Paisagem florestal"
          fill
          priority
          className="object-cover"
        />
        <div className="pointer-events-none absolute inset-0 bg-gradient-to-r from-transparent via-transparent to-dark-primary" />
      </div>

      
      <div className="relative flex min-h-screen flex-1 flex-col items-center justify-center bg-dark-primary px-6 py-12 sm:px-8 sm:py-16 lg:w-[58%] lg:px-12 lg:py-20">
        <div className="pointer-events-none absolute -top-20 right-0 h-72 w-72 rounded-full bg-green-accent opacity-15 blur-[120px]" />

        <div className="z-10 flex w-full max-w-[440px] flex-col items-center">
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
              Crie sua conta
            </h1>
            <p className="text-base text-light/70 sm:text-lg">
              Preencha os dados abaixo para se cadastrar
            </p>
          </div>

          <form
            onSubmit={handleSubmit}
            className="flex w-full max-w-[440px] flex-col gap-5"
          >
            
            {error && (
              <div className="rounded-md bg-red-500/10 px-4 py-3 text-sm text-red-400">
                {error}
              </div>
            )}

            
            <div className="flex flex-col gap-2">
              <label
                htmlFor="name"
                className="text-sm font-medium text-light"
              >
                Nome
              </label>
              <input
                id="name"
                name="name"
                type="text"
                required
                placeholder="Seu nome completo"
                value={form.name}
                onChange={handleChange}
                autoComplete="name"
                className="h-11 w-full rounded-md bg-light px-4 py-2.5 text-base text-dark-primary placeholder-gray outline-none transition-shadow focus:ring-2 focus:ring-green-accent focus:ring-offset-2 focus:ring-offset-dark-primary"
              />
            </div>

            
            <div className="flex flex-col gap-2">
              <label
                htmlFor="email"
                className="text-sm font-medium text-light"
              >
                Email
              </label>
              <input
                id="email"
                name="email"
                type="email"
                required
                placeholder="example@email.com"
                value={form.email}
                onChange={handleChange}
                autoComplete="email"
                className="h-11 w-full rounded-md bg-light px-4 py-2.5 text-base text-dark-primary placeholder-gray outline-none transition-shadow focus:ring-2 focus:ring-green-accent focus:ring-offset-2 focus:ring-offset-dark-primary"
              />
            </div>

            
            <div className="flex flex-col gap-2">
              <label
                htmlFor="password"
                className="text-sm font-medium text-light"
              >
                Senha
              </label>
              <div className="relative">
                <input
                  id="password"
                  name="password"
                  type={showPassword ? "text" : "password"}
                  required
                  placeholder="Sua senha"
                  value={form.password}
                  onChange={handleChange}
                  autoComplete="new-password"
                  className="h-11 w-full rounded-md bg-light px-4 py-2.5 pr-11 text-base text-dark-primary placeholder-gray outline-none transition-shadow focus:ring-2 focus:ring-green-accent focus:ring-offset-2 focus:ring-offset-dark-primary"
                />
                <button
                  type="button"
                  onClick={(e) => {
                    e.preventDefault();
                    setShowPassword((v) => !v);
                  }}
                  className="absolute right-2 top-1/2 z-10 flex h-8 min-w-8 -translate-y-1/2 cursor-pointer items-center justify-center rounded text-gray transition-colors hover:text-dark-primary focus:outline-none focus:ring-2 focus:ring-green-accent focus:ring-offset-2 focus:ring-offset-dark-primary"
                  aria-label={showPassword ? "Ocultar senha" : "Mostrar senha"}
                  tabIndex={0}
                >
                  {showPassword ? (
                    <svg
                      xmlns="http://www.w3.org/2000/svg"
                      className="h-5 w-5"
                      fill="none"
                      viewBox="0 0 24 24"
                      stroke="currentColor"
                      strokeWidth={2}
                    >
                      <path
                        strokeLinecap="round"
                        strokeLinejoin="round"
                        d="M13.875 18.825A10.05 10.05 0 0112 19c-5 0-9.27-3.11-11-7.5a11.72 11.72 0 013.168-4.477M6.343 6.343A9.966 9.966 0 0112 5c5 0 9.27 3.11 11 7.5a11.72 11.72 0 01-4.168 4.477M6.343 6.343L3 3m3.343 3.343l2.829 2.829m4.243 4.243L17.657 17.657M17.657 17.657L21 21m-4.343-4.343a3 3 0 01-4.243-4.243"
                      />
                    </svg>
                  ) : (
                    <svg
                      xmlns="http://www.w3.org/2000/svg"
                      className="h-5 w-5"
                      fill="none"
                      viewBox="0 0 24 24"
                      stroke="currentColor"
                      strokeWidth={2}
                    >
                      <path
                        strokeLinecap="round"
                        strokeLinejoin="round"
                        d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"
                      />
                      <path
                        strokeLinecap="round"
                        strokeLinejoin="round"
                        d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z"
                      />
                    </svg>
                  )}
                </button>
              </div>
            </div>

            
            <div className="flex flex-col gap-2">
              <label
                htmlFor="confirmPassword"
                className="text-sm font-medium text-light"
              >
                Confirmar Senha
              </label>
              <div className="relative">
                <input
                  id="confirmPassword"
                  name="confirmPassword"
                  type={showConfirm ? "text" : "password"}
                  required
                  placeholder="Repita sua senha"
                  value={form.confirmPassword}
                  onChange={handleChange}
                  autoComplete="new-password"
                  className="h-11 w-full rounded-md bg-light px-4 py-2.5 pr-11 text-base text-dark-primary placeholder-gray outline-none transition-shadow focus:ring-2 focus:ring-green-accent focus:ring-offset-2 focus:ring-offset-dark-primary"
                />
                <button
                  type="button"
                  onClick={(e) => {
                    e.preventDefault();
                    setShowConfirm((v) => !v);
                  }}
                  className="absolute right-2 top-1/2 z-10 flex h-8 min-w-8 -translate-y-1/2 cursor-pointer items-center justify-center rounded text-gray transition-colors hover:text-dark-primary focus:outline-none focus:ring-2 focus:ring-green-accent focus:ring-offset-2 focus:ring-offset-dark-primary"
                  aria-label={showConfirm ? "Ocultar senha" : "Mostrar senha"}
                  tabIndex={0}
                >
                  {showConfirm ? (
                    <svg
                      xmlns="http://www.w3.org/2000/svg"
                      className="h-5 w-5"
                      fill="none"
                      viewBox="0 0 24 24"
                      stroke="currentColor"
                      strokeWidth={2}
                    >
                      <path
                        strokeLinecap="round"
                        strokeLinejoin="round"
                        d="M13.875 18.825A10.05 10.05 0 0112 19c-5 0-9.27-3.11-11-7.5a11.72 11.72 0 013.168-4.477M6.343 6.343A9.966 9.966 0 0112 5c5 0 9.27 3.11 11 7.5a11.72 11.72 0 01-4.168 4.477M6.343 6.343L3 3m3.343 3.343l2.829 2.829m4.243 4.243L17.657 17.657M17.657 17.657L21 21m-4.343-4.343a3 3 0 01-4.243-4.243"
                      />
                    </svg>
                  ) : (
                    <svg
                      xmlns="http://www.w3.org/2000/svg"
                      className="h-5 w-5"
                      fill="none"
                      viewBox="0 0 24 24"
                      stroke="currentColor"
                      strokeWidth={2}
                    >
                      <path
                        strokeLinecap="round"
                        strokeLinejoin="round"
                        d="M15 12a3 3 0 11-6 0 3 3 0 016 0z"
                      />
                      <path
                        strokeLinecap="round"
                        strokeLinejoin="round"
                        d="M2.458 12C3.732 7.943 7.523 5 12 5c4.478 0 8.268 2.943 9.542 7-1.274 4.057-5.064 7-9.542 7-4.477 0-8.268-2.943-9.542-7z"
                      />
                    </svg>
                  )}
                </button>
              </div>
            </div>

            {/* Cargo */}
            <div className="flex flex-col gap-2">
              <label
                htmlFor="role"
                className="text-sm font-medium text-light"
              >
                Cargo
              </label>
              <select
                id="role"
                name="role"
                required
                value={form.role || ""}
                onChange={(e) => setForm((prev) => ({ ...prev, role: e.target.value }))}
                className="h-11 w-full rounded-md bg-light px-4 py-2.5 text-base text-dark-primary placeholder-gray outline-none transition-shadow focus:ring-2 focus:ring-green-accent focus:ring-offset-2 focus:ring-offset-dark-primary"
              >
                <option value="" disabled>Selecione um cargo</option>
                <option value="EXECUTIVO">Gestor</option>
                <option value="OPERADOR">Operador</option>
              </select>
            </div>

            <div className="flex w-full justify-center">
              <button
                type="submit"
                disabled={loading}
                className="h-11 w-2/3 rounded-md bg-green-accent px-6 py-2.5 text-base font-semibold text-dark-primary transition-all hover:opacity-90 focus:outline-none focus:ring-2 focus:ring-green-accent focus:ring-offset-2 focus:ring-offset-dark-primary active:scale-[0.98] disabled:cursor-not-allowed disabled:opacity-50"
              >
                {loading ? "Cadastrando..." : "Cadastrar"}
              </button>
            </div>
          </form>

          <div className="mt-8 w-full border-t border-dark-secondary" />

          <p className="mt-5 text-center text-sm text-green-accent">
            Já possui conta?{" "}
            <Link
              href="/login"
              className="font-semibold transition-opacity hover:opacity-80 focus:outline-none focus:ring-2 focus:ring-green-accent focus:ring-offset-2 focus:ring-offset-dark-primary rounded"
            >
              Faça login
            </Link>
          </p>
        </div>
      </div>
    </div>
  );
}
