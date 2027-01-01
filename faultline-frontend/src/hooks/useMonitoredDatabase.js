import { useEffect, useState } from "react";
import { getDatabases } from "../services/faultline";

export function useMonitoredDatabase(databaseName) {
  const [state, setState] = useState({
    name: null,
    database: null,
    error: null,
    loading: false,
  });

  useEffect(() => {
    if (!databaseName) return;

    let cancelled = false;

    setState({
      name: databaseName,
      database: null,
      error: null,
      loading: true,
    });

    async function resolveDatabase() {
      try {
        const databases = await getDatabases();

        const database = databases.find(
          (db) => db.databaseName === databaseName
        );

        if (!database) {
          throw new Error(
            `${databaseName} is not registered`
          );
        }

        if (!cancelled) {
          setState({
            name: databaseName,
            database,
            error: null,
            loading: false,
          });
        }
      } catch (err) {
        if (!cancelled) {
          setState({
            name: databaseName,
            database: null,
            error: err.message,
            loading: false,
          });
        }
      }
    }

    resolveDatabase();

    return () => {
      cancelled = true;
    };
  }, [databaseName]);

  const current = state.name === databaseName;

  return {
    database: current ? state.database : null,
    databaseId: current ? state.database?.id ?? null : null,
    loading: Boolean(databaseName) && (!current || state.loading),
    error: current ? state.error : null,
  };
}