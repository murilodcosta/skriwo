import { CLIENT_ID, encodeSlugPath, type PadUpdateEvent } from './client';

export interface PadStreamCallbacks {
  onOpen?: () => void;
  onRemoteUpdate: (event: PadUpdateEvent) => void;
  onError?: () => void;
}

/**
 * Opens an EventSource connection to /api/pads/{slug}/stream,
 * suppressing echo events originating from this browser tab's CLIENT_ID.
 */
export function subscribeToPadStream(slug: string, callbacks: PadStreamCallbacks): () => void {
  const es = new EventSource(`/api/pads/${encodeSlugPath(slug)}/stream`);

  es.onopen = () => {
    callbacks.onOpen?.();
  };

  es.addEventListener('pad-updated', (e: Event) => {
    try {
      const msg = e as MessageEvent<string>;
      const data = JSON.parse(msg.data) as PadUpdateEvent;
      if (data.clientId && data.clientId === CLIENT_ID) {
        return;
      }
      callbacks.onRemoteUpdate(data);
    } catch {
      // Ignore malformed event payload
    }
  });

  es.onerror = () => {
    callbacks.onError?.();
  };

  return () => {
    es.close();
  };
}
