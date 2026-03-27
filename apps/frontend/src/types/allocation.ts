export interface AllocationSuggestionDTO {
  id: string;
  incidentId: string;
  resourceType: string;
  resourceTypeDisplayName: string;
  suggestedQuantity: number;
  algorithm: string;
  algorithmDisplayName: string;
  unitCost: number;
  totalCost: number;
  createdAt: string;
}

export interface AcceptAllocationRequestDTO {
  suggestionId: string;
}

export interface ResourceQuantityDTO {
  resourceType: string;
  quantity: number;
}

export interface AllocateManuallyRequestDTO {
  resources: ResourceQuantityDTO[];
}

export interface AllocationDecisionDTO {
  id: string;
  incidentId: string;
  resourceId: string;
  resourceName: string;
  resourceType: string;
  resourceTypeDisplayName: string;
  quantityAssigned: number;
  originBaseId: string;
  originBaseName: string;
  dispatchTime: string;
  status: string;
}
