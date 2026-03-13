import { NextResponse } from "next/server";
import { simulateLatency, addMockOccurrence } from "@/lib/api/mock-db";

export async function POST(request: Request) {
  await simulateLatency();

  const body = await request.json();
  if (body) {
    addMockOccurrence(body);
    return NextResponse.json({ success: true });
  }

  return NextResponse.json({ error: "invalid occurrence" }, { status: 400 });
}
