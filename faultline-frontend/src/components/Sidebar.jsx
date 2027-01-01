import {
  Activity,
  Database,
  Gauge,
  Bell,
  FlaskConical,
  ShieldCheck
} from "lucide-react";

const navigation = [
  { name: "Overview", icon: Gauge },
  { name: "Databases", icon: Database },
  { name: "Performance", icon: Activity },
  { name: "Alerts", icon: Bell },
  { name: "Experiments", icon: FlaskConical },
  { name: "Recovery", icon: ShieldCheck }
];

export default function Sidebar({
  activePage,
  onNavigate,
  sidebarOpen,
  loading,
  error
}) {
  const status = loading
    ? "Connecting"
    : error
      ? "Monitoring unavailable"
      : "Monitoring connected";

  const tone = loading
    ? "pending"
    : error
      ? "offline"
      : "online";

  return (
    <aside className={`sidebar ${sidebarOpen ? "" : "collapsed"}`}>
      <div className="brand">
        <div className="brand-icon">
          <Activity size={24} />
        </div>

        {sidebarOpen && (
          <div>
            <h2>FAULTLINE</h2>
            <span>RELIABILITY ENGINEERING</span>
          </div>
        )}
      </div>

      <nav className="nav-section" aria-label="Main navigation">
        {sidebarOpen && (
          <p className="nav-label">WORKSPACE</p>
        )}

        {navigation.map(({ name, icon: Icon }) => (
          <button
            key={name}
            className={`nav-item ${
              activePage === name ? "active" : ""
            }`}
            onClick={() => onNavigate(name)}
            aria-current={activePage === name ? "page" : undefined}
            aria-label={name}
            title={name}
          >
            <Icon size={19} />

            {sidebarOpen && <span>{name}</span>}
          </button>
        ))}
      </nav>

      <div className="sidebar-bottom">
        <div
          className={`status-indicator ${tone}`}
          title={status}
          role="status"
        >
          <span className={`status-dot ${tone}`} />

          {sidebarOpen && <span>{status}</span>}
        </div>

        {sidebarOpen && (
          <span className="version">
            FAULTLINE v1.0
          </span>
        )}
      </div>
    </aside>
  );
}
