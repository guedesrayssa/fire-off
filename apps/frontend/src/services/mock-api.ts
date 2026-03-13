import type {
  DashboardStatistics,
  MockOccurrence,
  OccurrenceTableRow,
} from "@/data";
import type { BaseStation, Incident, Resource } from "@/types";
import type { ManagedResource } from "@/types/resource-management";

const API_BASE_URL = process.env.NEXT_PUBLIC_API_URL || "";

export type BasesResponse = {
  bases: BaseStation[];
  baseRegions: Record<string, string>;
};

export type StatisticsResponse = {
  statistics: DashboardStatistics;
  userName: string;
};

export type OccurrencesResponse = {
  incidents: Incident[];
  kanban: MockOccurrence[];
  unattended: OccurrenceTableRow[];
  ongoing: OccurrenceTableRow[];
};

export type ResourcesResponse = {
  legacy: ManagedResource[];
  map: Resource[];
};

async function parseResponse<T>(response: Response): Promise<T> {
  if (!response.ok) {
    const errorBody = await response.json().catch(() => ({}));
    throw new Error(errorBody.message || "Erro ao carregar dados da API mock");
  }

  return response.json() as Promise<T>;
}

export async function fetchBases(): Promise<BasesResponse> {
  const response = await fetch(`${API_BASE_URL}/api/bases`);
  return parseResponse<BasesResponse>(response);
}

export async function fetchStatistics(): Promise<StatisticsResponse> {
  const response = await fetch(`${API_BASE_URL}/api/statistics`);
  return parseResponse<StatisticsResponse>(response);
}

export async function fetchOccurrences(): Promise<OccurrencesResponse> {
  const response = await fetch(`${API_BASE_URL}/api/occurrences`);
  return parseResponse<OccurrencesResponse>(response);
}

export async function acceptOccurrence(id: string): Promise<{ success: boolean }> {
  const response = await fetch(`${API_BASE_URL}/api/occurrences/accept`, {
    method: 'POST',
    headers: {
      'Content-Type': 'application/json'
    },
    body: JSON.stringify({ id })
  });
  return parseResponse<{ success: boolean }>(response);
}

export async function fetchResources(): Promise<ResourcesResponse> {
  const response = await fetch(`${API_BASE_URL}/api/resources`);
  return parseResponse<ResourcesResponse>(response);
}
