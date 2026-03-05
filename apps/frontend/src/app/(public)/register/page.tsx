"use client";

import Image from "next/image";
import Link from "next/link";
import { useState, type FormEvent } from "react";
import { register, saveToken, type RegisterPayload } from "@/services/auth";

export default function RegisterPage() {
  const [form, setForm] = useState<RegisterPayload>({
    name: "",
    email: "",
    password: "",
    confirmPassword: "",
  });
  const [showPassword, setShowPassword] = useState(false);
  const [showConfirm, setShowConfirm] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  function handleChange(e: React.ChangeEvent<HTMLInputElement>) {
    const { name, value } = e.target;
    setForm((prev) => ({ ...prev, [name]: value }));
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError("");

    if (form.password !== form.confirmPassword) {
      setError("As senhas não coincidem");
      return;
    }

    setLoading(true);

    try {
      const res = await register(form);
      saveToken(res.token);
      // TODO: redirecionar para /home após integração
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
    <div className="flex min-h-screen w-full">
      {/* Lado esquerdo – imagem */}
      <div className="relative hidden w-1/2 lg:block">
        <Image
          src="/beautiful-natural-landscape.jpg"
          alt="Paisagem florestal"
          fill
          priority
          className="object-cover"
        />
        <div className="pointer-events-none absolute inset-0 bg-gradient-to-r from-transparent via-transparent to-[var(--color-dark-primary)]" />
      </div>

      {/* Lado direito – formulário */}
      <div className="relative flex w-full flex-col items-center justify-center bg-[var(--color-dark-primary)] px-6 py-12 lg:w-1/2">
        {/* Brilho decorativo */}
        <div className="pointer-events-none absolute -top-20 right-0 h-72 w-72 rounded-full bg-[var(--color-green-accent)] opacity-15 blur-[120px]" />

        <div className="z-10 w-full max-w-md space-y-8">
          {/* Logo */}
          <div className="flex justify-center">
            <Image
              src="/logo-fireoff.svg"
              alt="FireOff"
              width={160}
              height={48}
              priority
            />
          </div>

          {/* Título */}
          <div className="text-center">
            <h1 className="text-3xl font-semibold italic text-[var(--color-light)]">
              Crie sua conta
            </h1>
            <p className="mt-2 text-sm text-[var(--color-light)]/60">
              Preencha os dados abaixo para se cadastrar
            </p>
          </div>

          {/* Erro */}
          {error && (
            <div className="rounded-lg bg-red-500/10 px-4 py-3 text-sm text-red-400">
              {error}
            </div>
          )}

          {/* Formulário */}
          <form onSubmit={handleSubmit} className="space-y-5">
            {/* Nome */}
            <div className="space-y-1.5">
              <label
                htmlFor="name"
                className="block text-sm font-medium text-[var(--color-light)]"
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
                className="w-full rounded-full bg-[var(--color-light)] px-5 py-3 text-sm text-[var(--color-dark-primary)] placeholder-[var(--color-gray)] outline-none focus:ring-2 focus:ring-[var(--color-green-accent)]"
              />
            </div>

            {/* Email */}
            <div className="space-y-1.5">
              <label
                htmlFor="email"
                className="block text-sm font-medium text-[var(--color-light)]"
              >
                Email
              </label>
              <input
                id="email"
                name="email"
                type="email"
                required
                placeholder="Email@email.com"
                value={form.email}
                onChange={handleChange}
                className="w-full rounded-full bg-[var(--color-light)] px-5 py-3 text-sm text-[var(--color-dark-primary)] placeholder-[var(--color-gray)] outline-none focus:ring-2 focus:ring-[var(--color-green-accent)]"
              />
            </div>

            {/* Senha */}
            <div className="space-y-1.5">
              <label
                htmlFor="password"
                className="block text-sm font-medium text-[var(--color-light)]"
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
                  className="w-full rounded-full bg-[var(--color-light)] px-5 py-3 pr-12 text-sm text-[var(--color-dark-primary)] placeholder-[var(--color-gray)] outline-none focus:ring-2 focus:ring-[var(--color-green-accent)]"
                />
                <button
                  type="button"
                  onClick={() => setShowPassword((v) => !v)}
                  className="absolute right-4 top-1/2 -translate-y-1/2 text-[var(--color-gray)] hover:text-[var(--color-dark-primary)]"
                  aria-label={showPassword ? "Ocultar senha" : "Mostrar senha"}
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

            {/* Confirmar Senha */}
            <div className="space-y-1.5">
              <label
                htmlFor="confirmPassword"
                className="block text-sm font-medium text-[var(--color-light)]"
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
                  className="w-full rounded-full bg-[var(--color-light)] px-5 py-3 pr-12 text-sm text-[var(--color-dark-primary)] placeholder-[var(--color-gray)] outline-none focus:ring-2 focus:ring-[var(--color-green-accent)]"
                />
                <button
                  type="button"
                  onClick={() => setShowConfirm((v) => !v)}
                  className="absolute right-4 top-1/2 -translate-y-1/2 text-[var(--color-gray)] hover:text-[var(--color-dark-primary)]"
                  aria-label={showConfirm ? "Ocultar senha" : "Mostrar senha"}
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

            {/* Botão */}
            <button
              type="submit"
              disabled={loading}
              className="w-full rounded-full bg-[var(--color-green-accent)] py-3 text-sm font-semibold text-[var(--color-dark-primary)] transition-opacity hover:opacity-90 disabled:opacity-50"
            >
              {loading ? "Cadastrando..." : "Cadastrar"}
            </button>
          </form>

          {/* Divider */}
          <div className="border-t border-[var(--color-dark-secondary)]" />

          {/* Link para login */}
          <p className="text-center text-sm text-[var(--color-green-accent)]">
            Já possui conta?{" "}
            <Link href="/login" className="font-semibold hover:underline">
              Faça login
            </Link>
          </p>
        </div>
      </div>
    </div>
  );
}
