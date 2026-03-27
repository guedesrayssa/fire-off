import {
  AllocationSuggestionDTO,
  AcceptAllocationRequestDTO,
  AllocateManuallyRequestDTO,
  AllocationDecisionDTO,
} from '@/types';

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

export const allocationService = {
  async getSuggestions(
    incidentId: string,
  ): Promise<AllocationSuggestionDTO[]> {
    const response = await fetch(`${API_URL}/incidents/${incidentId}/suggestions`, {
      method: 'GET',
      headers: getHeaders(),
      cache: 'no-store',
    });

    if (checkUnauthorized(response)) return [];
    if (!response.ok)
      throw new Error('Falha ao buscar sugestões de alocação no Java');

    return response.json();
  },

  async acceptSuggestion(
    incidentId: string,
    payload: AcceptAllocationRequestDTO,
    userId?: string,
  ): Promise<AllocationDecisionDTO[]> {
    const headers = getHeaders(userId ? { 'X-User-Id': userId } : {});

    const response = await fetch(`${API_URL}/incidents/${incidentId}/accept`, {
      method: 'POST',
      headers,
      body: JSON.stringify(payload),
      cache: 'no-store',
    });

    if (checkUnauthorized(response)) throw new Error('Não autorizado');
    if (!response.ok) {
      const respError = await response.text();
      console.error('Falha ao aceitar sugestão:', response.status, respError);
      throw new Error(`Falha ao aceitar sugestão (HTTP ${response.status})`);
    }

    return response.json();
  },

  async acceptAllSuggestions(
    incidentId: string,
    userId?: string,
  ): Promise<AllocationDecisionDTO[]> {
    const headers = getHeaders(userId ? { 'X-User-Id': userId } : {});

    const response = await fetch(`${API_URL}/incidents/${incidentId}/accept-all`, {
      method: 'POST',
      headers,
      cache: 'no-store',
    });

    if (checkUnauthorized(response)) throw new Error('Não autorizado');
    if (!response.ok) {
      const respError = await response.text();
      console.error('Falha ao aceitar todas as sugestões:', response.status, respError);
      throw new Error(`Falha ao aceitar sugestões (HTTP ${response.status})`);
    }

    return response.json();
  },

  async allocateManually(
    incidentId: string,
    payload: AllocateManuallyRequestDTO,
    userId?: string,
  ): Promise<AllocationDecisionDTO[]> {
    const headers = getHeaders(userId ? { 'X-User-Id': userId } : {});
    
    const response = await fetch(`${API_URL}/incidents/${incidentId}/allocate`, {
      method: 'POST',
      headers,
      body: JSON.stringify(payload),
      cache: 'no-store',
    });

    if (checkUnauthorized(response)) throw new Error('Não autorizado');
    if (!response.ok) {
      const respError = await response.text();
      console.error('Falha ao alocar manualmente:', response.status, respError);
      throw new Error(`Falha ao alocar manualmente (HTTP ${response.status})`);
    }

    return response.json();
  },
};
