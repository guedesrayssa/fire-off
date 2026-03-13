import type { MockOccurrence } from '@/data';
import { IncidentStatus } from '@/types';

const STORE_KEY = 'fireoff_occurrences';

export function loadOccurrences(
  fallbackData: MockOccurrence[] = [],
): MockOccurrence[] {
  if (typeof window === 'undefined') return fallbackData;
  const stored = localStorage.getItem(STORE_KEY);
  if (stored) {
    try {
      return JSON.parse(stored) as MockOccurrence[];
    } catch {
      return fallbackData;
    }
  }
  return fallbackData;
}

export function saveOccurrences(data: MockOccurrence[]) {
  if (typeof window !== 'undefined') {
    localStorage.setItem(STORE_KEY, JSON.stringify(data));
  }
}

export function addOccurrence(occurrence: MockOccurrence) {
  const current = loadOccurrences();
  saveOccurrences([occurrence, ...current]);
}

export function updateOccurrenceStatus(id: string, newStatus: IncidentStatus) {
  const current = loadOccurrences();
  const updated = current.map((occ) => {
    if (occ.id === id && occ.currentStatus !== newStatus) {
      return {
        ...occ,
        currentStatus: newStatus,
        statusHistory: [...occ.statusHistory, newStatus],
      };
    }
    return occ;
  });
  saveOccurrences(updated);
}
