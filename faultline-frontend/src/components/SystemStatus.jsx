import {
  ShieldCheck,
  AlertTriangle,
  CircleAlert,
  Activity
} from "lucide-react";

import { formatTime } from "../utils/formatters";

export default function SystemStatus({
  health,
  loading,
  error,
  lastUpdated
}) {
  let tone = "neutral";
  let title = "Connecting to monitoring service";
  let description = "Waiting for live database metrics.";
  let status = "CONNECTING";
  let Icon = Activity;

  if (error) {
    tone = "critical";
    title = "Monitoring request failed";
    description = health
      ? `Showing last successful snapshot from ${formatTime(lastUpdated)}. ${error}`
      : error;
    status = "UNAVAILABLE";
    Icon = CircleAlert;

  } else if (!loading && health) {
    const usage = health.connectionUsagePercent;

    if (usage == null) {
      title = "Connection capacity unavailable";
      description = "Monitoring responded without a connection usage value.";
      status = "UNKNOWN";

    } else if (usage >= 95) {
      tone = "critical";
      title = "Critical connection usage";
      description = `${usage}% of configured connection capacity is in use.`;
      status = "CRITICAL";
      Icon = CircleAlert;

    } else if (usage >= 80) {
      tone = "warning";
      title = "Elevated connection usage";
      description = `${usage}% of configured connection capacity is in use.`;
      status = "WARNING";
      Icon = AlertTriangle;

    } else {
      tone = "normal";
      title = "Connection usage within threshold";
      description = `Monitoring responded at ${formatTime(lastUpdated)}.`;
      status = "NORMAL";
      Icon = ShieldCheck;
    }
  }

  return (
    <section
      className={`system-banner ${tone}`}
      role="status"
    >
      <div className="banner-icon">
        <Icon size={22} />
      </div>

      <div className="banner-copy">
        <strong>{title}</strong>
        <p>{description}</p>
      </div>

      <span className={`health-badge ${tone}`}>
        {status}
      </span>
    </section>
  );
}