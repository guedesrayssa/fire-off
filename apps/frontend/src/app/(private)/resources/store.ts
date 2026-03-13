import { mockResourcesLegacy } from "@/data";
import { OperationalStatus } from "@/types";
import {
  kindToResourceType,
  type ResourceOld,
  type ResourceStatus,
  type ResourceType,
} from "./types";

function mapLegacyTypeToKind(type: string): ResourceType {
  if (type === "TRUCK") {
    return "TRUCK";
  }

  return type === "HELICOPTER" ? "HELICOPTER" : "PLANE";
}

function mapLegacyStatusToOperationalStatus(status: string): ResourceStatus {
  if (status === "AVAILABLE") {
    return OperationalStatus.AVAILABLE;
  }

  if (status === "MAINTENANCE") {
    return OperationalStatus.MAINTENANCE;
  }

  return OperationalStatus.DISPATCHED;
}

function seedResources(): ResourceOld[] {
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

let resourcesState: ResourceOld[] = seedResources();

export function getDefaultResources(): ResourceOld[] {
  return seedResources();
}

export function loadResources(): ResourceOld[] {
  return [...resourcesState];
}

export function saveResources(resources: ResourceOld[]) {
  resourcesState = [...resources];
}

export function upsertResource(resource: ResourceOld) {
  const resources = loadResources();
  const nextResources = [...resources];
  const resourceIndex = nextResources.findIndex(({ id }) => id === resource.id);

  if (resourceIndex >= 0) {
    nextResources[resourceIndex] = resource;
  } else {
    nextResources.unshift(resource);
  }

  saveResources(nextResources);
}
