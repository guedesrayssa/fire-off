import { CreateResourceRequestDTO, ResourceResponseDTO, UpdateResourceStatusDTO } from '@/types';
import { getToken } from './auth';

const API_URL = `${process.env.NEXT_PUBLIC_API_URL}/resources`;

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

export const resourceService = {
  async findAll(): Promise<ResourceResponseDTO[]> {
    const response = await fetch(API_URL, {
      method: 'GET',
      headers: getHeaders(),
      cache: 'no-store',
    });

    if (!response.ok) throw new Error('Falha ao carregar recursos do Java');

    return response.json();
  },

  async findById(id: string): Promise<ResourceResponseDTO> {
    const response = await fetch(`${API_URL}/${id}`, {
      method: 'GET',
      headers: getHeaders(),
      cache: 'no-store',
    });

    if (!response.ok) throw new Error('Falha ao buscar recurso no Java');

    return response.json();
  },

  async findByBaseStation(baseId: string): Promise<ResourceResponseDTO[]> {
    const response = await fetch(`${API_URL}/base/${baseId}`, {
      method: 'GET',
      headers: getHeaders(),
      cache: 'no-store',
    });

    if (!response.ok) throw new Error('Falha ao carregar recursos da base no Java');

    return response.json();
  },

  async findAvailable(): Promise<ResourceResponseDTO[]> {
    const response = await fetch(`${API_URL}/available`, {
      method: 'GET',
      headers: getHeaders(),
      cache: 'no-store',
    });

    if (!response.ok) throw new Error('Falha ao carregar recursos disponíveis no Java');

    return response.json();
  },

  async create(request: CreateResourceRequestDTO): Promise<ResourceResponseDTO> {
    const response = await fetch(API_URL, {
      method: 'POST',
      headers: getHeaders(),
      body: JSON.stringify(request),
      cache: 'no-store',
    });

    if (!response.ok) throw new Error('Falha ao criar recurso no Java');

    return response.json();
  },

  async updateStatus(id: string, request: UpdateResourceStatusDTO): Promise<ResourceResponseDTO> {
    const response = await fetch(`${API_URL}/${id}/status`, {
      method: 'PATCH',
      headers: getHeaders(),
      body: JSON.stringify(request),
      cache: 'no-store',
    });

    if (!response.ok) throw new Error('Falha ao atualizar status do recurso no Java');

    return response.json();
  },
};
