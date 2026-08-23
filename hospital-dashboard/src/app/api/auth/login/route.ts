import { NextResponse } from 'next/server';
import hospitals from '@/data/hospitals.json';

export async function POST(req: Request) {
  try {
    const { hospitalId } = await req.json();
    const hospital = hospitals.find(h => h.hospitalId === hospitalId);
    
    if (!hospital) {
      return NextResponse.json({ error: 'Invalid hospital ID' }, { status: 401 });
    }
    
    const response = NextResponse.json({ success: true, hospital });
    response.cookies.set('hospitalId', hospital.hospitalId, { path: '/', maxAge: 60 * 60 * 24 * 7 });
    return response;
  } catch (err) {
    return NextResponse.json({ error: 'Bad request' }, { status: 400 });
  }
}
export async function GET() {
    return NextResponse.json(hospitals);
}
