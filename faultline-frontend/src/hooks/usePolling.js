import { useEffect, useState, useRef, useCallback } from "react";

export function usePolling(
  fetcher,
  intervalMs = 10000,
  enabled = true
) {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [refreshing, setRefreshing] = useState(false);
  const [error, setError] = useState(null);
  const [lastUpdated, setLastUpdated] = useState(null);

  const refreshRef = useRef(null);

  const refresh = useCallback(() => {
    refreshRef.current?.();
  }, []);

  useEffect(() => {
    if (!enabled) {
      setLoading(false);
      setRefreshing(false);
      return;
    }

    let cancelled = false;
    let running = false;
    let timeoutId;
    let controller;

    setData(null);
    setError(null);
    setLastUpdated(null);
    setLoading(true);

    async function poll() {
      if (cancelled || running) return;

      running = true;
      clearTimeout(timeoutId);

      controller = new AbortController();
      setRefreshing(true);

      try {
        const result = await fetcher(controller.signal);

        if (!cancelled) {
          setData(result);
          setError(null);
          setLastUpdated(new Date());
        }
      } catch (err) {
        if (!cancelled && err.name !== "AbortError") {
          setError(err.message);
        }
      } finally {
        running = false;

        if (!cancelled) {
          setLoading(false);
          setRefreshing(false);

          if (intervalMs > 0) {
            timeoutId = setTimeout(poll, intervalMs);
            }
        }
      }
    }

    refreshRef.current = poll;

    poll();

    return () => {
      cancelled = true;
      refreshRef.current = null;
      clearTimeout(timeoutId);
      controller?.abort();
    };
  }, [fetcher, intervalMs, enabled]);

  return {
    data,
    loading: enabled && loading,
    refreshing: enabled && refreshing,
    error,
    lastUpdated,
    refresh
  };
}