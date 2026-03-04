"use client";

import { useEffect, useMemo, useState } from "react";

type ResourceStatus = "IN_USE" | "AVAILABLE" | "MAINTENANCE";
type ResourceType = "PLANE" | "HELICOPTER" | "TRUCK";
type UF = "AC"|"AL"|"AP"|"AM"|"BA"|"CE"|"DF"|"ES"|"GO"|"MA"|"MT"|"MS"|"MG"|"PA"|"PB"|"PR"|"PE"|"PI"|"RJ"|"RN"|"RS"|"RO"|"RR"|"SC"|"SP"|"SE"|"TO";

type Resource = {
  id: string; // usar uuidv4
  type: ResourceType;
  uf: UF;
  baseName: string;
  status: ResourceStatus;
};

const STATUS_LABEL: Record<ResourceStatus, string> = {
  IN_USE: "Em uso",
  AVAILABLE: "Disponível",
  MAINTENANCE: "Em manutenção",
};

const TYPE_LABEL: Record<ResourceType, string> = {
  PLANE: "Avião",
  HELICOPTER: "Helicóptero",
  TRUCK: "Caminhão",
};
export default function ResourcesPage() {

}
