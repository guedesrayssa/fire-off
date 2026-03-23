import { IncidentRequestDTO, UpdateIncidentRequestDTO, IncidentResponseDTO } from '@/types/incident';

const API_URL = process.env.NEXT_PUBLIC_APi_URL;

export const incidentService = {
  async findAll(): Promise<IncidentResponseDTO[]> {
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

  async findById(id: string): Promise<IncidentResponseDTO> {
    const response = await fetch(`${API_URL}/incidents/${id}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
      },
      cache: 'no-store',
    });

    if (!response.ok) throw new Error('Falha ao buscar incidentes por id no Java');

    return response.json();
  },

  async findByStatus(status: string): Promise<IncidentResponseDTO[]> {
    const response = await fetch(`${API_URL}/incidents/status/${status}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
      },
      cache: 'no-store',
    });

    if (!response.ok) throw new Error('Falha ao buscar ocorrências por status no Java');

    return response.json();
  },

  async findAllActive(): Promise<IncidentResponseDTO[]> {
    const response = await fetch(`${API_URL}/incidents/active`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
      },
      cache: 'no-store',
    });

    if (!response.ok) throw new Error('Falha ao buscar ocorrências ativas no Java');

    return response.json();
  },

  async findNearby(
    latitude: number,
    longitude: number,
    radiusMeters: number,
    filterByStatus: boolean = false,
    status?: string[]
  ): Promise<IncidentResponseDTO[]> {
    const params = new URLSearchParams({
      latitude: latitude.toString(),
      longitude: longitude.toString(),
      radiusMeters: radiusMeters.toString(),
      filterByStatus: filterByStatus.toString(),
    });
    
    if (status && status.length > 0) {
      status.forEach(s => params.append('status', s));
    }

    const response = await fetch(`${API_URL}/incidents/nearby?${params.toString()}`, {
      method: 'GET',
      headers: {
        'Content-Type': 'application/json',
      },
      cache: 'no-store',
    });

    if (!response.ok) throw new Error('Falha ao buscar ocorrências dentro de um raio no Java');

    return response.json();
  },

  async create(
    request: IncidentRequestDTO,
    userId: string,
  ): Promise<IncidentResponseDTO> {
    const response = await fetch(`${API_URL}/incidents`, {
      method: 'POST',
      headers: {
        'X-User-Id': userId,
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(request),
      cache: 'no-store',
    });

    if (!response.ok) throw new Error('Falha ao criar ocorrência no Java');

    return response.json();
  },
  
  async update(
    id: string,
    request: UpdateIncidentRequestDTO,
  ): Promise<IncidentResponseDTO> {
    const response = await fetch(`${API_URL}/incidents/${id}`, {
      method: 'PUT',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify(request),
      cache: 'no-store',
    });

    if (!response.ok) throw new Error('Falha ao atualizar ocorrência no Java');

    return response.json();
  },

  async updateStatus(
    id: string,
    status: string,
  ): Promise<IncidentResponseDTO> {
    const response = await fetch(`${API_URL}/incidents/${id}/status`, {
      method: 'PATCH',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({ status }),
      cache: 'no-store',
    });

    if (!response.ok) throw new Error('Falha ao atualizar status da ocorrência no Java');

    return response.json();
  },

  async confirm(id: string, userId: string): Promise<IncidentResponseDTO> {
    const response = await fetch(`${API_URL}/incidents/${id}/confirm`, {
      method: 'POST',
      headers: {
        'X-User-Id': userId,
        'Content-Type': 'application/json',
      },
      cache: 'no-store',
    });

    if (!response.ok) throw new Error('Falha ao confirmar ocorrência no Java');

    return response.json();
  },

  async solve(id: string, userId: string): Promise<IncidentResponseDTO> {
    const response = await fetch(`${API_URL}/incidents/${id}/solve`, {
      method: 'POST',
      headers: {
        'X-User-Id': userId,
        'Content-Type': 'application/json',
      },
      cache: 'no-store',
    });

    if (!response.ok) throw new Error('Falha ao resolver ocorrência no Java');

    return response.json();
  },

  async delete(id: string): Promise<void> {
    const response = await fetch(`${API_URL}/incidents/${id}`, {
      method: 'DELETE',
      headers: {
        'Content-Type': 'application/json',
      },
      cache: 'no-store',
    });

    if (!response.ok) throw new Error('Falha ao excluir ocorrência no Java');
  },
};
