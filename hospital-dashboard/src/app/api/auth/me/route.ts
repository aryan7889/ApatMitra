import { NextResponse, NextRequest } from 'next/server';
import hospitals from '@/data/hospitals.json';

export async function GET(req: NextRequest) {
  const hospitalId = req.cookies.get('hospitalId')?.value;
  if (!hospitalId) {
    return NextResponse.json({ error: 'Unauthorized' }, { status: 401 });
  }

  const hospital = hospitals.find(h => h.hospitalId === hospitalId);
  if (!hospital) {
    return NextResponse.json({ error: 'Hospital not found' }, { status: 404 });
  }

  return NextResponse.json({ hospital });
}
