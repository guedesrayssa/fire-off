import { BaseStationResponseDTO, CreateBaseStationRequestDTO } from '@/types';
import { getToken } from './auth';

const API_URL = `${process.env.NEXT_PUBLIC_API_URL}/bases`;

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

export const baseService = {

  async findAll(): Promise<BaseStationResponseDTO[]> {
    const response = await fetch(API_URL, {
      method: 'GET',
      headers: getHeaders(),
      cache: 'no-store',
    });

    if (!response.ok) throw new Error('Falha ao carregar bases do Java');

    return response.json();
  },

  async findById(id: string): Promise<BaseStationResponseDTO> {
    const response = await fetch(`${API_URL}/${id}`, {
      method: 'GET',
      headers: getHeaders(),
      cache: 'no-store',
    });

    if (!response.ok) throw new Error('Falha ao buscar base no Java');

    return response.json();
  },

  async create(request: CreateBaseStationRequestDTO): Promise<BaseStationResponseDTO> {
    const response = await fetch(API_URL, {
      method: 'POST',
      headers: getHeaders(),
      body: JSON.stringify(request),
      cache: 'no-store',
    });

    if (!response.ok) throw new Error('Falha ao criar base no Java');

    return response.json();
  },
};
