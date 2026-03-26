import { DashboardStatisticsDTO } from '@/types';
import { getToken } from './auth';

const API_URL = `${process.env.NEXT_PUBLIC_API_URL}/statistics`;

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

export const statisticsService = {

  async getDashboardStatistics(): Promise<DashboardStatisticsDTO> {
    const response = await fetch(API_URL, {
      method: 'GET',
      headers: getHeaders(),
      cache: 'no-store',
    });

    if (!response.ok) throw new Error('Falha ao buscar estatísticas no Java');

    return response.json();
  },
};
