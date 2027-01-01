import {
  ResponsiveContainer,
  LineChart,
  Line,
  XAxis,
  YAxis,
  CartesianGrid,
  Tooltip,
  Legend
} from "recharts";

import {
  formatChartTime,
  formatDateTime
} from "../utils/formatters";

function MetricChart({
  title,
  subtitle,
  data,
  lines,
  loading,
  error,
  onRetry,
  percentage = false
}) {
  return (
    <article className="content-card chart-card">

      <div className="card-heading">
        <div>
          <h3>{title}</h3>
          <p>{subtitle}</p>
        </div>
      </div>

      {loading ? (
        <div className="chart-placeholder">
          <p>Loading metrics...</p>
        </div>
      ) : error && !data?.length ? (
        <div className="chart-placeholder">
          <p>{error}</p>
          <button
            className="period-button"
            onClick={onRetry}
          >
            Retry
          </button>
        </div>
      ) : !data?.length ? (
        <div className="chart-placeholder">
          <p>No historical metrics available.</p>
        </div>
      ) : (
        <>
          {error && (
            <p className="fl-error">
              Refresh failed. Showing previously loaded metrics.
            </p>
          )}

          <div className="chart-container">
            <ResponsiveContainer width="100%" height={280}>
              <LineChart
                data={data}
                margin={{
                  top: 15,
                  right: 20,
                  left: 0,
                  bottom: 10
                }}
              >
                <CartesianGrid
                  strokeDasharray="3 3"
                  stroke="var(--border)"
                  vertical={false}
                />

                <XAxis
                  dataKey="recordedAt"
                  tickFormatter={formatChartTime}
                  tick={{
                    fill: "var(--muted)",
                    fontSize: 11
                  }}
                  axisLine={false}
                  tickLine={false}
                  minTickGap={35}
                  tickMargin={12}
                />

                <YAxis
                  domain={percentage ? [0, 100] : [0, "auto"]}
                  unit={percentage ? "%" : ""}
                  allowDecimals={false}
                  tick={{
                    fill: "var(--muted)",
                    fontSize: 11
                  }}
                  axisLine={false}
                  tickLine={false}
                />

                <Tooltip
                  labelFormatter={formatDateTime}
                  contentStyle={{
                    backgroundColor: "var(--surface)",
                    border: "1px solid var(--border)",
                    borderRadius: "10px",
                    color: "var(--text)",
                    fontSize: "13px"
                  }}
                />

                {lines.length > 1 && (
                  <Legend
                    iconType="circle"
                    iconSize={8}
                    wrapperStyle={{
                      fontSize: "12px",
                      paddingTop: "15px"
                    }}
                  />
                )}

                {lines.map((line) => (
                  <Line
                    key={line.key}
                    type="monotone"
                    dataKey={line.key}
                    name={line.name}
                    stroke={line.color}
                    strokeWidth={2.3}
                    dot={data.length === 1}
                    activeDot={{ r: 5 }}
                    isAnimationActive={false}
                    unit={percentage ? "%" : ""}
                  />
                ))}
              </LineChart>
            </ResponsiveContainer>
          </div>
        </>
      )}
    </article>
  );
}

export default MetricChart;