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

async function request(path, options) {
  const response = await fetch(`/api${path}`, options);
  if (!response.ok) {
    const body = await response.text();
    let message = body;
    try {
      const parsed = JSON.parse(body);
      message = parsed.message || parsed.detail || parsed.error || body;
    } catch { /* non-JSON error body */ }
    throw new Error(`HTTP ${response.status}${message ? ": " + message : ""}`);
  }
  if (response.status === 204) return null;
  return response.json();
}
const post = (path, payload) => request(path, {
  method: "POST",
  headers: { "Content-Type": "application/json" },
  body: JSON.stringify(payload),
});
export const getDatabases = () => request(routes.databases);
export const getActiveAlerts = () => request(routes.activeAlerts);
export const getDatabaseAlerts = id => request(routes.databaseAlerts(id));
export const getExperiments = () => request(routes.experiments);
export const getExperiment = id => request(routes.experiment(id));
export const runExperiment = payload => post(routes.runExperiment, payload);
export const runBenchmark = payload => post(routes.benchmark, payload);
