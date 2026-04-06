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
  role?: string;
}

export interface AuthResponse {
  accessToken: string;
  refreshToken?: string;
  user: {
    id: string;
    name: string;
    email: string;
    role?: string;
  };
}

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || "";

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

export async function register(payload: RegisterPayload): Promise<AuthResponse> {
  const { confirmPassword, ...restPayload } = payload;
  const response = await fetch(`${API_BASE_URL}/auth/register`, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ ...restPayload, role: payload.role || "OPERADOR" }),
  });

  if (!response.ok) {
    const error = await response.json().catch(() => ({}));
    throw new Error(error.message || "Erro ao realizar cadastro");
  }

  return response.json();
}

export function saveToken(token: string, remember: boolean = false): void {
  // Clear both storages first to avoid stale token issues
  localStorage.removeItem("auth_token");
  sessionStorage.removeItem("auth_token");

  if (remember) {
    localStorage.setItem("auth_token", token);
  } else {
    sessionStorage.setItem("auth_token", token);
  }
}

export function getToken(): string | null {
  return localStorage.getItem("auth_token") || sessionStorage.getItem("auth_token");
}

export function removeToken(): void {
  localStorage.removeItem("auth_token");
  sessionStorage.removeItem("auth_token");
}

export function handleUnauthorized(): void {
  removeToken();
  if (typeof window !== 'undefined') {
    window.location.href = '/login';
  }
}

export function checkUnauthorized(response: Response): boolean {
  if (response.status === 401 || response.status === 403) {
    handleUnauthorized();
    return true;
  }
  return false;
}

export interface User {
  id: string;
  name: string;
  email: string;
  role?: string;
}

export async function getMe(): Promise<User> {
  const token = getToken();
  const response = await fetch(`${API_BASE_URL}/users/me`, {
    method: "GET",
    headers: {
      "Content-Type": "application/json",
      ...(token && { Authorization: `Bearer ${token}` }),
    },
  });

  if (!response.ok) {
    const error = await response.json().catch(() => ({}));
    throw new Error(error.message || "Erro ao buscar dados do usuario");
  }

  return response.json();
}

export async function updateProfile(name: string): Promise<User> {
  const token = getToken();
  const response = await fetch(`${API_BASE_URL}/users/me/profile`, {
    method: "PUT",
    headers: {
      "Content-Type": "application/json",
      ...(token && { Authorization: `Bearer ${token}` }),
    },
    body: JSON.stringify({ name }),
  });

  if (!response.ok) {
    const error = await response.json().catch(() => ({}));
    throw new Error(error.message || "Erro ao atualizar nome");
  }

  return response.json();
}

export async function updateEmail(email: string): Promise<User> {
  const token = getToken();
  const response = await fetch(`${API_BASE_URL}/users/me/email`, {
    method: "PUT",
    headers: {
      "Content-Type": "application/json",
      ...(token && { Authorization: `Bearer ${token}` }),
    },
    body: JSON.stringify({ email }),
  });

  if (!response.ok) {
    const error = await response.json().catch(() => ({}));
    throw new Error(error.message || "Erro ao atualizar email");
  }

  return response.json();
}

export async function updatePassword(currentPassword: string, newPassword: string): Promise<void> {
  const token = getToken();
  const response = await fetch(`${API_BASE_URL}/users/me/password`, {
    method: "PUT",
    headers: {
      "Content-Type": "application/json",
      ...(token && { Authorization: `Bearer ${token}` }),
    },
    body: JSON.stringify({ currentPassword, newPassword }),
  });

  if (!response.ok) {
    const error = await response.json().catch(() => ({}));
    throw new Error(error.message || "Erro ao atualizar senha");
  }
}
