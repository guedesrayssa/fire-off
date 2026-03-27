import {
  BaseStationResponseDTO,
  CreateBaseStationRequestDTO,
} from '@/types/base-station';
import { getToken, checkUnauthorized } from './auth';

const API_URL = process.env.NEXT_PUBLIC_API_URL;

function getHeaders(customHeaders: Record<string, string> = {}) {
  const headers: Record<string, string> = {
    'Content-Type': 'application/json',
    ...customHeaders,
  };

  if (typeof window !== 'undefined') {
    const token = getToken();
    if (token) {
      headers['Authorization'] = `Bearer ${token}`;
    }
  }
  return headers;
}

export const baseStationService = {
  async findAll(): Promise<BaseStationResponseDTO[]> {
    const response = await fetch(`${API_URL}/bases`, {
      method: 'GET',
      headers: getHeaders(),
      cache: 'no-store',
    });

    if (checkUnauthorized(response)) return [];
    if (!response.ok) throw new Error('Falha ao buscar bases');

    return response.json();
  },

  async create(
    request: CreateBaseStationRequestDTO,
  ): Promise<BaseStationResponseDTO> {
    const response = await fetch(`${API_URL}/bases`, {
      method: 'POST',
      headers: getHeaders(),
      body: JSON.stringify(request),
      cache: 'no-store',
    });

    if (checkUnauthorized(response)) throw new Error('Não autorizado');
    if (!response.ok) throw new Error('Falha ao criar base');

    return response.json();
  },

  async delete(id: string): Promise<void> {
    const response = await fetch(`${API_URL}/bases/${id}`, {
      method: 'DELETE',
      headers: getHeaders(),
      cache: 'no-store',
    });

    if (checkUnauthorized(response)) return;
    if (!response.ok) {
      const errorData = await response.json().catch(() => ({}));
      throw new Error(errorData.message || 'Falha ao excluir base');
    }
  },
};
