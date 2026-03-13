import { NextResponse } from "next/server";
import { simulateLatency, updateMockOccurrenceStatus } from "@/lib/api/mock-db";
import { IncidentStatus } from "@/types";

export async function POST(request: Request) {
  await simulateLatency();

  const body = await request.json();
  if (body.id) {
    updateMockOccurrenceStatus(body.id, body.status as IncidentStatus);
    return NextResponse.json({ success: true });
  }

  return NextResponse.json({ error: "id not found" }, { status: 400 });
}
