// ============================================================
// Auth Service - Stub para integração futura com a API
// ============================================================
// Quando o backend estiver pronto, basta substituir as
// implementações abaixo pelas chamadas reais (fetch/axios).
// ============================================================

export interface LoginPayload {
  email: string;
  password: string;
  remember?: boolean;
}

export interface RegisterPayload {
  name: string;
  email: string;
  password: string;
  confirmPassword: string;
}

export interface AuthResponse {
  token: string;
  user: {
    id: string;
    name: string;
    email: string;
  };
}

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || "http://localhost:8080";

/**
 * Realiza o login do usuário.
 * TODO: Substituir pelo endpoint real do backend.
 */
export async function login(payload: LoginPayload): Promise<AuthResponse> {
  const response = await fetch(`${API_BASE_URL}/auth/login`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  });

  if (!response.ok) {
    const error = await response.json().catch(() => ({}));
    throw new Error(error.message || "Erro ao realizar login");
  }

  return response.json();
}

/**
 * Realiza o cadastro de um novo usuário.
 * TODO: Substituir pelo endpoint real do backend.
 */
export async function register(payload: RegisterPayload): Promise<AuthResponse> {
  const response = await fetch(`${API_BASE_URL}/auth/register`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload),
  });

  if (!response.ok) {
    const error = await response.json().catch(() => ({}));
    throw new Error(error.message || "Erro ao realizar cadastro");
  }

  return response.json();
}

/**
 * Salva o token de autenticação.
 */
export function saveToken(token: string, remember: boolean = false): void {
  if (remember) {
    localStorage.setItem("auth_token", token);
  } else {
    sessionStorage.setItem("auth_token", token);
  }
}

/**
 * Recupera o token de autenticação.
 */
export function getToken(): string | null {
  return localStorage.getItem("auth_token") || sessionStorage.getItem("auth_token");
}

/**
 * Remove o token de autenticação (logout).
 */
export function removeToken(): void {
  localStorage.removeItem("auth_token");
  sessionStorage.removeItem("auth_token");
}
