import { NextResponse } from "next/server";
import { OperationalStatus } from "@/types";
import {
  isManagedResource,
  kindToResourceType,
  type ManagedResource,
  type ResourceKind,
  type ResourceStatusOption,
  type UF,
} from "@/types/resource-management";
import {
  getMockSnapshot,
  listResourcesLegacy,
  simulateLatency,
  upsertResourceLegacy,
} from "@/lib/api/mock-db";

type ResourceBody = {
  id?: string;
  kind?: ResourceKind;
  uf?: UF;
  baseName?: string;
  status?: ResourceStatusOption;
  name?: string;
  linkedBaseId?: string;
};

export async function GET() {
  await simulateLatency();

  return NextResponse.json({
    legacy: listResourcesLegacy(),
    map: getMockSnapshot().resources,
  });
}

export async function POST(request: Request) {
  await simulateLatency();

  let body: ResourceBody;

  try {
    body = (await request.json()) as ResourceBody;
  } catch {
    return NextResponse.json({ message: "Payload invalido" }, { status: 400 });
  }

  const normalizedResource: Partial<ManagedResource> = {
    id: body.id?.trim().toUpperCase(),
    kind: body.kind,
    uf: body.uf,
    baseName: body.baseName?.trim(),
    status: body.status,
    linkedBaseId: body.linkedBaseId,
  };

  if (
    normalizedResource.status !== OperationalStatus.AVAILABLE &&
    normalizedResource.status !== OperationalStatus.DISPATCHED &&
    normalizedResource.status !== OperationalStatus.MAINTENANCE
  ) {
    return NextResponse.json({ message: "Dados de recurso invalidos" }, { status: 400 });
  }

  const kind = normalizedResource.kind;

  if (!kind) {
    return NextResponse.json({ message: "Dados de recurso invalidos" }, { status: 400 });
  }

  const completeResource: Partial<ManagedResource> = {
    ...normalizedResource,
    kind,
    type: kindToResourceType(kind),
    name: normalizedResource.id,
  };

  if (!isManagedResource(completeResource)) {
    return NextResponse.json({ message: "Dados de recurso invalidos" }, { status: 400 });
  }

  return NextResponse.json({
    legacy: upsertResourceLegacy(completeResource),
  });
}
