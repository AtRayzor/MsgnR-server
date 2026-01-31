import { useEffect } from "react";

export interface ServerEventCallbacks<Event, Error = unknown> {
  onEvent?: (event: Event) => void | Promise<void>;
  onError?: (error: Error) => void | Promise<void>;
}

export function useServerEvents<Event, Error = unknown>(
  route: string,
  callbacks?: ServerEventCallbacks<Event, Error>,
) {
  useEffect(() => {
    const url = `${appConfig.serverApiUrl}${String(route).startsWith("/") ? "" : "/"}${route}`;
    const source = new EventSource(url);
    const { onEvent } = callbacks ?? {};

    source.onmessage = (eventMessage) => {
      if (!onEvent) {
        return;
      }

      const eventData = JSON.parse(eventMessage.data) as Event | undefined;

      if (!eventData) {
        return;
      }

      onEvent(eventData);
    };

    return () => source.close();
  }, [callbacks, route]);
}
