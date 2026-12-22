import { useEffect, useRef } from 'react';
import { openMessageStream } from '../api';

const RETRY_MS = 3000;

/**
 * Real-time messages: keeps one Server-Sent Events connection open and calls `onMessage(message)` the moment the
 * server pushes a new message. If the connection drops it reconnects after a few seconds.
 */
export function useMessageStream(onMessage, enabled = true) {
  const latest = useRef(onMessage);
  useEffect(() => {
    latest.current = onMessage;
  });

  useEffect(() => {
    if (!enabled) return undefined;
    const controller = new AbortController();
    let retryTimer;

    const connect = async () => {
      try {
        const response = await openMessageStream(controller.signal);
        if (!response.ok || !response.body) throw new Error('stream refused');
        const reader = response.body.getReader();
        const decoder = new TextDecoder();
        let buffer = '';
        for (;;) {
          const { done, value } = await reader.read();
          if (done) break;
          buffer += decoder.decode(value, { stream: true });
          // Events are separated by a blank line: "event: message\ndata: {...}".
          const events = buffer.split(/\r?\n\r?\n/);
          buffer = events.pop();
          events.forEach((raw) => {
            const name = /^event:\s*(.+)$/m.exec(raw)?.[1];
            const data = /^data:\s*(.+)$/m.exec(raw)?.[1];
            if (name === 'message' && data) {
              try { latest.current(JSON.parse(data)); } catch { /* ignore a broken event */ }
            }
          });
        }
      } catch {
        // Closed on purpose, or the network dropped: fall through to the retry below.
      }
      if (!controller.signal.aborted) retryTimer = setTimeout(connect, RETRY_MS);
    };

    connect();
    return () => {
      controller.abort();
      clearTimeout(retryTimer);
    };
  }, [enabled]);
}
