import { NextResponse } from 'next/server';
import { simulateLatency, updateMockincidentStatus } from '@/lib/api/mock-db';
import { IncidentStatus } from '@/types';

export async function POST(request: Request) {
  await simulateLatency();

  const body = await request.json();
  if (body.id) {
    updateMockincidentStatus(body.id, body.status as IncidentStatus);
    return NextResponse.json({ success: true });
  }

  return NextResponse.json({ error: 'id not found' }, { status: 400 });
}
