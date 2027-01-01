// Keep backend route definitions here. POST requests are never retried automatically.
const routes = {
  databases: "/databases",
  activeAlerts: "/alerts/active",
  databaseAlerts: id => `/alerts/database/${id}`,
  experiments: "/experiments",
  experiment: id => `/experiments/${id}`,
  runExperiment: "/experiments/run",
  benchmark: "/benchmarks/run",
};

async function request(path, options = {}) {
  const method = options.method ?? "GET";

  const signal = method === "GET"
    ? options.signal
      ? AbortSignal.any([
          options.signal,
          AbortSignal.timeout(10000)
        ])
      : AbortSignal.timeout(10000)
    : options.signal;

  try {
    const response = await fetch(`/api${path}`, {
      ...options,
      signal
    });

    if (!response.ok) {
      const body = await response.text();
      let message = body;

      try {
        const parsed = JSON.parse(body);
        message =
          parsed.message ||
          parsed.detail ||
          parsed.error ||
          body;
      } catch {
        // Non-JSON error response
      }

      throw new Error(
        `HTTP ${response.status}${message ? ": " + message : ""}`
      );
    }

    if (response.status === 204) return null;

    return await response.json();

  } catch (err) {
    if (err.name === "TimeoutError") {
      throw new Error("Request timed out after 10 seconds.");
    }

    throw err;
  }
}
const post = (path, payload) => request(path, {
  method: "POST",
  headers: { "Content-Type": "application/json" },
  body: JSON.stringify(payload),
});
export const getDatabases = (signal) =>
  request(routes.databases, { signal });
export const getActiveAlerts = (signal) =>
  request(routes.activeAlerts, { signal });
export const getDatabaseAlerts = (id, signal) =>
  request(routes.databaseAlerts(id), { signal });
export const getExperiments = (signal) =>
  request(routes.experiments, { signal });
export const getExperiment = (id, signal) =>
  request(routes.experiment(id), { signal });
export const runExperiment = payload => post(routes.runExperiment, payload);
export const runBenchmark = payload => post(routes.benchmark, payload);
export const getHealth = (signal) => request("/monitoring/health", { signal });
export const getMetricHistory = (databaseId, signal) => request(`/monitoring/history/${databaseId}`, { signal });
export const getTopQueries = (limit = 10, signal) => request(`/queries/top?limit=${limit}`, { signal });