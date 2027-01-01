import {
  Menu,
  Sun,
  Moon,
  Database
} from "lucide-react";

export default function Topbar({
  activePage,
  sidebarOpen,
  onToggleSidebar,
  darkMode,
  onToggleTheme,
  databaseName
}) {
  return (
    <header className="topbar">
      <div className="header-left">
        <button
          className="icon-button"
          onClick={onToggleSidebar}
          aria-label="Toggle sidebar"
          aria-expanded={sidebarOpen}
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
        <div className="database-selector">
          <Database size={16} />
          <span>
            {databaseName ?? "No database connected"}
          </span>
        </div>

        <button
          className="theme-button"
          onClick={onToggleTheme}
          aria-label="Toggle color theme"
        >
          {darkMode
            ? <Sun size={18} />
            : <Moon size={18} />}

          <span>
            {darkMode ? "Light mode" : "Dark mode"}
          </span>
        </button>
      </div>
    </header>
  );
}