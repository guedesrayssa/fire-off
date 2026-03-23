import { NextResponse } from 'next/server';
import { simulateLatency, addMockincident } from '@/lib/api/mock-db';

export async function POST(request: Request) {
  await simulateLatency();

  const body = await request.json();
  if (body) {
    addMockincident(body);
    return NextResponse.json({ success: true });
  }

  return NextResponse.json({ error: 'invalid incident' }, { status: 400 });
}
