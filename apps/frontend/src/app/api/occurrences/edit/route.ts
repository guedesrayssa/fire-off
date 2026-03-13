import { NextResponse } from "next/server";
import { simulateLatency, editMockOccurrence } from "@/lib/api/mock-db";

export async function POST(request: Request) {
  await simulateLatency();

  const body = await request.json();
  if (body.id) {
    editMockOccurrence(body.id, body);
    return NextResponse.json({ success: true });
  }

  return NextResponse.json({ error: "id not found" }, { status: 400 });
}
