import type { MockOccurrence } from '@/data';
import type { BaseStation, Incident, Resource } from '@/types';
import {
  IncidentStatus,
  OperationalStatus,
  ResourceType,
  operationalStatusDisplayNames,
  resourceTypeDisplayNames,
} from '@/types';

type OccurrenceCollections = {
  kanban: MockOccurrence[];
  incidents: Incident[];
};

export type OccurrenceDetailRecord = {
  rawId: string;
  displayId: string;
  source: 'kanban' | 'incident';
  persistable: boolean;
  createdAt?: string;
  farmName: string;
  location: { lat: number; lng: number };
  currentStatus: IncidentStatus;
  level: number;
  riskFactor: number;
  estimatedAreaHectares: number | null;
  resourceDemands: Record<ResourceType, number>;
  statusHistory: IncidentStatus[];
  commentsCount: number;
  attachmentsCount: number;
  allocatedResourceIds: string[];
  suggestionResourceIds: string[];
  suggestionUpdatedAt?: string;
};

export type ResourceAssignment = {
  id: string;
  name: string;
  type: ResourceType;
  typeLabel: string;
  status: OperationalStatus;
  statusLabel: string;
  location: { lat: number; lng: number } | null;
  baseId: string | null;
  baseName: string;
  region: string;
  distanceKm: number;
  etaMinutes: number;
  source: 'allocated' | 'suggested';
};

export type BaseHighlight = {
  id: string;
  name: string;
  region: string;
  location: { lat: number; lng: number };
  distanceKm: number;
  resourceCount: number;
  hasAllocated: boolean;
  hasSuggested: boolean;
};

export type AllocationSuggestion = {
  resourceIds: string[];
  assignments: ResourceAssignment[];
  baseHighlights: BaseHighlight[];
  coverageRatio: number;
  totalDemand: number;
  fulfilledDemand: number;
  missingByType: Array<{
    type: ResourceType;
    label: string;
    missing: number;
  }>;
};

const demandTypeOrder: ResourceType[] = [
  ResourceType.AIRCRAFT,
  ResourceType.TRUCK,
  ResourceType.BRIGADE,
  ResourceType.VEHICLE_4X4,
];

const statusPriority: Record<OperationalStatus, number> = {
  [OperationalStatus.AVAILABLE]: 0,
  [OperationalStatus.RETURNING]: 1,
  [OperationalStatus.DISPATCHED]: 2,
  [OperationalStatus.ON_SITE]: 3,
  [OperationalStatus.MAINTENANCE]: 4,
  [OperationalStatus.OUT_OF_SERVICE]: 5,
};

function emptyDemandMap(): Record<ResourceType, number> {
  return {
    [ResourceType.AIRCRAFT]: 0,
    [ResourceType.TRUCK]: 0,
    [ResourceType.BRIGADE]: 0,
    [ResourceType.VEHICLE_4X4]: 0,
  };
}

function cleanText(value: string): string {
  return value
    .normalize('NFD')
    .replace(/[\u0300-\u036f]/g, '')
    .toLowerCase()
    .trim();
}

function normalizeDemandType(rawKey: string): ResourceType | null {
  const key = cleanText(rawKey);

  if (
    key.includes('brig') ||
    key === 'brg' ||
    key.includes('equipe')
  ) {
    return ResourceType.BRIGADE;
  }

  if (
    key.includes('4x4') ||
    key.includes('veic') ||
    key.includes('veh')
  ) {
    return ResourceType.VEHICLE_4X4;
  }

  if (
    key.includes('aero') ||
    key.includes('helic') ||
    key.includes('aviao') ||
    key === 'av' ||
    key.includes('air')
  ) {
    return ResourceType.AIRCRAFT;
  }

  if (
    key.includes('cam') ||
    key.includes('truck') ||
    key.includes('terrest') ||
    key === 'te'
  ) {
    return ResourceType.TRUCK;
  }

  return null;
}

function normalizeResourceDemands(
  resourceDemands?: Record<string, number>,
): Record<ResourceType, number> {
  const normalized = emptyDemandMap();

  if (!resourceDemands) {
    return normalized;
  }

  for (const [rawKey, rawAmount] of Object.entries(resourceDemands)) {
    const type = normalizeDemandType(rawKey);
    const amount = Number(rawAmount) || 0;

    if (!type || amount <= 0) {
      continue;
    }

    normalized[type] += amount;
  }

  return normalized;
}

function deriveStatusHistory(status: IncidentStatus): IncidentStatus[] {
  if (status === IncidentStatus.SOLVED) {
    return [IncidentStatus.OPEN, IncidentStatus.IN_PROGRESS, IncidentStatus.SOLVED];
  }

  if (status === IncidentStatus.IN_PROGRESS) {
    return [IncidentStatus.OPEN, IncidentStatus.IN_PROGRESS];
  }

  if (status === IncidentStatus.WAITING_OPERATOR) {
    return [IncidentStatus.OPEN, IncidentStatus.WAITING_OPERATOR];
  }

  return [IncidentStatus.OPEN];
}

function toDisplayId(id: string): string {
  return id.startsWith('#') ? id : `#${id}`;
}

export function findOccurrenceRecord(
  occurrenceId: string | undefined,
  collections: OccurrenceCollections,
): OccurrenceDetailRecord | null {
  if (!occurrenceId) {
    return null;
  }

  const normalizedOccurrenceId = occurrenceId.replace(/^#/, '');

  const kanbanOccurrence =
    collections.kanban.find((item) => item.id === occurrenceId) ??
    collections.kanban.find(
      (item) => item.id.replace(/^#/, '') === normalizedOccurrenceId,
    );

  if (kanbanOccurrence) {
    return {
      rawId: kanbanOccurrence.id,
      displayId: toDisplayId(kanbanOccurrence.id),
      source: 'kanban',
      persistable: true,
      createdAt: undefined,
      farmName: kanbanOccurrence.farm,
      location: {
        lat: kanbanOccurrence.centerLocation.lat,
        lng: kanbanOccurrence.centerLocation.lng,
      },
      currentStatus: kanbanOccurrence.currentStatus,
      level: kanbanOccurrence.level,
      riskFactor: kanbanOccurrence.riskFactor,
      estimatedAreaHectares: kanbanOccurrence.estimatedAreaHectares ?? null,
      resourceDemands: normalizeResourceDemands(kanbanOccurrence.resourceDemands),
      statusHistory:
        kanbanOccurrence.statusHistory.length > 0
          ? [...kanbanOccurrence.statusHistory]
          : deriveStatusHistory(kanbanOccurrence.currentStatus),
      commentsCount: kanbanOccurrence.commentsCount ?? 0,
      attachmentsCount: kanbanOccurrence.attachmentsCount ?? 0,
      allocatedResourceIds: [...(kanbanOccurrence.allocatedResourceIds ?? [])],
      suggestionResourceIds: [...(kanbanOccurrence.suggestionResourceIds ?? [])],
      suggestionUpdatedAt: kanbanOccurrence.suggestionUpdatedAt,
    };
  }

  const incident =
    collections.incidents.find(
      (item) => item.id.toString() === normalizedOccurrenceId,
    ) ?? null;

  if (!incident) {
    return null;
  }

  return {
    rawId: incident.id.toString(),
    displayId: toDisplayId(incident.id.toString()),
    source: 'incident',
    persistable: false,
    createdAt: incident.createdAt,
    farmName: incident.farm.name,
    location: {
      lat: incident.centerLocation.latitude,
      lng: incident.centerLocation.longitude,
    },
    currentStatus: incident.currentStatus,
    level: incident.level,
    riskFactor: incident.riskFactor,
    estimatedAreaHectares: incident.estimatedAreaHectares ?? null,
    resourceDemands: normalizeResourceDemands(
      incident.resourceDemands as Record<string, number> | undefined,
    ),
    statusHistory: deriveStatusHistory(incident.currentStatus),
    commentsCount: incident.reports?.length ?? 0,
    attachmentsCount: 0,
    allocatedResourceIds: incident.allocatedResources?.map((resource) => resource.id) ?? [],
    suggestionResourceIds: [],
  };
}

function toLatLng(
  location?: { latitude: number; longitude: number } | null,
): { lat: number; lng: number } | null {
  if (!location) {
    return null;
  }

  return {
    lat: location.latitude,
    lng: location.longitude,
  };
}

function distanceKm(
  a: { lat: number; lng: number },
  b: { lat: number; lng: number },
): number {
  const earthRadiusKm = 6371;
  const dLat = ((b.lat - a.lat) * Math.PI) / 180;
  const dLng = ((b.lng - a.lng) * Math.PI) / 180;
  const lat1 = (a.lat * Math.PI) / 180;
  const lat2 = (b.lat * Math.PI) / 180;
  const haversine =
    Math.sin(dLat / 2) * Math.sin(dLat / 2) +
    Math.sin(dLng / 2) *
      Math.sin(dLng / 2) *
      Math.cos(lat1) *
      Math.cos(lat2);

  return 2 * earthRadiusKm * Math.atan2(Math.sqrt(haversine), Math.sqrt(1 - haversine));
}

function resourceTravelSpeed(type: ResourceType): number {
  if (type === ResourceType.AIRCRAFT) {
    return 170;
  }

  if (type === ResourceType.VEHICLE_4X4) {
    return 65;
  }

  if (type === ResourceType.BRIGADE) {
    return 35;
  }

  return 55;
}

function rotateCandidates<T>(items: T[], variant: number): T[] {
  if (items.length <= 1 || variant <= 0) {
    return items;
  }

  const offset = variant % items.length;
  if (offset === 0) {
    return items;
  }

  return [...items.slice(offset), ...items.slice(0, offset)];
}

function resolveBaseForLocation(
  location: { lat: number; lng: number } | null,
  bases: BaseStation[],
): BaseStation | null {
  if (!location) {
    return null;
  }

  let closestBase: BaseStation | null = null;
  let closestDistance = Number.POSITIVE_INFINITY;

  for (const base of bases) {
    const currentDistance = distanceKm(location, {
      lat: base.location.latitude,
      lng: base.location.longitude,
    });

    if (currentDistance < closestDistance) {
      closestDistance = currentDistance;
      closestBase = base;
    }
  }

  return closestBase;
}

function assignmentFromResource(
  resource: Resource,
  occurrence: OccurrenceDetailRecord,
  bases: BaseStation[],
  baseRegions: Record<string, string>,
  source: 'allocated' | 'suggested',
): ResourceAssignment {
  const location = toLatLng(resource.location);
  const base = resolveBaseForLocation(location, bases);
  const distance = location ? distanceKm(location, occurrence.location) : 0;

  return {
    id: resource.id,
    name: resource.name ?? resource.id,
    type: resource.type,
    typeLabel: resourceTypeDisplayNames[resource.type],
    status: resource.status,
    statusLabel: operationalStatusDisplayNames[resource.status],
    location,
    baseId: base?.id ?? null,
    baseName: base?.name ?? 'Sem base associada',
    region: base?.id ? baseRegions[base.id] ?? 'Sem regiao' : 'Sem regiao',
    distanceKm: distance,
    etaMinutes: Math.max(
      1,
      Math.round((distance / resourceTravelSpeed(resource.type)) * 60),
    ),
    source,
  };
}

export function buildBaseHighlights(
  assignments: ResourceAssignment[],
  occurrence: OccurrenceDetailRecord,
  bases: BaseStation[],
  baseRegions: Record<string, string>,
): BaseHighlight[] {
  const grouped = new Map<string, BaseHighlight>();

  for (const assignment of assignments) {
    if (!assignment.baseId) {
      continue;
    }

    const currentBase = grouped.get(assignment.baseId);
    if (currentBase) {
      currentBase.resourceCount += 1;
      currentBase.hasAllocated = currentBase.hasAllocated || assignment.source === 'allocated';
      currentBase.hasSuggested = currentBase.hasSuggested || assignment.source === 'suggested';
      continue;
    }

    const base = bases.find((item) => item.id === assignment.baseId);
    if (!base) {
      continue;
    }

    grouped.set(assignment.baseId, {
      id: base.id,
      name: base.name ?? `Base ${base.id}`,
      region: baseRegions[base.id] ?? 'Sem regiao',
      location: {
        lat: base.location.latitude,
        lng: base.location.longitude,
      },
      distanceKm: distanceKm(occurrence.location, {
        lat: base.location.latitude,
        lng: base.location.longitude,
      }),
      resourceCount: 1,
      hasAllocated: assignment.source === 'allocated',
      hasSuggested: assignment.source === 'suggested',
    });
  }

  return [...grouped.values()].sort((left, right) => left.distanceKm - right.distanceKm);
}

function availableForSuggestion(resource: Resource): boolean {
  return (
    resource.status !== OperationalStatus.MAINTENANCE &&
    resource.status !== OperationalStatus.OUT_OF_SERVICE
  );
}

function candidateSorter(
  occurrence: OccurrenceDetailRecord,
  left: Resource,
  right: Resource,
): number {
  const leftDistance = distanceKm(occurrence.location, {
    lat: left.location?.latitude ?? occurrence.location.lat,
    lng: left.location?.longitude ?? occurrence.location.lng,
  });
  const rightDistance = distanceKm(occurrence.location, {
    lat: right.location?.latitude ?? occurrence.location.lat,
    lng: right.location?.longitude ?? occurrence.location.lng,
  });

  const priorityDifference =
    statusPriority[left.status] - statusPriority[right.status];

  if (priorityDifference !== 0) {
    return priorityDifference;
  }

  if (leftDistance !== rightDistance) {
    return leftDistance - rightDistance;
  }

  return left.id.localeCompare(right.id);
}

export function buildResourceAssignments(
  resourceIds: string[],
  resources: Resource[],
  occurrence: OccurrenceDetailRecord,
  bases: BaseStation[],
  baseRegions: Record<string, string>,
  source: 'allocated' | 'suggested',
): ResourceAssignment[] {
  return resourceIds
    .map((resourceId) => resources.find((resource) => resource.id === resourceId))
    .filter((resource): resource is Resource => Boolean(resource))
    .map((resource) =>
      assignmentFromResource(resource, occurrence, bases, baseRegions, source),
    );
}

export function buildAllocationSuggestion(
  occurrence: OccurrenceDetailRecord,
  resources: Resource[],
  bases: BaseStation[],
  baseRegions: Record<string, string>,
  options?: {
    preferredResourceIds?: string[];
    variant?: number;
  },
): AllocationSuggestion {
  const variant = options?.variant ?? 0;
  const preferredAssignments = buildResourceAssignments(
    options?.preferredResourceIds ?? [],
    resources,
    occurrence,
    bases,
    baseRegions,
    'suggested',
  );
  const selectedAssignments: ResourceAssignment[] = [];
  const usedIds = new Set<string>();
  const remainingDemand = { ...occurrence.resourceDemands };

  for (const assignment of preferredAssignments) {
    if (usedIds.has(assignment.id)) {
      continue;
    }

    const demandForType = remainingDemand[assignment.type] ?? 0;
    if (demandForType <= 0) {
      continue;
    }

    usedIds.add(assignment.id);
    selectedAssignments.push(assignment);
    remainingDemand[assignment.type] = demandForType - 1;
  }

  for (const type of demandTypeOrder) {
    const demandForType = remainingDemand[type] ?? 0;

    if (demandForType <= 0) {
      continue;
    }

    const candidates = resources
      .filter(
        (resource) =>
          resource.type === type &&
          availableForSuggestion(resource) &&
          !usedIds.has(resource.id),
      )
      .sort((left, right) => candidateSorter(occurrence, left, right));

    const rotatedCandidates = rotateCandidates(candidates, variant);

    const chosenCandidates = rotatedCandidates.slice(0, demandForType);

    for (const resource of chosenCandidates) {
      usedIds.add(resource.id);
      selectedAssignments.push(
        assignmentFromResource(resource, occurrence, bases, baseRegions, 'suggested'),
      );
    }

    remainingDemand[type] = Math.max(0, demandForType - chosenCandidates.length);
  }

  const totalDemand = demandTypeOrder.reduce(
    (total, type) => total + (occurrence.resourceDemands[type] ?? 0),
    0,
  );
  const fulfilledDemand = selectedAssignments.length;
  const missingByType = demandTypeOrder
    .map((type) => ({
      type,
      label: resourceTypeDisplayNames[type],
      missing: Math.max(0, occurrence.resourceDemands[type] - selectedAssignments.filter(
        (assignment) => assignment.type === type,
      ).length),
    }))
    .filter((entry) => entry.missing > 0);

  return {
    resourceIds: selectedAssignments.map((assignment) => assignment.id),
    assignments: selectedAssignments,
    baseHighlights: buildBaseHighlights(
      selectedAssignments,
      occurrence,
      bases,
      baseRegions,
    ),
    coverageRatio: totalDemand > 0 ? fulfilledDemand / totalDemand : 1,
    totalDemand,
    fulfilledDemand,
    missingByType,
  };
}
