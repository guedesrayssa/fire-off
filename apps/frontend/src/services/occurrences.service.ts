import { OccurrenceRequestDTO, OccurrencesResponseDTO } from '@/types/occurrences';

const API_URL = process.env.NEXT_PUBLIC_APi_URL;

export const occurrencesService = {

  async findAll(): Promise<OccurrencesResponseDTO[]> {
    const response = await fetch(`${API_URL}/incidents`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
      },
      cache: 'no-store', // a lista sempre esteja atualizada
    });

    if (!response.ok) throw new Error('Falha ao buscar ocorrências no Java');

    return response.json();
  },

  async findById(id: number): Promise<OccurrencesResponseDTO> {
    const response = await fetch(`${API_URL}/incidents/${id}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
      },
      cache: 'no-store', // a lista sempre esteja atualizada
    });

    if (!response.ok) throw new Error('Falha ao buscar ocorrências por id no Java');

    return response.json();
  },

  async findByStatus(status: string): Promise<OccurrencesResponseDTO> {
    const response = await fetch(`${API_URL}/incidents/status/${status}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
      },
      cache: 'no-store', // a lista sempre esteja atualizada
    });

    if (!response.ok) throw new Error('Falha ao buscar ocorrências por status no Java');

    return response.json();
  },

  async findAllActive(): Promise<OccurrencesResponseDTO[]> {
    const response = await fetch(`${API_URL}/incidents/active`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
      },
      cache: 'no-store', // a lista sempre esteja atualizada
    });

    if (!response.ok) throw new Error('Falha ao buscar ocorrências ativas no Java');

    return response.json();
  },

  async findNearby(latitude: number, longitude: number, radiusMeters: number): Promise<OccurrencesResponseDTO[]> {
    const params = new URLSearchParams({
      latitude: latitude.toString(),
      longitude: longitude.toString(),
      radiusMetes: radiusMeters.toString(),
    });

    const response = await fetch(`${API_URL}/incidents/nearby?${params.toString()}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
      },
      cache: 'no-store', // a lista sempre esteja atualizada
    });

    if (!response.ok) throw new Error('Falha ao buscar ocorrências dentro de um raio no Java');

    return response.json();
  },

  async create(request: OccurrenceRequestDTO, userId: string): Promise<OccurrenceRequestDTO[]> {
    const response = await fetch(`${API_URL}/incidents`, {
      method: 'POST',
      headers: {
        'X-User-Id': userId,
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(request),
      cache: 'no-store', // a lista sempre esteja atualizada
    });

    if (!response.ok) throw new Error('Falha ao criar ocorrência no Java');

    return response.json();
  },

  async confirm(id: number, userId: string): Promise<OccurrenceRequestDTO[]> {
    const response = await fetch(`${API_URL}/incidents/${id}/confirm`, {
      method: 'PUT',
      headers: {
        'X-User-Id': userId,
        'Content-Type': 'application/json',
      },
      cache: 'no-store', // a lista sempre esteja atualizada
    });

    if (!response.ok) throw new Error('Falha ao confirmar ocorrência no Java');

    return response.json();
  },

  async solve(id: number, userId: string): Promise<OccurrenceRequestDTO[]> {
    const response = await fetch(`${API_URL}/incidents/${id}/solve`, {
      method: 'PUT',
      headers: {
        'X-User-Id': userId,
        'Content-Type': 'application/json',
      },
      cache: 'no-store', // a lista sempre esteja atualizada
    });

    if (!response.ok) throw new Error('Falha ao resolver ocorrência no Java');

    return response.json();
  },

  async delete(id: number): Promise<OccurrenceRequestDTO[]> {
    const response = await fetch(`${API_URL}/incidents/${id}`, {
      method: 'DELETE',
      headers: {
        'Content-Type': 'application/json',
      },
      cache: 'no-store', // a lista sempre esteja atualizada
    });

    if (!response.ok) throw new Error('Falha ao excluir ocorrência no Java');

    return response.json();
  },
};
