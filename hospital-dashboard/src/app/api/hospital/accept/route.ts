import { NextResponse } from 'next/server';

export async function POST(req: Request) {
  try {
    const body = await req.json();
    const { requestId, hospitalId, emergencyId } = body; // Accept any of these identifiers

    if (!requestId) {
      return NextResponse.json({ error: 'Missing requestId' }, { status: 400 });
    }

    const eventId = `ev_hosp_${Date.now()}`;
    const payload = {
      eventId,
      eventType: 'HOSPITAL_ACCEPTED',
      timestamp: Date.now(),
      payload: {
        requestId,
        hospitalId,
        status: 'ACCEPTED',
        acceptedAtTimestamp: Date.now()
      }
    };

    const response = await fetch('https://ntfy.sh/aapatmitra_dispatch_v2', {
      method: 'POST',
      headers: {
        'Title': 'HOSPITAL_ACCEPTED',
        'Priority': 'urgent'
      },
      body: JSON.stringify(payload)
    });

    if (!response.ok) {
        throw new Error('Failed to broadcast to ntfy');
    }

    return NextResponse.json({ success: true });
  } catch (err) {
    console.error(err);
    return NextResponse.json({ error: 'Failed to accept' }, { status: 500 });
  }
}
