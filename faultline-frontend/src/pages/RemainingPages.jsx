import { useEffect, useState, useCallback, useRef } from "react";
import { getDatabases, getActiveAlerts, getDatabaseAlerts,
  getExperiments, getExperiment, runExperiment, runBenchmark } from "../services/faultline";
import "./RemainingPages.css";
import { usePolling } from "../hooks/usePolling";

const expTypes = ["TRANSACTION_ROLLBACK", "CONNECTION_PRESSURE", "QUERY_SLOWDOWN"];
const fmt = (v, digits = 0) => v == null ? "—" : Number(v).toLocaleString(undefined, { maximumFractionDigits: digits });
const date = v => v ? new Date(v).toLocaleString() : "—";
const name = v => String(v ?? "Unknown").replaceAll("_", " ");

function useList(loader, interval = 0) {
  const fetcher = useCallback(async (signal) => {
    const result = await loader(signal);

    if (!Array.isArray(result)) {
      throw new Error("Expected a list from the API.");
    }

    return result;
  }, [loader]);

  const {
    data,
    loading,
    refreshing,
    error,
    refresh
  } = usePolling(fetcher, interval);

  return {
    data: data ?? [],
    loading: loading || refreshing,
    error: error ?? "",
    refresh
  };
}

function Panel({ title, subtitle, action, children }) {
  return <section className="content-card fl-panel">
    <div className="section-heading">
      <div><h2>{title}</h2>{subtitle && <p>{subtitle}</p>}</div>
      {action}
    </div>
    {children}
  </section>;
}
function Refresh({ state }) {
  return <button className="period-button" disabled={state.loading} onClick={state.refresh}>
    {state.loading ? "Loading…" : "Refresh"}
  </button>;
}
function Table({ state, columns, empty = "No records available." }) {
  return <>
    {state.error && <p className="fl-error" role="alert">{state.error}{state.data.length > 0 ? " (Showing last loaded records.)" : ""}</p>}
    {state.data.length === 0 ? <p className="fl-muted">{state.loading ? "Loading…" : state.error ? "Could not load records." : empty}</p> :
      <div className="fl-table-wrap"><table className="fl-table">
        <thead><tr>{columns.map(c => <th key={c.label}>{c.label}</th>)}</tr></thead>
        <tbody>{state.data.map((row, i) => <tr key={row.id ?? i}>
          {columns.map(c => <td key={c.label}>{c.render(row)}</td>)}
        </tr>)}</tbody>
      </table></div>}
  </>;
}
function Badge({ value }) {
  const key = String(value ?? "UNKNOWN").toUpperCase();
  const tone = ["CRITICAL", "FAILED", "ERROR"].includes(key) ? "bad" :
    ["WARNING", "ACTIVE", "RUNNING", "PENDING"].includes(key) ? "warn" :
    ["RESOLVED", "COMPLETED", "SUCCESS"].includes(key) ? "ok" : "";
  return <span className={`fl-badge ${tone}`}>{name(value)}</span>;
}
function Stat({ title, value }) {
  return <div className="fl-stat"><span>{title}</span><strong>{value}</strong></div>;
}
function NumberField({ label, value, onChange, min = 1, max }) {
  return <label className="fl-field">{label}<input type="number" required min={min} max={max} step="1" value={value} onChange={e => onChange(e.target.value)} /></label>;
}
function TestTarget({ databaseId, databaseName }) {
  if (databaseId == null) {
    return (
      <p className="fl-muted">
        Waiting for database registration...
      </p>
    );
  }

  return (
    <p className="fl-muted">
      Target: {databaseName} (ID {databaseId}).
      Run only against your local test environment.
    </p>
  );
}

export function DatabasesPage() {
  const state = useList(getDatabases, 30000);
  return <Panel title="Registered databases" subtitle="Databases registered with Faultline; registration does not establish live connectivity." action={<Refresh state={state} />}>
    <Table state={state} columns={[
      { label: "ID", render: x => x.id },
      { label: "Database", render: x => x.databaseName },
      { label: "Host", render: x => x.host },
      { label: "Port", render: x => x.port },
      { label: "Registered", render: x => date(x.createdAt) },
    ]} />
  </Panel>;
}

export function AlertsPage({ monitoredDatabaseId }) {
  const databases = useList(getDatabases);

  const [view, setView] = useState("active");
  const [selectedId, setSelectedId] = useState("");

  const databaseId =
    selectedId || String(monitoredDatabaseId ?? "");

  return (
    <Panel
      title="Database alerts"
      subtitle="Threshold and statistical anomaly alerts."
    >
      <div className="fl-form-row">
        <label className="fl-field">
          View
          <select
            value={view}
            onChange={e => setView(e.target.value)}
          >
            <option value="active">
              Active alerts
            </option>
            <option value="history">
              Database alert history
            </option>
          </select>
        </label>

        {view === "history" && (
          <label className="fl-field">
            Database
            <select
              value={databaseId}
              onChange={e => setSelectedId(e.target.value)}
            >
              <option value="" disabled>
                Select a database
              </option>

              {databases.data.map(d => (
                <option key={d.id} value={d.id}>
                  {d.databaseName}
                </option>
              ))}
            </select>
          </label>
        )}
      </div>

      {databases.error && view === "history" && (
        <p className="fl-error">
          {databases.error}
        </p>
      )}

      {view === "active" || databaseId ? (
        <AlertRecords
          key={`${view}-${databaseId}`}
          view={view}
          databaseId={databaseId}
        />
      ) : (
        <p className="fl-muted">
          Select a database to view its alert history.
        </p>
      )}
    </Panel>
  );
}

function AlertRecords({ view, databaseId }) {
  const loader = useCallback(
    (signal) =>
      view === "active"
        ? getActiveAlerts(signal)
        : getDatabaseAlerts(databaseId, signal),
    [view, databaseId]
  );
  const state = useList(loader, 30000);
  return <>
    <Refresh state={state} />
    <Table state={state} columns={[
      { label: "Database ID", render: x => x.databaseId },
      { label: "Metric", render: x => name(x.metricName) },
      { label: "Type", render: x => name(x.alertType) },
      { label: "Severity", render: x => <Badge value={x.severity} /> },
      { label: "Observed", render: x => fmt(x.observedValue, 3) },
      { label: "Threshold", render: x => fmt(x.thresholdValue, 3) },
      { label: "Status", render: x => <Badge value={x.status} /> },
      { label: "First detected", render: x => date(x.firstDetectedAt) },
      { label: "Last detected", render: x => date(x.lastDetectedAt) },
      { label: "Resolved", render: x => date(x.resolvedAt) },
      { label: "Message", render: x => <span className="fl-message">{x.message}</span> },
    ]} />
  </>;
}
export function BenchmarkPanel({ databaseId, databaseName }) {
  const [workers, setWorkers] = useState("3");
  const [warmup, setWarmup] = useState("2");
  const [measurement, setMeasurement] = useState("5");
  const [busy, setBusy] = useState(false);
  const [result, setResult] = useState(null);
  const [error, setError] = useState("");
  async function submit(e) {
    e.preventDefault();
    if (busy || databaseId == null) return;
    setBusy(true); setResult(null); setError("");
    try {
      setResult(await runBenchmark({
      databaseId,
      concurrentWorkers: Number(workers),
      warmupSeconds: Number(warmup),
      measurementSeconds: Number(measurement)
    }));
    } catch (e) { setError(e.message); }
    finally { setBusy(false); }
  }
  return <Panel title="Workload benchmark" subtitle="Measure throughput and latency under concurrent load.">
    <TestTarget
      databaseId={databaseId}
      databaseName={databaseName}
    />
    <form onSubmit={submit} className="fl-form-row">
      <NumberField
        label="Concurrent workers"
        value={workers}
        onChange={setWorkers}
        min={1}
        max={10}
      />

      <NumberField
        label="Warm-up (seconds)"
        value={warmup}
        onChange={setWarmup}
        min={1}
        max={30}
      />

      <NumberField
        label="Measurement (seconds)"
        value={measurement}
        onChange={setMeasurement}
        min={5}
        max={60}
      />
      <button
        className="fl-primary"
        disabled={busy || databaseId == null}
      >
        {busy ? "Benchmark running…" : "Run benchmark"}
      </button>
    </form>
    {busy && <p role="status" className="fl-muted">Waiting for benchmark results. Do not submit again.</p>}
    {error && <p className="fl-error" role="alert">{error}</p>}
    {result && <div className="fl-stats">
      <Stat title="Throughput" value={`${fmt(result.throughputQps, 2)} QPS`} />
      <Stat title="Average latency" value={`${fmt(result.averageLatencyMs, 3)} ms`} />
      <Stat title="P50 latency" value={`${fmt(result.p50LatencyMs, 3)} ms`} />
      <Stat title="P95 latency" value={`${fmt(result.p95LatencyMs, 3)} ms`} />
      <Stat title="P99 latency" value={`${fmt(result.p99LatencyMs, 3)} ms`} />
      <Stat title="Total requests" value={fmt(result.totalRequests)} />
      <Stat title="Successful" value={fmt(result.successfulRequests)} />
      <Stat title="Failed" value={fmt(result.failedRequests)} />
    </div>}
  </Panel>;
}

export function ExperimentsPage({ databaseId, databaseName }) {
  const [type, setType] = useState(expTypes[0]);
  const [duration, setDuration] = useState("5");
  const [busy, setBusy] = useState(false);
  const [result, setResult] = useState(null);
  const [error, setError] = useState("");
  const state = useList(getExperiments, 15000);
  const id = result?.id;
  const pending = result && ["PENDING", "RUNNING", "CREATED"].includes(result.status);
  useEffect(() => {
    if (!id || !pending) return;
    let active = true;
    const timer = setInterval(async () => {
      try {
        const next = await getExperiment(id);
        if (active) setResult(next);
      } catch (e) { if (active) setError(e.message); }
    }, 2000);
    return () => { active = false; clearInterval(timer); };
  }, [id, pending]);
  async function submit(e) {
    e.preventDefault();
    if (busy || pending || databaseId == null) return;
    setBusy(true); setResult(null); setError("");
    try {
      setResult(await runExperiment({
      databaseId,
      experimentType: type,
      durationSeconds: Number(duration)
    }));
      state.refresh();
    } catch (e) { setError(e.message); }
    finally { setBusy(false); }
  }
  return <>
    <Panel title="Failure experiments" subtitle="Execute controlled experiments on the local test database.">
      <TestTarget
        databaseId={databaseId}
        databaseName={databaseName}
      />
      <form onSubmit={submit} className="fl-form-row">
        <label className="fl-field">Experiment<select value={type} onChange={e => setType(e.target.value)}>
          {expTypes.map(t => <option key={t} value={t}>{name(t)}</option>)}
        </select></label>
        <NumberField label="Duration (seconds)" value={duration} onChange={setDuration} max={30} />
        <button
          className="fl-primary"
          disabled={busy || pending || databaseId == null}
        >
          {busy || pending
            ? "Experiment running…"
            : "Run experiment"}
        </button>
      </form>
      {error && <p className="fl-error" role="alert">{error}</p>}
      {result && <div className="fl-result" role="status">
        <Badge value={result.status ?? (result.success === true ? "SUCCESS" : result.success === false ? "FAILED" : "UNKNOWN")} />
        <p>{result.description ?? "Waiting for experiment details."}</p>
        <p className="fl-muted">Duration: {fmt(result.durationMs)} ms</p>
        {result.errorMessage && <p className="fl-error">{result.errorMessage}</p>}
      </div>}
    </Panel>
    <Panel title="Experiment history" subtitle="Previously recorded failure simulations." action={<Refresh state={state} />}>
      <Table state={state} columns={[
        { label: "ID", render: x => x.id },
        { label: "Database ID", render: x => x.databaseId },
        { label: "Experiment", render: x => name(x.experimentType) },
        { label: "Status", render: x => <Badge value={x.status} /> },
        { label: "Success", render: x => x.success == null ? "—" : x.success ? "Yes" : "No" },
        { label: "Duration (ms)", render: x => fmt(x.durationMs) },
        { label: "Completed", render: x => date(x.completedAt) },
        { label: "Description", render: x => <span className="fl-message">{x.description || x.errorMessage || "—"}</span> },
      ]} />
    </Panel>
  </>;
}

export function RecoveryPage() {
  return <Panel title="Backup and recovery" subtitle="Manual PostgreSQL logical backup and isolated restore workflow.">
    <p className="fl-muted">Recovery is currently a manual operational procedure, not an automated backend service.</p>
    <ol className="fl-steps">
      <li>Create a custom-format backup with pg_dump.</li>
      <li>Create a separate restore-test database.</li>
      <li>Restore into that database using pg_restore.</li>
      <li>Compare table counts and verify experiment records against the backup snapshot.</li>
    </ol>
    <p className="fl-muted">Previous local test: backup and restore completed and record counts matched. This is a historical manual verification, not a live recovery status.</p>
  </Panel>;
}
