import { mockResourcesLegacy, type ResourceLegacy } from "@/data";

let resourcesState: ResourceLegacy[] = [...mockResourcesLegacy];

export function getDefaultResources(): ResourceLegacy[] {
  return [...mockResourcesLegacy];
}

export function loadResources(): ResourceLegacy[] {
  return [...resourcesState];
}

export function saveResources(resources: ResourceLegacy[]) {
  resourcesState = [...resources];
}

export function upsertResource(resource: ResourceLegacy) {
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
