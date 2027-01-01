import { useState } from "react";

import "./App.css";

import Sidebar from "./components/Sidebar";
import Topbar from "./components/Topbar";

import OverviewPage from "./pages/OverviewPage";
import PerformancePage from "./pages/PerformancePage";

import {
  DatabasesPage,
  AlertsPage,
  ExperimentsPage,
  RecoveryPage
} from "./pages/RemainingPages";

import { useTheme } from "./hooks/useTheme";
import { usePolling } from "./hooks/usePolling";

import {
  useMonitoredDatabase
} from "./hooks/useMonitoredDatabase";

import { getHealth } from "./services/faultline";

function App() {
  const [activePage, setActivePage] =
    useState("Overview");

  const [sidebarOpen, setSidebarOpen] =
    useState(true);

  const { darkMode, toggleTheme } = useTheme();

  const {
    data: health,
    loading: healthLoading,
    refreshing: healthRefreshing,
    error: healthError,
    lastUpdated,
    refresh: refreshHealth
  } = usePolling(getHealth, 10000);

  const {
    databaseId,
    error: databaseError,
    loading: databaseLoading
  } = useMonitoredDatabase(
    health?.databaseName
  );

  const databaseName =
    health?.databaseName ?? null;

  const targetError =
    databaseError ||
    (!health ? healthError : null);

  function handleNavigation(page) {
    setActivePage(page);

    window.scrollTo({
      top: 0,
      behavior: "smooth"
    });
  }

  function handleSidebarToggle() {
    setSidebarOpen((previous) => !previous);
  }

  function renderPage() {
    switch (activePage) {

      case "Overview":
        return (
          <OverviewPage
            key={databaseId ?? "pending"}
            health={health}
            healthLoading={healthLoading}
            healthRefreshing={healthRefreshing}
            healthError={healthError}
            lastUpdated={lastUpdated}
            refreshHealth={refreshHealth}
            databaseId={databaseId}
            databaseError={targetError}
          />
        );

      case "Databases":
        return (
          <DatabasesPage />
        );

      case "Performance":
        return (
          <PerformancePage
            key={databaseId ?? "pending"}
            databaseId={databaseId}
            databaseName={databaseName}
            databaseError={targetError}
          />
        );

      case "Alerts":
        return (
          <AlertsPage
            monitoredDatabaseId={databaseId}
          />
        );

      case "Experiments":

        if (healthLoading || databaseLoading) {
          return (
            <section className="content-card">
              <div className="chart-placeholder">
                <p>Identifying monitored database...</p>
              </div>
            </section>
          );
        }

        if (targetError || databaseId == null) {
          return (
            <section className="content-card">
              <div className="chart-placeholder">

                <p className="fl-error">
                  {targetError ||
                    "Unable to identify monitored database."}
                </p>

                <button
                  className="period-button"
                  onClick={() => window.location.reload()}
                >
                  Retry
                </button>

              </div>
            </section>
          );
        }

        return (
          <ExperimentsPage
            key={databaseId}
            databaseId={databaseId}
            databaseName={databaseName}
          />
        );

      case "Recovery":
        return (
          <RecoveryPage />
        );

      default:
        return (
          <section className="content-card">
            <h2>Page unavailable</h2>

            <button
              className="period-button"
              onClick={() =>
                handleNavigation("Overview")
              }
            >
              Return to Overview
            </button>
          </section>
        );
    }
  }

  return (
    <div
      className={`app ${
        darkMode ? "dark" : "light"
      }`}
    >

      <Sidebar
        activePage={activePage}
        onNavigate={handleNavigation}
        sidebarOpen={sidebarOpen}
        loading={healthLoading}
        error={healthError}
      />

      <main className="main-content">

        <Topbar
          activePage={activePage}
          sidebarOpen={sidebarOpen}
          onToggleSidebar={handleSidebarToggle}
          darkMode={darkMode}
          onToggleTheme={toggleTheme}
          databaseName={databaseName}
        />

        <div className="dashboard">

          {renderPage()}

          <footer className="dashboard-footer">

            <span>
              FAULTLINE DATABASE INTELLIGENCE
            </span>

            <span>
              PostgreSQL Monitoring & Reliability
            </span>

          </footer>

        </div>

      </main>

    </div>
  );
}

export default App;