import {
  ProductiveUnitResponseDTO,
  CreateProductiveUnitRequestDTO,
} from '@/types/productive-unit';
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

export const productiveUnitService = {
  async findAll(): Promise<ProductiveUnitResponseDTO[]> {
    const response = await fetch(`${API_URL}/productive-units`, {
      method: 'GET',
      headers: getHeaders(),
      cache: 'no-store',
    });

    if (checkUnauthorized(response)) return [];
    if (!response.ok) throw new Error('Falha ao buscar unidades produtivas');

    return response.json();
  },

  async create(
    request: CreateProductiveUnitRequestDTO,
  ): Promise<ProductiveUnitResponseDTO> {
    const response = await fetch(`${API_URL}/productive-units`, {
      method: 'POST',
      headers: getHeaders(),
      body: JSON.stringify(request),
      cache: 'no-store',
    });

    if (checkUnauthorized(response)) throw new Error('Não autorizado');
    if (!response.ok) throw new Error('Falha ao criar unidade produtiva');

    return response.json();
  },

  async delete(id: string): Promise<void> {
    const response = await fetch(`${API_URL}/productive-units/${id}`, {
      method: 'DELETE',
      headers: getHeaders(),
      cache: 'no-store',
    });

    if (checkUnauthorized(response)) return;
    if (!response.ok) throw new Error('Falha ao excluir unidade produtiva');
  },
};
