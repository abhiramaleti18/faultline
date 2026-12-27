# Faultline — completing the frontend

Copy the contents of the included `src` directory into `faultline-frontend/src`. Replace the previously created services/faultline.js if prompted. Do not replace the existing App.jsx, App.css or index.css.

In App.jsx add:

```jsx
import {
  BenchmarkPanel,
  DatabasesPage,
  AlertsPage,
  ExperimentsPage,
  RecoveryPage
} from "./pages/RemainingPages";
```

Inside the Performance conditional, directly before the Top Expensive Queries section, insert:

```jsx
<BenchmarkPanel />
```

Replace the previous placeholder block (the block beginning with `{!["Overview", "Performance"].includes(activePage) && (`) with these four conditionals:

```jsx
{activePage === "Databases" && <DatabasesPage />}
{activePage === "Alerts" && <AlertsPage />}
{activePage === "Experiments" && <ExperimentsPage />}
{activePage === "Recovery" && <RecoveryPage />}
```

Keep the existing Overview and Performance conditionals, sidebar, header and theme logic.

Run the backend and frontend. Test the three read-only pages first, then verify the local database ID is 3 before running a small benchmark or experiment. Adjust TEST_DATABASE_ID only if your test database ID changed. The action forms deliberately target only faultline_db. Recovery is manual and does not run database commands.

API routes are based on previously documented controller code, not inspected from the live repository. Run npm run build and test the pages against your running backend; browser/runtime integration was not exercised in this workspace. All APIs are configured in services/faultline.js.

If a path returns 404, check the relevant Spring Boot controller mapping rather than retrying a POST against alternate URLs.
