import { createHash, randomBytes, randomUUID } from 'node:crypto';
import {
  baseRegions,
  mockBases,
  mockDashboardStatistics,
  mockIncidents,
  mockKanbanincidents,
  mockOngoingincidents,
  mockResources,
  mockResourcesLegacy,
  mockUnattendedincidents,
  mockUserName,
  type Mockincident,
} from '@/data';
import { OperationalStatus, IncidentStatus } from '@/types';
import {
  kindToResourceType,
  type ManagedResource,
  type ResourceKind,
  type ResourceStatusOption,
} from '@/types/resource-management';

type PersistedUser = {
  id: string;
  name: string;
  email: string;
  passwordHash: string;
  createdAt: string;
};

export type PublicUser = {
  id: string;
  name: string;
  email: string;
};

type RegisterUserInput = {
  name: string;
  email: string;
  password: string;
};

const AUTH_DEFAULT_USER = {
  name: 'Usuario Demo',
  email: 'demo@fireoff.com',
  password: '123456',
};

function createPasswordHash(password: string, salt: string): string {
  return createHash('sha256').update(`${salt}:${password}`).digest('hex');
}

function normalizeEmail(email: string): string {
  return email.trim().toLowerCase();
}

function toPublicUser(user: PersistedUser): PublicUser {
  return {
    id: user.id,
    name: user.name,
    email: user.email,
  };
}

function seedUsers(): PersistedUser[] {
  const salt = randomBytes(16).toString('hex');

  return [
    {
      id: randomUUID(),
      name: AUTH_DEFAULT_USER.name,
      email: AUTH_DEFAULT_USER.email,
      passwordHash: `${salt}.${createPasswordHash(AUTH_DEFAULT_USER.password, salt)}`,
      createdAt: new Date().toISOString(),
    },
  ];
}

let users: PersistedUser[] = seedUsers();
function mapLegacyTypeToKind(type: string): ResourceKind {
  if (type === 'TRUCK') {
    return 'TRUCK';
  }

  return type === 'HELICOPTER' ? 'HELICOPTER' : 'PLANE';
}

function mapLegacyStatusToOperationalStatus(
  status: string,
): ResourceStatusOption {
  if (status === 'AVAILABLE') {
    return OperationalStatus.AVAILABLE;
  }

  if (status === 'MAINTENANCE') {
    return OperationalStatus.MAINTENANCE;
  }

  return OperationalStatus.DISPATCHED;
}

function seedManagedResources(): ManagedResource[] {
  return mockResourcesLegacy.map((resource) => {
    const kind = mapLegacyTypeToKind(resource.type);

    return {
      id: resource.id,
      name: resource.id,
      kind,
      type: kindToResourceType(kind),
      uf: resource.uf,
      baseName: resource.baseName,
      status: mapLegacyStatusToOperationalStatus(resource.status),
    };
  });
}

let resourcesLegacyState: ManagedResource[] = seedManagedResources();

export const authMockCredentials = {
  email: AUTH_DEFAULT_USER.email,
  password: AUTH_DEFAULT_USER.password,
};

export async function simulateLatency(milliseconds = 300): Promise<void> {
  await new Promise((resolve) => {
    setTimeout(resolve, milliseconds);
  });
}

export function registerUser(input: RegisterUserInput): PublicUser {
  const name = input.name.trim();
  const email = normalizeEmail(input.email);
  const password = input.password;

  if (name.length < 2) {
    throw new Error('Nome deve ter ao menos 2 caracteres');
  }

  if (!email || !email.includes('@')) {
    throw new Error('Email invalido');
  }

  if (password.length < 6) {
    throw new Error('Senha deve ter ao menos 6 caracteres');
  }

  const alreadyExists = users.some(
    (user) => normalizeEmail(user.email) === email,
  );

  if (alreadyExists) {
    throw new Error('Email ja cadastrado');
  }

  const salt = randomBytes(16).toString('hex');
  const persistedUser: PersistedUser = {
    id: randomUUID(),
    name,
    email,
    passwordHash: `${salt}.${createPasswordHash(password, salt)}`,
    createdAt: new Date().toISOString(),
  };

  users = [persistedUser, ...users];

  return toPublicUser(persistedUser);
}

export function authenticateUser(
  emailInput: string,
  password: string,
): PublicUser {
  const email = normalizeEmail(emailInput);
  const user = users.find(
    (registeredUser) => normalizeEmail(registeredUser.email) === email,
  );

  if (!user) {
    throw new Error('Credenciais invalidas');
  }

  const [salt, storedHash] = user.passwordHash.split('.');

  if (!salt || !storedHash) {
    throw new Error('Credenciais invalidas');
  }

  const computedHash = createPasswordHash(password, salt);

  if (computedHash !== storedHash) {
    throw new Error('Credenciais invalidas');
  }

  return toPublicUser(user);
}

export function findUserById(id: string): PublicUser | null {
  const user = users.find((registeredUser) => registeredUser.id === id);
  return user ? toPublicUser(user) : null;
}

export function listResourcesLegacy(): ManagedResource[] {
  return [...resourcesLegacyState];
}

export function saveResourcesLegacy(
  resources: ManagedResource[],
): ManagedResource[] {
  resourcesLegacyState = [...resources];
  return [...resourcesLegacyState];
}

export function upsertResourceLegacy(
  resource: ManagedResource,
): ManagedResource[] {
  const index = resourcesLegacyState.findIndex(
    (item) => item.id === resource.id,
  );

  if (index >= 0) {
    resourcesLegacyState[index] = resource;
  } else {
    resourcesLegacyState = [resource, ...resourcesLegacyState];
  }

  return [...resourcesLegacyState];
}

function parseResourceDemands(recursos: string): Record<string, number> {
  const demands: Record<string, number> = {};
  if (!recursos) return demands;
  recursos.split(',').forEach((part) => {
    const [q, t] = part.trim().split(' ');
    if (q && t) demands[t] = parseInt(q);
  });
  return demands;
}

function formatResourceDemands(demands: Record<string, number>): string {
  return Object.entries(demands)
    .map(([k, v]) => `${v} ${k}`)
    .join(', ');
}

type UnifiedincidentContext = Mockincident & {
  _originalTempo?: string;
  _originalCapacidade?: number;
};

let unifiedincidentsState: UnifiedincidentContext[] = [
  ...mockKanbanincidents.map((k) => ({
    ...k,
    _originalTempo: 'N/A',
    _originalCapacidade: 1.0,
  })),
  ...mockUnattendedincidents.map((row) => ({
    id: row.id,
    level: row.severidade || 2,
    farm: `Fazenda ${row.estado}`,
    centerLocation: { lat: -23.5505, lng: -46.6333 },
    currentStatus: IncidentStatus.OPEN,
    riskFactor: 0.8,
    estimatedAreaHectares: 15.5,
    resourceDemands: parseResourceDemands(row.recursosAlocados),
    statusHistory: [IncidentStatus.OPEN],
    commentsCount: 0,
    attachmentsCount: 0,
    _originalTempo: row.tempoAtividade,
    _originalCapacidade: row.capacidadeAtendida,
  })),
  ...mockOngoingincidents.map((row) => ({
    id: row.id,
    level: row.severidade || 2,
    farm: `Fazenda ${row.estado}`,
    centerLocation: { lat: -23.5505, lng: -46.6333 },
    currentStatus: IncidentStatus.IN_PROGRESS,
    riskFactor: 0.8,
    estimatedAreaHectares: 15.5,
    resourceDemands: parseResourceDemands(row.recursosAlocados),
    statusHistory: [IncidentStatus.OPEN, IncidentStatus.IN_PROGRESS],
    commentsCount: 0,
    attachmentsCount: 0,
    _originalTempo: row.tempoAtividade,
    _originalCapacidade: 1.0,
  })),
];

export function acceptincidentAllocation(id: string) {
  const incident = unifiedincidentsState.find((item) => item.id === id);
  if (incident) {
    if (incident.currentStatus === IncidentStatus.OPEN) {
      incident.currentStatus = IncidentStatus.IN_PROGRESS;
      incident.statusHistory.push(IncidentStatus.IN_PROGRESS);
      incident._originalTempo = '0 min';
    }
  }
}

export function updateMockincidentStatus(
  id: string,
  newStatus: IncidentStatus,
) {
  const incident = unifiedincidentsState.find((item) => item.id === id);
  if (incident && incident.currentStatus !== newStatus) {
    incident.currentStatus = newStatus;
    incident.statusHistory.push(newStatus);
  }
}

export function addMockincident(incident: Mockincident) {
  unifiedincidentsState = [incident, ...unifiedincidentsState];
}

export function editMockincident(id: string, updates: Partial<Mockincident>) {
  const index = unifiedincidentsState.findIndex((o) => o.id === id);
  if (index >= 0) {
    unifiedincidentsState[index] = {
      ...unifiedincidentsState[index],
      ...updates,
    };
  }
}

function toTableRow(occ: UnifiedincidentContext) {
  const formatted = formatResourceDemands(occ.resourceDemands);
  return {
    id: occ.id,
    estado: occ.farm.replace('Fazenda ', ''),
    grauSeveridade: formatted || 'N/A',
    severidade: occ.level,
    capacidadeAtendida: occ._originalCapacidade ?? 1.0,
    recursosAlocados: formatted || 'N/A',
    tempoAtividade: occ._originalTempo || 'N/A',
  };
}

export function getMockSnapshot() {
  return {
    bases: mockBases,
    baseRegions,
    resources: mockResources,
    resourcesLegacy: resourcesLegacyState,
    incidents: mockIncidents,
    kanbanincidents: unifiedincidentsState.map((o) => {
      const { _originalTempo, _originalCapacidade, ...rest } = o;
      return rest as Mockincident;
    }),
    unattendedincidents: unifiedincidentsState
      .filter((o) => o.currentStatus === IncidentStatus.OPEN)
      .map(toTableRow),
    ongoingincidents: unifiedincidentsState
      .filter((o) => o.currentStatus === IncidentStatus.IN_PROGRESS)
      .map(toTableRow),
    statistics: mockDashboardStatistics,
    userName: mockUserName,
  };
}
