import { useState, useCallback, useMemo } from "react";

import {
  Activity,
  RefreshCw,
  Search,
  Database,
  Clock,
  Zap,
  ArrowUpDown,
  ChevronDown,
  ChevronUp
} from "lucide-react";

import MetricCard from "../components/MetricCard";

import { BenchmarkPanel } from "./RemainingPages";

import { usePolling } from "../hooks/usePolling";

import { getTopQueries } from "../services/faultline";

import {
  formatNumber,
  formatTime
} from "../utils/formatters";

const columns = [
  {
    key: "calls",
    label: "Calls"
  },
  {
    key: "totalExecutionTimeMs",
    label: "Total Time (ms)"
  },
  {
    key: "meanExecutionTimeMs",
    label: "Mean Time (ms)"
  },
  {
    key: "rowsReturned",
    label: "Rows"
  },
  {
    key: "sharedBlocksHit",
    label: "Blocks Hit"
  },
  {
    key: "sharedBlocksRead",
    label: "Blocks Read"
  }
];

function PerformancePage({
  databaseId,
  databaseName,
  databaseError
}) {
  const [limit, setLimit] = useState(10);

  const [search, setSearch] = useState("");

  const [expandedQuery, setExpandedQuery] =
    useState(null);

  const [sortConfig, setSortConfig] = useState({
    key: "totalExecutionTimeMs",
    direction: "desc"
  });

  const queryFetcher = useCallback(
    (signal) => getTopQueries(limit, signal),
    [limit]
  );

  const {
    data,
    loading,
    refreshing,
    error,
    lastUpdated,
    refresh
  } = usePolling(queryFetcher, 30000);

  const queries = useMemo(
    () => data ?? [],
    [data]
  );

  const filteredQueries = useMemo(() => {
    const searchTerm = search.trim().toLowerCase();

    const filtered = queries.filter((item) =>
      (item.query ?? "")
        .toLowerCase()
        .includes(searchTerm)
    );

    return filtered.sort((a, b) => {
      const first = Number(a[sortConfig.key] ?? 0);
      const second = Number(b[sortConfig.key] ?? 0);

      return sortConfig.direction === "asc"
        ? first - second
        : second - first;
    });
  }, [queries, search, sortConfig]);

  const statistics = useMemo(() => {
    const totalCalls = queries.reduce(
      (sum, item) => sum + Number(item.calls ?? 0),
      0
    );

    const totalExecutionTime = queries.reduce(
      (sum, item) =>
        sum + Number(item.totalExecutionTimeMs ?? 0),
      0
    );

    const averageLatency =
      totalCalls > 0
        ? totalExecutionTime / totalCalls
        : null;

    const highestMeanLatency = queries.length
      ? Math.max(
          ...queries.map((item) =>
            Number(item.meanExecutionTimeMs ?? 0)
          )
        )
      : null;

    return {
      totalCalls,
      totalExecutionTime,
      averageLatency,
      highestMeanLatency
    };
  }, [queries]);

  function handleSort(key) {
    setSortConfig((previous) => ({
      key,
      direction:
        previous.key === key &&
        previous.direction === "desc"
          ? "asc"
          : "desc"
    }));
  }

  function handleLimitChange(event) {
    setLimit(Number(event.target.value));
    setExpandedQuery(null);
  }

  function toggleQuery(key) {
    setExpandedQuery((previous) =>
      previous === key ? null : key
    );
  }

  function formatMilliseconds(value) {
    return value == null
      ? "—"
      : `${formatNumber(value, 3)} ms`;
  }

  const metrics = [
    {
      title: "Total Calls",
      value: data == null
        ? "—"
        : formatNumber(statistics.totalCalls),
      description: "Executions across fetched queries",
      icon: Database
    },
    {
      title: "Total Execution Time",
      value: data == null
        ? "—"
        : formatMilliseconds(
            statistics.totalExecutionTime
          ),
      description: "Cumulative execution time",
      icon: Clock
    },
    {
      title: "Average Latency",
      value: formatMilliseconds(
        statistics.averageLatency
      ),
      description: "Weighted average per execution",
      icon: Activity
    },
    {
      title: "Highest Mean Latency",
      value: formatMilliseconds(
        statistics.highestMeanLatency
      ),
      description: "Highest query average",
      icon: Zap
    }
  ];

  return (
    <div className="performance-page">

      <section className="welcome-section">
        <div>
          <p className="eyebrow">
            QUERY INTELLIGENCE
          </p>

          <h1>Performance</h1>

          <p className="subtitle">
            Analyze SQL execution patterns, identify
            expensive queries and benchmark workloads.
          </p>
        </div>

        <button
          className="period-button"
          onClick={refresh}
          disabled={refreshing}
        >
          <RefreshCw
            size={16}
            className={refreshing ? "spinning" : ""}
          />

          {refreshing ? "Refreshing..." : "Refresh"}
        </button>
      </section>

      <section className="section-heading">
        <div>
          <h2>Query statistics</h2>

          <p>
            Aggregated statistics for the top {limit} queries
            by total execution time
          </p>
        </div>

        <span className="refresh-label">
          Auto-refresh every 30 seconds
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
            tone="neutral"
          />
        ))}
      </section>

      <section className="content-card queries-card">

        <div className="card-heading">
          <div>
            <h3>Top SQL queries</h3>

            <p>
              Execution statistics from pg_stat_statements
            </p>
          </div>

          <Database size={20} />
        </div>

        <div className="query-toolbar">

          <div className="query-search">
            <Search size={17} />

            <input
              type="search"
              placeholder="Search SQL queries..."
              aria-label="Search SQL queries"
              value={search}
              onChange={(event) =>
                setSearch(event.target.value)
              }
            />
          </div>

          <div className="query-controls">

            <select
              className="query-limit"
              aria-label="Number of queries"
              value={limit}
              onChange={handleLimitChange}
            >
              <option value={10}>Top 10</option>
              <option value={25}>Top 25</option>
              <option value={50}>Top 50</option>
              <option value={100}>Top 100</option>
            </select>

          </div>

        </div>

        {error && (
          <div className="fl-error" role="alert">
            <p>{error}</p>

            {queries.length > 0 && (
              <p>Showing previously loaded records.</p>
            )}

            <button
              className="period-button"
              onClick={refresh}
              disabled={refreshing}
            >
              Retry
            </button>
          </div>
        )}

        {loading ? (
          <div className="chart-placeholder">
            <p>Loading query statistics...</p>
          </div>
        ) : filteredQueries.length === 0 && !error ? (
          <div className="chart-placeholder">
            <p>
              {search
                ? "No matching queries found."
                : "No query statistics available."}
            </p>
          </div>
        ) : filteredQueries.length > 0 ? (

          <div className="table-container">

            <table className="query-table">

              <thead>
                <tr>
                  <th>#</th>
                  <th>SQL Query</th>

                  {columns.map((column) => (
                    <th
                      key={column.key}
                      aria-sort={
                        sortConfig.key === column.key
                          ? sortConfig.direction === "asc"
                            ? "ascending"
                            : "descending"
                          : "none"
                      }
                    >
                      <button
                        className="sort-button"
                        onClick={() =>
                          handleSort(column.key)
                        }
                      >
                        {column.label}

                        {sortConfig.key === column.key ? (
                          sortConfig.direction === "asc" ? (
                            <ChevronUp size={14} />
                          ) : (
                            <ChevronDown size={14} />
                          )
                        ) : (
                          <ArrowUpDown size={14} />
                        )}
                      </button>
                    </th>
                  ))}

                </tr>
              </thead>

              <tbody>

                {filteredQueries.map((item, index) => {
                  const key =
                    `${item.queryId}-${item.query}`;

                  const expanded =
                    expandedQuery === key;

                  return (
                    <tr key={`${key}-${index}`}>

                      <td>{index + 1}</td>

                      <td
                        className={
                          expanded
                            ? "query-cell expanded"
                            : "query-cell"
                        }
                      >
                        <button
                          className="query-toggle"
                          onClick={() => toggleQuery(key)}
                          aria-expanded={expanded}
                          title="Expand or collapse SQL"
                        >
                          {expanded ? (
                            <ChevronUp size={15} />
                          ) : (
                            <ChevronDown size={15} />
                          )}

                          <code>
                            {item.query ?? "Unavailable"}
                          </code>
                        </button>
                      </td>

                      <td>
                        {formatNumber(item.calls)}
                      </td>

                      <td>
                        {formatNumber(
                          item.totalExecutionTimeMs,
                          3
                        )}
                      </td>

                      <td>
                        {formatNumber(
                          item.meanExecutionTimeMs,
                          3
                        )}
                      </td>

                      <td>
                        {formatNumber(item.rowsReturned)}
                      </td>

                      <td>
                        {formatNumber(item.sharedBlocksHit)}
                      </td>

                      <td>
                        {formatNumber(item.sharedBlocksRead)}
                      </td>

                    </tr>
                  );
                })}

              </tbody>

            </table>

          </div>
        ) : null}

        <div className="table-footer">

          <span>
            Showing {filteredQueries.length} of{" "}
            {queries.length} queries
          </span>

          <span>
            Last updated: {formatTime(lastUpdated)}
          </span>

        </div>

      </section>

      <section className="section-heading">
        <div>
          <h2>Database benchmarking</h2>

          <p>
            Measure throughput, latency and workload
            reliability.
          </p>
        </div>
      </section>

      {databaseError ? (
        <div className="content-card">
          <p className="fl-error">
            {databaseError}
          </p>
        </div>
      ) : databaseId != null ? (
        <BenchmarkPanel
          databaseId={databaseId}
          databaseName={databaseName}
        />
      ) : (
        <div className="content-card">
          <p className="fl-muted">
            Waiting for database identification...
          </p>
        </div>
      )}

    </div>
  );
}

export default PerformancePage;