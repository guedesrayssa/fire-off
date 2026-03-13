import { NextResponse } from "next/server";
import { getMockSnapshot, simulateLatency } from "@/lib/api/mock-db";

export async function GET() {
  await simulateLatency();

  const snapshot = getMockSnapshot();

  return NextResponse.json({
    statistics: snapshot.statistics,
    userName: snapshot.userName,
  });
}
