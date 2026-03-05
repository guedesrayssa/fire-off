"use client";

import Image from "next/image";
import Link from "next/link";
import { useState } from "react";
import type { ChangeEvent, FormEvent } from "react";
import { login, saveToken, type LoginPayload } from "@/services/auth";

export default function LoginPage() {
  const [form, setForm] = useState<LoginPayload>({
    email: "",
    password: "",
    remember: false,
  });
  const [showPassword, setShowPassword] = useState(false);
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState("");

  function handleChange(e: ChangeEvent<HTMLInputElement>) {
    const { name, value, type, checked } = e.target;
    setForm((prev) => ({
      ...prev,
      [name]: type === "checkbox" ? checked : value,
    }));
  }

  async function handleSubmit(e: FormEvent) {
    e.preventDefault();
    setError("");
    setLoading(true);

    try {
      const res = await login(form);
      saveToken(res.token, form.remember);
      // TODO: redirecionar para /home após integração
      window.location.href = "/home";
    } catch (err: unknown) {
      setError(err instanceof Error ? err.message : "Erro ao realizar login");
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
        {/* Gradiente de transição */}
        <div className="pointer-events-none absolute inset-0 bg-gradient-to-r from-transparent via-transparent to-[var(--color-dark-primary)]" />
      </div>

      {/* Lado direito – formulário */}
      <div className="relative flex w-full flex-col items-center justify-center bg-[var(--color-dark-primary)] px-4 py-8 lg:w-1/2 lg:px-6">
        {/* Brilho decorativo */}
        <div className="pointer-events-none absolute -top-20 right-0 h-72 w-72 rounded-full bg-[var(--color-green-accent)] opacity-15 blur-[120px]" />

        <div className="z-10 w-full max-w-lg">
          {/* Logo */}
          <div className="mb-6 flex justify-center">
            <Image
              src="/logo-fireoff.svg"
              alt="FireOff"
              width={160}
              height={48}
              priority
            />
          </div>

          {/* Título */}
          <div className="mb-8 space-y-4 text-center">
            <h1 className="text-4xl font-semibold text-[var(--color-light)] lg:text-5xl">
              Seja Bem Vindo(a)
            </h1>
            <p className="text-base text-[var(--color-light)]/70 lg:text-lg">
              Por favor, faça login para continuar
            </p>
          </div>

          {/* Erro */}
          {error && (
            <div className="mb-6 rounded-lg bg-red-500/10 px-4 py-3 text-sm text-red-400">
              {error}
            </div>
          )}

          {/* Formulário */}
          <form onSubmit={handleSubmit} className="space-y-5">
            {/* Email */}
            <div>
              <label
                htmlFor="email"
                className="mb-3 block text-sm font-medium text-[var(--color-light)]"
              >
                Email
              </label>
              <div className="relative">
                <i className="lni lni-envelope absolute left-4 top-1/2 -translate-y-1/2 text-[var(--color-gray)]" />
                <input
                  id="email"
                  name="email"
                  type="email"
                  required
                  placeholder="Email@email.com"
                  value={form.email}
                  onChange={handleChange}
                  className="h-14 w-full rounded-lg bg-[var(--color-light)] px-5 pl-14 py-4 text-base text-[var(--color-dark-primary)] placeholder-[var(--color-gray)] outline-none focus:ring-2 focus:ring-[var(--color-green-accent)]"
                />
              </div>
            </div>

            {/* Senha */}
            <div>
              <label
                htmlFor="password"
                className="mb-3 block text-sm font-medium text-[var(--color-light)]"
              >
                Senha
              </label>
              <div className="relative">
                <i className="lni lni-lock absolute left-4 top-1/2 -translate-y-1/2 text-[var(--color-gray)]" />
                <input
                  id="password"
                  name="password"
                  type={showPassword ? "text" : "password"}
                  required
                  placeholder="Sua senha"
                  value={form.password}
                  onChange={handleChange}
                  className="h-14 w-full rounded-lg bg-[var(--color-light)] px-5 pl-14 py-4 pr-14 text-base text-[var(--color-dark-primary)] placeholder-[var(--color-gray)] outline-none focus:ring-2 focus:ring-[var(--color-green-accent)]"
                />
                <button
                  type="button"
                  onClick={() => setShowPassword((v) => !v)}
                  className="absolute right-4 top-1/2 -translate-y-1/2 text-lg text-[var(--color-gray)] hover:text-[var(--color-dark-primary)] transition-colors"
                  aria-label={showPassword ? "Ocultar senha" : "Mostrar senha"}
                >
                  <i
                    className={
                      showPassword ? "lni lni-eye-close" : "lni lni-eye"
                    }
                  />
                </button>
              </div>
            </div>

            {/* Lembrar + Esqueceu */}
            <div className="mt-5 flex items-center justify-between">
              <label className="flex items-center gap-2 text-sm text-[var(--color-light)]">
                <input
                  name="remember"
                  type="checkbox"
                  checked={form.remember}
                  onChange={handleChange}
                  className="h-4 w-4 rounded border-[1.5px] border-[var(--color-gray)] bg-transparent accent-[var(--color-green-accent)] cursor-pointer"
                />
                Lembrar
              </label>
              <Link
                href="#"
                className="text-sm font-medium text-[var(--color-green-accent)] hover:opacity-80 transition-opacity"
              >
                Esqueceu a senha?
              </Link>
            </div>

            {/* Botão */}
            <div className="mt-6 flex justify-center">
              <button
                type="submit"
                disabled={loading}
                className="h-12 w-2/3 rounded-lg bg-[var(--color-green-accent)] px-8 py-3 text-base font-semibold text-[var(--color-dark-primary)] transition-all hover:opacity-90 hover:shadow-lg active:scale-95 disabled:opacity-50 disabled:cursor-not-allowed"
              >
                {loading ? "Entrando..." : "Log In"}
              </button>
            </div>
          </form>

          {/* Divider */}
          <div className="mt-6 border-t border-[var(--color-dark-secondary)]" />

          {/* Link para cadastro */}
          <p className="text-center text-sm text-[var(--color-green-accent)]">
            Não possui conta?{" "}
            <Link
              href="/register"
              className="font-semibold hover:opacity-80 transition-opacity"
            >
              Cadastre-se
            </Link>
          </p>
        </div>
      </div>
    </div>
  );
}
