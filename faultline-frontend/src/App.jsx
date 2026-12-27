import "./App.css";
import { useState, useEffect, useCallback } from "react";
import { getTopQueries } from "./services/queries";
import {
  BenchmarkPanel,
  DatabasesPage,
  AlertsPage,
  ExperimentsPage,
  RecoveryPage
} from "./pages/RemainingPages";
import {
  Activity,
  Database,
  Gauge,
  Bell,
  FlaskConical,
  ShieldCheck,
  ArrowUpRight,
  Sun,
  Moon,
  Menu,
  Search,
  ChevronDown
} from "lucide-react";

import {
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend,
  ResponsiveContainer
} from "recharts";

import { getMetricHistory } from "./services/metrics";

const navigation = [
  { name: "Overview", icon: Gauge },
  { name: "Databases", icon: Database },
  { name: "Performance", icon: Activity },
  { name: "Alerts", icon: Bell },
  { name: "Experiments", icon: FlaskConical },
  { name: "Recovery", icon: ShieldCheck }
];

function App() {
  const [darkMode, setDarkMode] = useState(true);
  const [activePage, setActivePage] = useState("Overview");
  const [sidebarOpen, setSidebarOpen] = useState(true);

  const [health, setHealth] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState(null);
  const [lastUpdated, setLastUpdated] = useState(null);

  const [history, setHistory] = useState([]);
  const [historyLoading, setHistoryLoading] = useState(true);
  const [historyError, setHistoryError] = useState(null);

  const [topQueries, setTopQueries] = useState([]);
  const [queriesLoading, setQueriesLoading] = useState(true);
  const [queriesError, setQueriesError] = useState(null);

  const fetchTopQueries = useCallback(async () => {
    try {
      setQueriesLoading(true);
      setQueriesError(null);

      const data = await getTopQueries(10);
      setTopQueries(data);
    } catch (err) {
      setQueriesError(err.message);
    } finally {
      setQueriesLoading(false);
    }
  }, []);

  const fetchHealth = useCallback(async () => {
    try {
      const response = await fetch("/api/monitoring/health");

      if (!response.ok) {
        throw new Error(`Server returned ${response.status}`);
      }

      const data = await response.json();

      setHealth(data);
      setError(null);
      setLastUpdated(new Date());
    } catch (err) {
      setError(err.message);
    } finally {
      setLoading(false);
    }
  }, []);

  // Fetch historical database metrics
  const fetchHistory = useCallback(async () => {
    try {
      const data = await getMetricHistory(3);

      setHistory(data);
      setHistoryError(null);
    } catch (err) {
      setHistoryError(err.message);
    } finally {
      setHistoryLoading(false);
    }
  }, []);

  // Start automatic monitoring refresh
  useEffect(() => {
    fetchHealth();

    const interval = setInterval(fetchHealth, 10000);

    return () => clearInterval(interval);
  }, [fetchHealth]);

  // Start historical metrics refresh
  useEffect(() => {
    fetchHistory();

    const interval = setInterval(fetchHistory, 30000);

    return () => clearInterval(interval);
  }, [fetchHistory]);

  useEffect(() => {
    fetchTopQueries();

    const interval = setInterval(fetchTopQueries, 30000);

    return () => clearInterval(interval);
  }, [fetchTopQueries]);

  // Dashboard metric cards
  const metrics = health
    ? [
        {
          title: "Connection Usage",
          value: `${health.connectionUsagePercent ?? 0}%`,
          change: "Live value",
          icon: Database
        },
        {
          title: "Cache Hit Ratio",
          value: `${health.cacheHitRatio ?? 0}%`,
          change: "Live value",
          icon: Activity
        },
        {
          title: "Active Connections",
          value: health.activeConnections ?? 0,
          change: "Live value",
          icon: Gauge
        },
        {
          title: "Deadlocks",
          value: health.deadlocks ?? 0,
          change: "Live value",
          icon: Bell
        }
      ]
    : [];

  const formatTime = (time) => {
    if (!time) return "Not available";

    return new Date(time).toLocaleTimeString();
  };

  const formatChartTime = (value) => {
    if (!value) return "";

    return new Date(value).toLocaleTimeString([], {
      hour: "2-digit",
      minute: "2-digit"
    });
  };

  const chartTooltipStyle = {
    backgroundColor: darkMode ? "#1c1f27" : "#ffffff",
    border: `1px solid ${darkMode ? "#444" : "#ddd"}`,
    borderRadius: "8px",
    color: darkMode ? "#ffffff" : "#17191f"
  };

  return (
    <div className={darkMode ? "app dark" : "app light"}>

      {/* Sidebar */}
      <aside className={`sidebar ${sidebarOpen ? "" : "collapsed"}`}>
        <div className="brand">
          <div className="brand-icon">
            <Activity size={23} />
          </div>

          {sidebarOpen && (
            <div>
              <h2>FAULTLINE</h2>
              <span>DATABASE INTELLIGENCE</span>
            </div>
          )}
        </div>
          
        <div className="nav-section">
          {sidebarOpen && <p className="nav-label">WORKSPACE</p>}

          {navigation.map((item) => {
            const Icon = item.icon;

            return (
              <button
                key={item.name}
                className={`nav-item ${
                  activePage === item.name ? "active" : ""
                }`}
                onClick={() => setActivePage(item.name)}
                title={item.name}
              >
                <Icon size={19} />
                {sidebarOpen && <span>{item.name}</span>}
              </button>
            );
          })}
        </div>

        <div className="sidebar-bottom">
          <div className="status-indicator">
            <span className="status-dot"></span>

            {sidebarOpen && (
              <span>
                {error ? "Backend disconnected" : "System operational"}
              </span>
            )}
          </div>

          {sidebarOpen && (
            <span className="version">FAULTLINE v1.0</span>
          )}
        </div>
      </aside>

      {/* Main content */}
      <main className="main-content">

        {/* Header */}
        <header className="topbar">
          <div className="header-left">
            <button
              className="icon-button"
              onClick={() => setSidebarOpen(!sidebarOpen)}
            >
              <Menu size={20} />
            </button>

            <div className="breadcrumb">
              <span>Workspace</span>
              <span>/</span>
              <strong>{activePage}</strong>
            </div>
          </div>

          <div className="header-actions">
            <button className="icon-button">
              <Search size={19} />
            </button>

            <button className="icon-button notification-button">
              <Bell size={19} />
              <span className="notification-dot"></span>
            </button>

            <button
              className="theme-button"
              onClick={() => setDarkMode(!darkMode)}
              title="Toggle theme"
            >
              {darkMode ? <Sun size={18} /> : <Moon size={18} />}
              <span>{darkMode ? "Light mode" : "Dark mode"}</span>
            </button>

            <div className="profile">
              <div className="avatar">A</div>
              <ChevronDown size={15} />
            </div>
          </div>
        </header>

        <div className="dashboard">

          {/* Welcome section */}
          <section className="welcome-section">
            <div>
              <p className="eyebrow">
                DATABASE MONITORING / {activePage.toUpperCase()}
              </p>

              <h1>{activePage}</h1>

              <p className="subtitle">
                Monitor your database infrastructure and reliability.
              </p>
            </div>

            <div className="database-selector">
              <span className="status-dot"></span>
              <span>{health?.databaseName ?? "Loading database..."}</span>
              <ChevronDown size={16} />
            </div>
          </section>

          {activePage === "Overview" && (
            <>
          {/* System status */}
          <section className="system-banner">
            <div className="banner-icon">
              <ShieldCheck size={22} />
            </div>

            <div>
              <strong>
                {loading
                  ? "Connecting to database..."
                  : error
                    ? "Database connection unavailable"
                    : "Database systems operational"}
              </strong>

              <p>
                {loading
                  ? "Fetching live monitoring metrics."
                  : error
                    ? `Unable to fetch metrics: ${error}`
                    : `Monitoring services are responding. Last updated: ${formatTime(lastUpdated)}`}
              </p>
            </div>

            <span className="healthy-badge">
              {loading ? "LOADING" : error ? "OFFLINE" : "HEALTHY"}
            </span>
          </section>

          {/* Metric cards */}
          <BenchmarkPanel />
          <section className="section-heading">
            <div>
              <h2>Performance overview</h2>
              <p>Live database metrics · Refreshes every 10 seconds</p>
            </div>

            <button className="period-button" onClick={fetchHealth}>
              Refresh now <Activity size={15} />
            </button>
          </section>

          <section className="metrics-grid">
            {loading && !health ? (
              <p>Loading database metrics...</p>
            ) : error && !health ? (
              <p>Metrics unavailable. Check your backend connection.</p>
            ) : (
              metrics.map((metric) => {
                const Icon = metric.icon;

                return (
                  <article className="metric-card" key={metric.title}>
                    <div className="metric-top">
                      <span>{metric.title}</span>

                      <div className="metric-icon">
                        <Icon size={19} />
                      </div>
                    </div>

                    <h3>{metric.value}</h3>

                    <div className="metric-change positive">
                      <ArrowUpRight size={15} />
                      <span>{metric.change}</span>
                    </div>
                  </article>
                );
              })
            )}
          </section>

          {/* Historical charts */}
          <section className="section-heading">
            <div>
              <h2>Historical performance</h2>
              <p>Database metrics collected over time</p>
            </div>
          </section>

          <section className="bottom-grid">

            {/* Connection activity */}
            <article className="content-card">
              <div className="card-heading">
                <div>
                  <h3>Database activity</h3>
                  <p>Historical connection activity</p>
                </div>

                <Activity size={19} />
              </div>

              {historyLoading ? (
                <div className="chart-placeholder">
                  <p>Loading historical metrics...</p>
                </div>
              ) : historyError ? (
                <div className="chart-placeholder">
                  <p>Unable to load metrics: {historyError}</p>
                  <button onClick={fetchHistory}>Retry</button>
                </div>
              ) : history.length === 0 ? (
                <div className="chart-placeholder">
                  <p>No historical metrics available.</p>
                </div>
              ) : (
                <div style={{ width: "100%", height: 320 }}>
                  <ResponsiveContainer width="100%" height="100%">
                    <LineChart
                      data={history}
                      margin={{
                        top: 10,
                        right: 20,
                        left: 0,
                        bottom: 5
                      }}
                    >
                      <CartesianGrid
                        strokeDasharray="3 3"
                        stroke={darkMode ? "#444" : "#ddd"}
                      />

                      <XAxis
                        dataKey="recordedAt"
                        tickFormatter={formatChartTime}
                        stroke={darkMode ? "#999" : "#666"}
                      />

                      <YAxis stroke={darkMode ? "#999" : "#666"} />

                      <Tooltip
                        labelFormatter={(value) =>
                          new Date(value).toLocaleString()
                        }
                        contentStyle={chartTooltipStyle}
                      />

                      <Legend />

                      <Line
                        type="monotone"
                        dataKey="activeConnections"
                        name="Active"
                        stroke="#e5484d"
                        strokeWidth={2}
                        dot={false}
                      />

                      <Line
                        type="monotone"
                        dataKey="idleConnections"
                        name="Idle"
                        stroke="#3b9ddd"
                        strokeWidth={2}
                        dot={false}
                      />

                      <Line
                        type="monotone"
                        dataKey="totalConnections"
                        name="Total"
                        stroke="#a78bfa"
                        strokeWidth={2}
                        dot={false}
                      />
                    </LineChart>
                  </ResponsiveContainer>
                </div>
              )}
            </article>

            {/* Cache hit ratio */}
            <article className="content-card">
              <div className="card-heading">
                <div>
                  <h3>Cache hit ratio</h3>
                  <p>Historical buffer cache performance</p>
                </div>

                <Activity size={19} />
              </div>

              {historyLoading ? (
                <div className="chart-placeholder">
                  <p>Loading cache metrics...</p>
                </div>
              ) : historyError ? (
                <div className="chart-placeholder">
                  <p>{historyError}</p>
                </div>
              ) : history.length === 0 ? (
                <div className="chart-placeholder">
                  <p>No historical metrics available.</p>
                </div>
              ) : (
                <div style={{ width: "100%", height: 260 }}>
                  <ResponsiveContainer width="100%" height="100%">
                    <LineChart data={history}>
                      <CartesianGrid
                        strokeDasharray="3 3"
                        stroke={darkMode ? "#444" : "#ddd"}
                      />

                      <XAxis
                        dataKey="recordedAt"
                        tickFormatter={formatChartTime}
                        stroke={darkMode ? "#999" : "#666"}
                      />

                      <YAxis
                        domain={[0, 100]}
                        stroke={darkMode ? "#999" : "#666"}
                      />

                      <Tooltip
                        formatter={(value) => [
                          `${value}%`,
                          "Cache hit ratio"
                        ]}
                        labelFormatter={(value) =>
                          new Date(value).toLocaleString()
                        }
                        contentStyle={chartTooltipStyle}
                      />

                      <Line
                        type="monotone"
                        dataKey="cacheHitRatio"
                        name="Cache hit ratio"
                        stroke="#3b9ddd"
                        strokeWidth={2}
                        dot={false}
                        connectNulls={false}
                      />
                    </LineChart>
                  </ResponsiveContainer>
                </div>
              )}
            </article>

            {/* Connection usage */}
            <article className="content-card">
              <div className="card-heading">
                <div>
                  <h3>Connection usage</h3>
                  <p>PostgreSQL connection capacity</p>
                </div>

                <Database size={19} />
              </div>

              {historyLoading ? (
                <div className="chart-placeholder">
                  <p>Loading connection metrics...</p>
                </div>
              ) : historyError ? (
                <div className="chart-placeholder">
                  <p>{historyError}</p>
                </div>
              ) : history.length === 0 ? (
                <div className="chart-placeholder">
                  <p>No historical metrics available.</p>
                </div>
              ) : (
                <div style={{ width: "100%", height: 260 }}>
                  <ResponsiveContainer width="100%" height="100%">
                    <LineChart data={history}>
                      <CartesianGrid
                        strokeDasharray="3 3"
                        stroke={darkMode ? "#444" : "#ddd"}
                      />

                      <XAxis
                        dataKey="recordedAt"
                        tickFormatter={formatChartTime}
                        stroke={darkMode ? "#999" : "#666"}
                      />

                      <YAxis
                        domain={[0, 100]}
                        stroke={darkMode ? "#999" : "#666"}
                      />

                      <Tooltip
                        formatter={(value) => [
                          `${value}%`,
                          "Connection usage"
                        ]}
                        labelFormatter={(value) =>
                          new Date(value).toLocaleString()
                        }
                        contentStyle={chartTooltipStyle}
                      />

                      <Line
                        type="monotone"
                        dataKey="connectionUsagePercent"
                        name="Connection usage"
                        stroke="#e5484d"
                        strokeWidth={2}
                        dot={false}
                        connectNulls={false}
                      />
                    </LineChart>
                  </ResponsiveContainer>
                </div>
              )}
            </article>

            {/* System information */}
            <article className="content-card">
              <div className="card-heading">
                <div>
                  <h3>System information</h3>
                  <p>Current database configuration</p>
                </div>

                <Database size={19} />
              </div>

              <div className="info-row">
                <span>Database</span>
                <strong>{health?.databaseName ?? "—"}</strong>
              </div>

              <div className="info-row">
                <span>Max connections</span>
                <strong>{health?.maxConnections ?? "—"}</strong>
              </div>

              <div className="info-row">
                <span>Total connections</span>
                <strong>{health?.totalConnections ?? "—"}</strong>
              </div>

              <div className="info-row">
                <span>Idle connections</span>
                <strong>{health?.idleConnections ?? "—"}</strong>
              </div>

              <div className="info-row">
                <span>Committed transactions</span>
                <strong>{health?.committedTransactions ?? "—"}</strong>
              </div>

              <div className="info-row">
                <span>Rolled back transactions</span>
                <strong>{health?.rolledBackTransactions ?? "—"}</strong>
              </div>
            </article>

          </section>

            </>
          )}

          {activePage === "Performance" && (
            <>
          {/* Top expensive queries */}
          <section className="section-heading">
            <div>
              <h2>Top Expensive Queries</h2>
              <p>
                PostgreSQL queries ranked by cumulative execution time
              </p>
            </div>

            <button
              className="period-button"
              onClick={fetchTopQueries}
              disabled={queriesLoading}
            >
              {queriesLoading ? "Refreshing..." : "Refresh queries"}
              <Activity size={15} />
            </button>
          </section>

          <section className="content-card">
            {queriesLoading && topQueries.length === 0 ? (
              <div className="chart-placeholder">
                <p>Loading query statistics...</p>
              </div>
            ) : queriesError && topQueries.length === 0 ? (
              <div className="chart-placeholder">
                <p>Unable to load query statistics: {queriesError}</p>
                <button onClick={fetchTopQueries}>Retry</button>
              </div>
            ) : topQueries.length === 0 ? (
              <div className="chart-placeholder">
                <p>No query statistics available yet.</p>
              </div>
            ) : (
              <>
                {queriesError && (
                  <p className="error-message">
                    Refresh failed: {queriesError}. Showing the last
                    successfully loaded results.
                  </p>
                )}

                <div className="table-container">
                  <table>
                    <thead>
                      <tr>
                        <th>Query</th>
                        <th>Calls</th>
                        <th>Total (ms)</th>
                        <th>Mean (ms)</th>
                        <th>Rows</th>
                        <th>Buffer Hits</th>
                        <th>Disk Reads</th>
                      </tr>
                    </thead>

                    <tbody>
                      {topQueries.map((item, index) => (
                        <tr key={`${item.queryId ?? "query"}-${index}`}>
                          <td className="query-cell">
                            <code title={item.query ?? ""}>
                              {item.query ?? "Query text unavailable"}
                            </code>
                          </td>
                          <td>{(item.calls ?? 0).toLocaleString()}</td>
                          <td>
                            {(item.totalExecutionTimeMs ?? 0).toFixed(2)}
                          </td>
                          <td>
                            {(item.meanExecutionTimeMs ?? 0).toFixed(3)}
                          </td>
                          <td>{(item.rowsReturned ?? 0).toLocaleString()}</td>
                          <td>
                            {(item.sharedBlocksHit ?? 0).toLocaleString()}
                          </td>
                          <td>
                            {(item.sharedBlocksRead ?? 0).toLocaleString()}
                          </td>
                        </tr>
                      ))}
                    </tbody>
                  </table>
                </div>
              </>
            )}
          </section>

            </>
          )}
          {activePage === "Databases" && <DatabasesPage />}
          {activePage === "Alerts" && <AlertsPage />}
          {activePage === "Experiments" && <ExperimentsPage />}
          {activePage === "Recovery" && <RecoveryPage />}
          {/* Footer */}
          <footer>
            <span>FAULTLINE DATABASE INTELLIGENCE</span>
            <span>Live monitoring · v1.0</span>
          </footer>

        </div>
      </main>
    </div>
  );
}

export default App;
