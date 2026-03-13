import { MockOccurrence, mockKanbanOccurrences } from '@/data/occurrences';
import { IncidentStatus } from '@/types';

const STORE_KEY = 'fireoff_occurrences';

export function loadOccurrences(): MockOccurrence[] {
  if (typeof window === 'undefined') return mockKanbanOccurrences;
  const stored = localStorage.getItem(STORE_KEY);
  if (stored) {
    try {
      return JSON.parse(stored) as MockOccurrence[];
    } catch {
      return mockKanbanOccurrences;
    }
  }
  return mockKanbanOccurrences;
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
