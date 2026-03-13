import { NextResponse } from "next/server";
import { getMockSnapshot, simulateLatency } from "@/lib/api/mock-db";

export const dynamic = "force-dynamic";

export async function GET() {
  await simulateLatency();

  const snapshot = getMockSnapshot();

  return NextResponse.json({
    incidents: snapshot.incidents,
    kanban: snapshot.kanbanOccurrences,
    unattended: snapshot.unattendedOccurrences,
    ongoing: snapshot.ongoingOccurrences,
  });
}
