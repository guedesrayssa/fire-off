import {
  CreateIncidentRequestDTO,
  UpdateIncidentRequestDTO,
  IncidentResponseDTO,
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

export const incidentService = {
  async findAll(): Promise<IncidentResponseDTO[]> {
    const response = await fetch(`${API_URL}/incidents`, {
      method: 'GET',
      headers: getHeaders(),
      cache: 'no-store',
    });

    if (checkUnauthorized(response)) return [];
    if (!response.ok) throw new Error('Falha ao buscar ocorrências no Java');

    return response.json();
  },

  async findById(id: string): Promise<IncidentResponseDTO> {
    const response = await fetch(`${API_URL}/incidents/${id}`, {
      method: 'GET',
      headers: getHeaders(),
      cache: 'no-store',
    });

    if (checkUnauthorized(response)) throw new Error('Não autorizado');
    if (!response.ok)
      throw new Error('Falha ao buscar incidentes por id no Java');

    return response.json();
  },

  async findByStatus(status: string): Promise<IncidentResponseDTO[]> {
    const response = await fetch(`${API_URL}/incidents/status/${status}`, {
      method: 'GET',
      headers: getHeaders(),
      cache: 'no-store',
    });

    if (checkUnauthorized(response)) return [];
    if (!response.ok)
      throw new Error('Falha ao buscar ocorrências por status no Java');

    return response.json();
  },

  async findAllActive(): Promise<IncidentResponseDTO[]> {
    const response = await fetch(`${API_URL}/incidents/active`, {
      method: 'GET',
      headers: getHeaders(),
      cache: 'no-store',
    });

    if (checkUnauthorized(response)) return [];
    if (!response.ok)
      throw new Error('Falha ao buscar ocorrências ativas no Java');

    return response.json();
  },

  async findNearby(
    latitude: number,
    longitude: number,
    radiusMeters: number,
    filterByStatus: boolean = false,
    status?: string[],
  ): Promise<IncidentResponseDTO[]> {
    const params = new URLSearchParams({
      latitude: latitude.toString(),
      longitude: longitude.toString(),
      radiusMeters: radiusMeters.toString(),
      filterByStatus: filterByStatus.toString(),
    });

    if (status && status.length > 0) {
      status.forEach((s) => params.append('status', s));
    }

    const response = await fetch(
      `${API_URL}/incidents/nearby?${params.toString()}`,
      {
        method: 'GET',
        headers: getHeaders(),
        cache: 'no-store',
      },
    );

    if (checkUnauthorized(response)) return [];
    if (!response.ok)
      throw new Error('Falha ao buscar ocorrências dentro de um raio no Java');

    return response.json();
  },

  async create(
    request: CreateIncidentRequestDTO,
    userId?: string,
  ): Promise<IncidentResponseDTO> {
    const headers = getHeaders();
    if (userId) {
      headers['X-User-Id'] = userId;
    }

    const response = await fetch(`${API_URL}/incidents`, {
      method: 'POST',
      headers,
      body: JSON.stringify(request),
      cache: 'no-store',
    });

    if (checkUnauthorized(response)) throw new Error('Não autorizado');
    if (!response.ok) {
      const respError = await response.text();
      console.error(
        'Falha ao criar ocorrência no Java HTTP:',
        response.status,
        respError,
      );
      throw new Error(
        `Falha ao criar ocorrência no Java (HTTP ${response.status})`,
      );
    }

    return response.json();
  },

  async update(
    id: string,
    request: UpdateIncidentRequestDTO,
  ): Promise<IncidentResponseDTO> {
    const response = await fetch(`${API_URL}/incidents/${id}`, {
      method: 'PUT',
      headers: getHeaders(),
      body: JSON.stringify(request),
      cache: 'no-store',
    });

    if (checkUnauthorized(response)) throw new Error('Não autorizado');
    if (!response.ok) throw new Error('Falha ao atualizar ocorrência no Java');

    return response.json();
  },

  async updateStatus(id: string, status: string): Promise<IncidentResponseDTO> {
    const response = await fetch(`${API_URL}/incidents/${id}/status`, {
      method: 'PATCH',
      headers: getHeaders(),
      body: JSON.stringify({ status }),
      cache: 'no-store',
    });

    if (checkUnauthorized(response)) throw new Error('Não autorizado');
    if (!response.ok)
      throw new Error('Falha ao atualizar status da ocorrência no Java');

    return response.json();
  },

  async confirm(id: string, userId?: string): Promise<IncidentResponseDTO> {
    const headers = getHeaders(userId ? { 'X-User-Id': userId } : {});
    const response = await fetch(`${API_URL}/incidents/${id}/confirm`, {
      method: 'POST',
      headers,
      body: JSON.stringify({}),
      cache: 'no-store',
    });

    if (checkUnauthorized(response)) throw new Error('Não autorizado');
    if (!response.ok) {
      const errBody = await response.json().catch(() => ({}));
      const msg = errBody?.message || `HTTP ${response.status}`;
      throw new Error(`Falha ao confirmar ocorrência: ${msg}`);
    }

    return response.json();
  },

  async solve(id: string, userId?: string): Promise<IncidentResponseDTO> {
    const headers = getHeaders(userId ? { 'X-User-Id': userId } : {});
    const response = await fetch(`${API_URL}/incidents/${id}/solve`, {
      method: 'POST',
      headers,
      body: JSON.stringify({}),
      cache: 'no-store',
    });

    if (checkUnauthorized(response)) throw new Error('Não autorizado');
    if (!response.ok) throw new Error('Falha ao resolver ocorrência no Java');

    return response.json();
  },

  async recalculateRisk(id: string): Promise<IncidentResponseDTO> {
    const response = await fetch(
      `${API_URL}/incidents/${id}/recalculate-risk`,
      {
        method: 'POST',
        headers: getHeaders(),
        cache: 'no-store',
      },
    );

    if (!response.ok) throw new Error('Falha ao recalcular risco no Java');

    return response.json();
  },

  async delete(id: string): Promise<void> {
    const response = await fetch(`${API_URL}/incidents/${id}`, {
      method: 'DELETE',
      headers: getHeaders(),
      cache: 'no-store',
    });

    if (checkUnauthorized(response)) return;
    if (!response.ok) throw new Error('Falha ao excluir ocorrência no Java');
  },

  async getSuggestions(incidentId: string): Promise<any[]> {
    const response = await fetch(`${API_URL}/incidents/${incidentId}/suggestions`, {
      method: 'GET',
      headers: getHeaders(),
      cache: 'no-store',
    });

    if (checkUnauthorized(response)) return [];
    if (!response.ok) throw new Error('Falha ao buscar sugestões');
    return response.json();
  },

  async acceptSuggestion(incidentId: string, suggestionId: string, userId: string): Promise<void> {
    const response = await fetch(`${API_URL}/incidents/${incidentId}/accept`, {
      method: 'POST',
      headers: getHeaders({ 'X-User-Id': userId }),
      body: JSON.stringify({ suggestionId }),
      cache: 'no-store',
    });

    if (checkUnauthorized(response)) return;
    if (!response.ok) {
      const err = await response.json().catch(() => ({}));
      throw new Error(err.message || 'Falha ao aceitar sugestão');
    }
  },
};
