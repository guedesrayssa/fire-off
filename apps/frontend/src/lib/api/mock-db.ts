import { createHash, randomBytes, randomUUID } from "node:crypto";
import {
  baseRegions,
  mockBases,
  mockDashboardStatistics,
  mockIncidents,
  mockKanbanOccurrences,
  mockOngoingOccurrences,
  mockResources,
  mockResourcesLegacy,
  mockUnattendedOccurrences,
  mockUserName,
} from "@/data";
import { OperationalStatus } from "@/types";
import {
  kindToResourceType,
  type ManagedResource,
  type ResourceKind,
  type ResourceStatusOption,
} from "@/types/resource-management";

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
  name: "Usuario Demo",
  email: "demo@fireoff.com",
  password: "123456",
};

function createPasswordHash(password: string, salt: string): string {
  return createHash("sha256").update(`${salt}:${password}`).digest("hex");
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
  const salt = randomBytes(16).toString("hex");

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
  if (type === "TRUCK") {
    return "TRUCK";
  }

  return type === "HELICOPTER" ? "HELICOPTER" : "PLANE";
}

function mapLegacyStatusToOperationalStatus(status: string): ResourceStatusOption {
  if (status === "AVAILABLE") {
    return OperationalStatus.AVAILABLE;
  }

  if (status === "MAINTENANCE") {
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
    throw new Error("Nome deve ter ao menos 2 caracteres");
  }

  if (!email || !email.includes("@")) {
    throw new Error("Email invalido");
  }

  if (password.length < 6) {
    throw new Error("Senha deve ter ao menos 6 caracteres");
  }

  const alreadyExists = users.some((user) => normalizeEmail(user.email) === email);

  if (alreadyExists) {
    throw new Error("Email ja cadastrado");
  }

  const salt = randomBytes(16).toString("hex");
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

export function authenticateUser(emailInput: string, password: string): PublicUser {
  const email = normalizeEmail(emailInput);
  const user = users.find((registeredUser) => normalizeEmail(registeredUser.email) === email);

  if (!user) {
    throw new Error("Credenciais invalidas");
  }

  const [salt, storedHash] = user.passwordHash.split(".");

  if (!salt || !storedHash) {
    throw new Error("Credenciais invalidas");
  }

  const computedHash = createPasswordHash(password, salt);

  if (computedHash !== storedHash) {
    throw new Error("Credenciais invalidas");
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

export function saveResourcesLegacy(resources: ManagedResource[]): ManagedResource[] {
  resourcesLegacyState = [...resources];
  return [...resourcesLegacyState];
}

export function upsertResourceLegacy(resource: ManagedResource): ManagedResource[] {
  const index = resourcesLegacyState.findIndex((item) => item.id === resource.id);

  if (index >= 0) {
    resourcesLegacyState[index] = resource;
  } else {
    resourcesLegacyState = [resource, ...resourcesLegacyState];
  }

  return [...resourcesLegacyState];
}

let unattendedOccurrencesState = [...mockUnattendedOccurrences];
let ongoingOccurrencesState = [...mockOngoingOccurrences];

export function acceptOccurrenceAllocation(id: string) {
  const index = unattendedOccurrencesState.findIndex((item) => item.id === id);
  if (index >= 0) {
    const item = unattendedOccurrencesState[index];
    unattendedOccurrencesState.splice(index, 1);
    
    const updatedItem = {
      ...item,
      tempoAtividade: '0 min'
    };
    
    ongoingOccurrencesState = [updatedItem, ...ongoingOccurrencesState];
  }
}

export function getMockSnapshot() {
  return {
    bases: mockBases,
    baseRegions,
    resources: mockResources,
    resourcesLegacy: resourcesLegacyState,
    incidents: mockIncidents,
    kanbanOccurrences: mockKanbanOccurrences,
    unattendedOccurrences: unattendedOccurrencesState,
    ongoingOccurrences: ongoingOccurrencesState,
    statistics: mockDashboardStatistics,
    userName: mockUserName,
  };
}
