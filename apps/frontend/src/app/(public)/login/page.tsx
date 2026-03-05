"use client";

import Image from "next/image";
import Link from "next/link";
import { useState } from "react";
import type { ChangeEvent, SyntheticEvent } from "react";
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

  async function handleSubmit(e: SyntheticEvent<HTMLFormElement>) {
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
        <div className="pointer-events-none absolute inset-0 bg-linear-to-r from-transparent via-transparent to-dark-primary" />
      </div>

      {/* Lado direito – formulário */}
      <div className="relative flex w-full flex-col items-center justify-center bg-dark-primary px-4 py-8 lg:w-1/2 lg:px-6">
        {/* Brilho decorativo */}
        <div className="pointer-events-none absolute -top-20 right-0 h-72 w-72 rounded-full bg-green-accent opacity-15 blur-[120px]" />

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
            <h1 className="text-4xl font-semibold text-light lg:text-5xl">
              Seja Bem Vindo(a)
            </h1>
            <p className="text-base text-light/70 lg:text-lg">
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
                className="mb-3 block text-sm font-medium text-light"
              >
                Email
              </label>
              <div className="relative">
                <i className="lni lni-envelope absolute left-4 top-1/2 -translate-y-1/2 text-gray" />
                <input
                  id="email"
                  name="email"
                  type="email"
                  required
                  placeholder="Email@email.com"
                  value={form.email}
                  onChange={handleChange}
                  className="h-14 w-full rounded-lg bg-light px-5 py-4 pl-14 text-base text-dark-primary placeholder-gray outline-none focus:ring-2 focus:ring-green-accent"
                />
              </div>
            </div>

            {/* Senha */}
            <div>
              <label
                htmlFor="password"
                className="mb-3 block text-sm font-medium text-light"
              >
                Senha
              </label>
              <div className="relative">
                <i className="lni lni-lock absolute left-4 top-1/2 -translate-y-1/2 text-gray" />
                <input
                  id="password"
                  name="password"
                  type={showPassword ? "text" : "password"}
                  required
                  placeholder="Sua senha"
                  value={form.password}
                  onChange={handleChange}
                  className="h-14 w-full rounded-lg bg-light px-5 py-4 pl-14 pr-14 text-base text-dark-primary placeholder-gray outline-none focus:ring-2 focus:ring-green-accent"
                />
                <button
                  type="button"
                  onClick={() => setShowPassword((v) => !v)}
                  className="absolute right-4 top-1/2 -translate-y-1/2 text-lg text-gray transition-colors hover:text-dark-primary"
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
              <label className="flex items-center gap-2 text-sm text-light">
                <input
                  name="remember"
                  type="checkbox"
                  checked={form.remember}
                  onChange={handleChange}
                  className="h-4 w-4 cursor-pointer rounded border-[1.5px] border-gray bg-transparent accent-green-accent"
                />
                Lembrar
              </label>
              <Link
                href="#"
                className="text-sm font-medium text-green-accent transition-opacity hover:opacity-80"
              >
                Esqueceu a senha?
              </Link>
            </div>

            {/* Botão */}
            <div className="mt-6 flex justify-center">
              <button
                type="submit"
                disabled={loading}
                className="h-12 w-2/3 rounded-lg bg-green-accent px-8 py-3 text-base font-semibold text-dark-primary transition-all hover:opacity-90 hover:shadow-lg active:scale-95 disabled:cursor-not-allowed disabled:opacity-50"
              >
                {loading ? "Entrando..." : "Log In"}
              </button>
            </div>
          </form>

          {/* Divider */}
          <div className="mt-6 border-t border-dark-secondary" />

          {/* Link para cadastro */}
          <p className="text-center text-sm text-green-accent">
            Não possui conta?{" "}
            <Link
              href="/register"
              className="font-semibold transition-opacity hover:opacity-80"
            >
              Cadastre-se
            </Link>
          </p>
        </div>
      </div>
    </div>
  );
}
