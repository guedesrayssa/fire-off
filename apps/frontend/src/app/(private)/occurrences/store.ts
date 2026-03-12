import { MockOccurrence, mockKanbanData, IncidentStatus } from './mock-kanban';

const STORE_KEY = "fireoff_occurrences";

export function loadOccurrences(): MockOccurrence[] {
  if (typeof window === "undefined") return mockKanbanData;
  const stored = localStorage.getItem(STORE_KEY);
  if (stored) {
    try {
      return JSON.parse(stored) as MockOccurrence[];
    } catch {
      return mockKanbanData;
    }
  }
  return mockKanbanData;
}

export function saveOccurrences(data: MockOccurrence[]) {
  if (typeof window !== "undefined") {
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
