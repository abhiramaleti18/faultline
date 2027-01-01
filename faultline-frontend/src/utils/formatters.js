export function formatNumber(value, digits = 0) {
  if (value == null || !Number.isFinite(Number(value))) {
    return "—";
  }

  return Number(value).toLocaleString(undefined, {
    maximumFractionDigits: digits
  });
}

export function formatPercent(value) {
  return value == null
    ? "—"
    : `${formatNumber(value, 2)}%`;
}

export function formatTime(value) {
  return value
    ? new Date(value).toLocaleTimeString()
    : "Not available";
}

export function formatDateTime(value) {
  return value
    ? new Date(value).toLocaleString()
    : "Not available";
}

export function formatChartTime(value) {
  return value
    ? new Date(value).toLocaleTimeString([], {
        hour: "2-digit",
        minute: "2-digit",
        second: "2-digit"
      })
    : "";
}