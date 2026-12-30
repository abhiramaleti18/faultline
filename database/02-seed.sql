-- Register the connected PostgreSQL database.

INSERT INTO public.monitored_databases (
    database_name,
    host,
    port
)
VALUES (
    current_database(),
    'localhost',
    5432
)
ON CONFLICT (database_name) DO NOTHING;