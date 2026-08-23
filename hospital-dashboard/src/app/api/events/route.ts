import { NextRequest } from 'next/server';
import https from 'https';

export const runtime = 'nodejs';
export const dynamic = 'force-dynamic';

export async function GET(req: NextRequest) {
  const hospitalId = req.cookies.get('hospitalId')?.value;
  
  if (!hospitalId) {
    return new Response('Unauthorized', { status: 401 });
  }

  const encoder = new TextEncoder();
  
  let httpsReq: any = null;

  const stream = new ReadableStream({
    start(controller) {
      controller.enqueue(encoder.encode(': connected\n\n'));

      httpsReq = https.get('https://ntfy.sh/aapatmitra_dispatch_v2/json?since=1h', {
        headers: { 'Accept': 'application/x-ndjson' },
        rejectUnauthorized: false
      }, (res) => {
        let buffer = '';
        
        res.on('data', (chunk) => {
          buffer += chunk.toString('utf-8');
          const lines = buffer.split('\n');
          buffer = lines.pop() || '';
          
          for (const line of lines) {
            if (!line.trim()) continue;
            try {
              const ntfyEvent = JSON.parse(line);
              
              if (ntfyEvent.event === 'keepalive' || ntfyEvent.event === 'open') {
                try { controller.enqueue(encoder.encode(': keepalive\n\n')); } catch(e){}
                continue;
              }

              if (ntfyEvent.event === 'message' && ntfyEvent.message) {
                const envelope = JSON.parse(ntfyEvent.message);
                
                // FILTER: Only send if hospitalId matches
                const destHospitalId = envelope.payload?.hospitalId;
                
                console.log(`[SSE] Received ${envelope.eventType} for hospital: ${destHospitalId}. Our hospital: ${hospitalId}`);

                if (destHospitalId === hospitalId || !destHospitalId) {
                  console.log(`[SSE] Forwarding ${envelope.eventType} to client...`);
                  try {
                      controller.enqueue(encoder.encode(`data: ${JSON.stringify(envelope)}\n\n`));
                  } catch(e) {
                      console.error('Failed to enqueue', e);
                  }
                } else {
                  console.log(`[SSE] Filtered out ${envelope.eventType} (dest: ${destHospitalId} != ${hospitalId})`);
                }
              }
            } catch (e) {
              console.error('Parse error', e);
            }
          }
        });

        res.on('end', () => {
          try { controller.close(); } catch(e){}
        });

        res.on('error', (err) => {
          try { controller.error(err); } catch(e){}
        });
      });

      httpsReq.on('error', (err: any) => {
        try { controller.error(err); } catch(e){}
      });
      
      req.signal.addEventListener('abort', () => {
         console.log('[SSE] Client disconnected, destroying https request');
         if (httpsReq) httpsReq.destroy();
      });
    },
    cancel() {
        if (httpsReq) httpsReq.destroy();
    }
  });

  return new Response(stream, {
    headers: {
      'Content-Type': 'text/event-stream',
      'Cache-Control': 'no-cache, no-transform',
      'Connection': 'keep-alive',
      'X-Accel-Buffering': 'no'
    }
  });
}
