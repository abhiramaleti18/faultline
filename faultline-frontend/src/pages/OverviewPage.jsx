import { useCallback } from "react";

import {
  Database,
  Activity,
  Gauge,
  AlertTriangle,
  RefreshCw,
  Server
} from "lucide-react";

import MetricCard from "../components/MetricCard";
import MetricChart from "../components/MetricChart";
import SystemStatus from "../components/SystemStatus";

import { usePolling } from "../hooks/usePolling";
import { getMetricHistory } from "../services/faultline";

import {
  formatNumber,
  formatPercent,
  formatDateTime
} from "../utils/formatters";

const connectionLines = [
  {
    key: "activeConnections",
    name: "Active",
    color: "#3b82f6"
  },
  {
    key: "idleConnections",
    name: "Idle",
    color: "#14b8a6"
  },
  {
    key: "totalConnections",
    name: "Total",
    color: "#8b5cf6"
  }
];

const cacheLines = [
  {
    key: "cacheHitRatio",
    name: "Cache Hit Ratio",
    color: "#14b8a6"
  }
];

const usageLines = [
  {
    key: "connectionUsagePercent",
    name: "Connection Usage",
    color: "#3b82f6"
  }
];

function OverviewPage({
  health,
  healthLoading,
  healthError,
  healthRefreshing,
  lastUpdated,
  refreshHealth,
  databaseId,
  databaseError
}) {
  const historyFetcher = useCallback(
    (signal) => getMetricHistory(databaseId, signal),
    [databaseId]
  );

  const {
    data: historyData,
    loading: historyLoading,
    refreshing: historyRefreshing,
    error: historyRequestError,
    refresh: refreshHistory
  } = usePolling(
    historyFetcher,
    30000,
    databaseId != null
  );

  const history = historyData ?? [];

  const historyError =
    databaseError ||
    historyRequestError ||
    (databaseId == null ? healthError : null);

  const chartsLoading =
    !historyError &&
    (databaseId == null || historyLoading);

  const refreshing =
    healthRefreshing || historyRefreshing;

  function handleRefresh() {
    refreshHealth();

    if (databaseId != null) {
      refreshHistory();
    }
  }

  const metrics = [
    {
      title: "Connection Usage",
      value: formatPercent(
        health?.connectionUsagePercent
      ),
      description: "PostgreSQL server capacity",
      icon: Database,
      tone:
        health?.connectionUsagePercent >= 95
          ? "critical"
          : health?.connectionUsagePercent >= 80
            ? "warning"
            : "neutral"
    },
    {
      title: "Cache Hit Ratio",
      value: formatPercent(
        health?.cacheHitRatio
      ),
      description: "Database buffer cache efficiency",
      icon: Activity,
      tone: "neutral"
    },
    {
      title: "Active Connections",
      value: formatNumber(
        health?.activeConnections
      ),
      description: "Currently executing queries",
      icon: Gauge,
      tone: "neutral"
    },
    {
      title: "Deadlocks",
      value: formatNumber(
        health?.deadlocks
      ),
      description: "Since statistics reset",
      icon: AlertTriangle,
      tone:
        health?.deadlocks > 0
          ? "warning"
          : "neutral"
    }
  ];

  const systemInformation = [
    {
      label: "Database",
      value: health?.databaseName ?? "—"
    },
    {
      label: "Database ID",
      value: databaseId ?? "—"
    },
    {
      label: "Maximum connections",
      value: formatNumber(
        health?.maxConnections
      )
    },
    {
      label: "Total connections",
      value: formatNumber(
        health?.totalConnections
      )
    },
    {
      label: "Idle connections",
      value: formatNumber(
        health?.idleConnections
      )
    },
    {
      label: "Idle in transaction",
      value: formatNumber(
        health?.idleInTransactionConnections
      )
    },
    {
      label: "Last collected",
      value: formatDateTime(
        health?.collectedAt
      )
    }
  ];

  return (
    <div className="overview-page">

      <section className="welcome-section">
        <div>
          <p className="eyebrow">
            DATABASE MONITORING
          </p>

          <h1>Overview</h1>

          <p className="subtitle">
            Monitor database health, resource usage
            and transaction activity.
          </p>
        </div>

        <button
          className="period-button"
          onClick={handleRefresh}
          disabled={refreshing}
        >
          <RefreshCw
            size={16}
            className={refreshing ? "spinning" : ""}
          />

          {refreshing ? "Refreshing..." : "Refresh"}
        </button>
      </section>

      <SystemStatus
        health={health}
        loading={healthLoading}
        error={healthError}
        lastUpdated={lastUpdated}
      />

      <section className="section-heading">
        <div>
          <h2>Performance overview</h2>
          <p>Live PostgreSQL metrics</p>
        </div>

        <span className="refresh-label">
          Auto-refresh every 10 seconds
        </span>
      </section>

      <section className="metrics-grid">
        {metrics.map((metric) => (
          <MetricCard
            key={metric.title}
            title={metric.title}
            value={metric.value}
            description={metric.description}
            icon={metric.icon}
            tone={metric.tone}
          />
        ))}
      </section>

      <section className="section-heading">
        <div>
          <h2>Historical metrics</h2>
          <p>Latest 100 monitoring snapshots</p>
        </div>

        <span className="refresh-label">
          Auto-refresh every 30 seconds
        </span>
      </section>

      <section className="bottom-grid">

        <MetricChart
          title="Connection activity"
          subtitle="Active, idle and total connections"
          data={history}
          lines={connectionLines}
          loading={chartsLoading}
          error={historyError}
          onRetry={handleRefresh}
        />

        <article className="content-card">

          <div className="card-heading">
            <div>
              <h3>System information</h3>
              <p>Current database configuration</p>
            </div>

            <Server size={19} />
          </div>

          {systemInformation.map((item) => (
            <div
              className="info-row"
              key={item.label}
            >
              <span>{item.label}</span>
              <strong>{item.value}</strong>
            </div>
          ))}

        </article>

      </section>

      <section className="charts-grid">

        <MetricChart
          title="Cache hit ratio"
          subtitle="Historical buffer cache efficiency"
          data={history}
          lines={cacheLines}
          loading={chartsLoading}
          error={historyError}
          onRetry={handleRefresh}
          percentage
        />

        <MetricChart
          title="Connection usage"
          subtitle="Percentage of server capacity used"
          data={history}
          lines={usageLines}
          loading={chartsLoading}
          error={historyError}
          onRetry={handleRefresh}
          percentage
        />

      </section>

      <section className="section-heading">
        <div>
          <h2>Transaction statistics</h2>
          <p>Cumulative database statistics since reset</p>
        </div>
      </section>

      <section className="transaction-grid">

        <MetricCard
          title="Committed Transactions"
          value={formatNumber(
            health?.committedTransactions
          )}
          description="Successfully committed transactions"
          icon={Activity}
          tone="neutral"
        />

        <MetricCard
          title="Rolled Back Transactions"
          value={formatNumber(
            health?.rolledBackTransactions
          )}
          description="Transactions rolled back"
          icon={RefreshCw}
          tone="neutral"
        />

        <MetricCard
          title="Idle in Transaction"
          value={formatNumber(
            health?.idleInTransactionConnections
          )}
          description="Open transactions awaiting commands"
          icon={AlertTriangle}
          tone={
            health?.idleInTransactionConnections > 0
              ? "warning"
              : "neutral"
          }
        />

      </section>

    </div>
  );
}

export default OverviewPage;