import { mockResources } from "./mockresources";
import type { Resource } from "./types";

let resourcesState: Resource[] = [...mockResources];

export function getDefaultResources(): Resource[] {
  return [...mockResources];
}

export function loadResources(): Resource[] {
  return [...resourcesState];
}

export function saveResources(resources: Resource[]) {
  resourcesState = [...resources];
}

export function upsertResource(resource: Resource) {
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
