import { NextResponse } from "next/server";
import { simulateLatency, acceptOccurrenceAllocation } from "@/lib/api/mock-db";

export async function POST(request: Request) {
  await simulateLatency();

  const body = await request.json();
  if (body.id) {
    acceptOccurrenceAllocation(body.id);
    return NextResponse.json({ success: true });
  }

  return NextResponse.json({ error: "id not found" }, { status: 400 });
}
