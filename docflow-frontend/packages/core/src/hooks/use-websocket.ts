import { useEffect, useRef } from 'react';
import { useConversionStore } from '../stores/conversion-store';
import { API_BASE_URL } from '@docflow/shared';

export function useConversionWebSocket(userId: number | null) {
  const wsRef = useRef<WebSocket | null>(null);
  const updateFromWebSocket = useConversionStore((s) => s.updateFromWebSocket);

  useEffect(() => {
    if (!userId) return;

    const wsUrl = API_BASE_URL.replace(/^http/, 'ws') + `/ws/conversions?userId=${userId}`;
    const ws = new WebSocket(wsUrl);
    wsRef.current = ws;

    ws.onmessage = (event) => {
      try {
        const data = JSON.parse(event.data);
        updateFromWebSocket(data);
      } catch { /* ignore parse errors */ }
    };

    ws.onerror = () => { /* ignore */ };

    return () => {
      ws.close();
    };
  }, [userId, updateFromWebSocket]);

  return wsRef;
}
