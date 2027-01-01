--
-- PostgreSQL database dump
--

\restrict kWxKjTmCbqrKXNMYi3P8qgfZfkuvaUYd9OaKdUE9KJ3bOjYBYVBm03OWFq9NScM

-- Dumped from database version 18.6
-- Dumped by pg_dump version 18.6

SET statement_timeout = 0;
SET lock_timeout = 0;
SET idle_in_transaction_session_timeout = 0;
SET transaction_timeout = 0;
SET client_encoding = 'UTF8';
SET standard_conforming_strings = on;
SELECT pg_catalog.set_config('search_path', '', false);
SET check_function_bodies = false;
SET xmloption = content;
SET client_min_messages = warning;
SET row_security = off;

--
-- Name: pg_stat_statements; Type: EXTENSION; Schema: -; Owner: -
--

CREATE EXTENSION IF NOT EXISTS pg_stat_statements WITH SCHEMA public;


--
-- Name: EXTENSION pg_stat_statements; Type: COMMENT; Schema: -; Owner: -
--

COMMENT ON EXTENSION pg_stat_statements IS 'track planning and execution statistics of all SQL statements executed';


SET default_tablespace = '';

SET default_table_access_method = heap;

--
-- Name: database_alerts; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.database_alerts (
    id bigint NOT NULL,
    database_id bigint NOT NULL,
    metric_name character varying(100) NOT NULL,
    alert_type character varying(100) NOT NULL,
    severity character varying(20) NOT NULL,
    message text NOT NULL,
    observed_value numeric(15,4),
    threshold_value numeric(15,4),
    status character varying(20) DEFAULT 'ACTIVE'::character varying NOT NULL,
    first_detected_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    last_detected_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    resolved_at timestamp without time zone
);


--
-- Name: database_alerts_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.database_alerts ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.database_alerts_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: database_metrics; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.database_metrics (
    id bigint NOT NULL,
    database_id bigint NOT NULL,
    active_connections integer DEFAULT 0 NOT NULL,
    cpu_usage numeric(5,2),
    recorded_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    total_connections integer DEFAULT 0 NOT NULL,
    idle_connections integer DEFAULT 0 NOT NULL,
    idle_in_transaction_connections integer DEFAULT 0 NOT NULL,
    max_connections integer DEFAULT 0 NOT NULL,
    connection_usage_percent numeric(5,2),
    committed_transactions bigint DEFAULT 0 NOT NULL,
    rolled_back_transactions bigint DEFAULT 0 NOT NULL,
    deadlocks bigint DEFAULT 0 NOT NULL,
    cache_hit_ratio numeric(5,2),
    metric_scope_version integer DEFAULT 1 NOT NULL
);


--
-- Name: database_metrics_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.database_metrics ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.database_metrics_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: experiment_rollback_test; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.experiment_rollback_test (
    id bigint NOT NULL,
    experiment_marker character varying(100) NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP
);


--
-- Name: experiment_rollback_test_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.experiment_rollback_test ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.experiment_rollback_test_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: failure_experiments; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.failure_experiments (
    id bigint NOT NULL,
    database_id bigint NOT NULL,
    experiment_type character varying(50) NOT NULL,
    status character varying(20) DEFAULT 'CREATED'::character varying NOT NULL,
    description text,
    started_at timestamp without time zone,
    completed_at timestamp without time zone,
    duration_ms bigint,
    success boolean,
    error_message text,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT chk_experiment_status CHECK (((status)::text = ANY ((ARRAY['CREATED'::character varying, 'RUNNING'::character varying, 'COMPLETED'::character varying, 'FAILED'::character varying, 'CANCELLED'::character varying])::text[]))),
    CONSTRAINT chk_experiment_type CHECK (((experiment_type)::text = ANY ((ARRAY['CONNECTION_PRESSURE'::character varying, 'TRANSACTION_ROLLBACK'::character varying, 'QUERY_SLOWDOWN'::character varying])::text[])))
);


--
-- Name: failure_experiments_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.failure_experiments ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.failure_experiments_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: monitored_databases; Type: TABLE; Schema: public; Owner: -
--

CREATE TABLE public.monitored_databases (
    id bigint NOT NULL,
    database_name character varying(100) NOT NULL,
    host character varying(255) NOT NULL,
    port integer DEFAULT 5432 NOT NULL,
    created_at timestamp without time zone DEFAULT CURRENT_TIMESTAMP NOT NULL
);


--
-- Name: monitored_databases_id_seq; Type: SEQUENCE; Schema: public; Owner: -
--

ALTER TABLE public.monitored_databases ALTER COLUMN id ADD GENERATED ALWAYS AS IDENTITY (
    SEQUENCE NAME public.monitored_databases_id_seq
    START WITH 1
    INCREMENT BY 1
    NO MINVALUE
    NO MAXVALUE
    CACHE 1
);


--
-- Name: database_alerts database_alerts_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.database_alerts
    ADD CONSTRAINT database_alerts_pkey PRIMARY KEY (id);


--
-- Name: database_metrics database_metrics_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.database_metrics
    ADD CONSTRAINT database_metrics_pkey PRIMARY KEY (id);


--
-- Name: experiment_rollback_test experiment_rollback_test_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.experiment_rollback_test
    ADD CONSTRAINT experiment_rollback_test_pkey PRIMARY KEY (id);


--
-- Name: failure_experiments failure_experiments_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.failure_experiments
    ADD CONSTRAINT failure_experiments_pkey PRIMARY KEY (id);


--
-- Name: monitored_databases monitored_databases_pkey; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.monitored_databases
    ADD CONSTRAINT monitored_databases_pkey PRIMARY KEY (id);


--
-- Name: monitored_databases uq_monitored_database_name; Type: CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.monitored_databases
    ADD CONSTRAINT uq_monitored_database_name UNIQUE (database_name);


--
-- Name: idx_failure_experiments_database; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_failure_experiments_database ON public.failure_experiments USING btree (database_id, created_at DESC);


--
-- Name: idx_metrics_database_recorded_at; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_metrics_database_recorded_at ON public.database_metrics USING btree (database_id, recorded_at DESC);


--
-- Name: idx_metrics_database_scope_recorded; Type: INDEX; Schema: public; Owner: -
--

CREATE INDEX idx_metrics_database_scope_recorded ON public.database_metrics USING btree (database_id, metric_scope_version, recorded_at DESC);


--
-- Name: idx_one_active_alert; Type: INDEX; Schema: public; Owner: -
--

CREATE UNIQUE INDEX idx_one_active_alert ON public.database_alerts USING btree (database_id, metric_name, alert_type) WHERE ((status)::text = 'ACTIVE'::text);


--
-- Name: database_alerts database_alerts_database_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.database_alerts
    ADD CONSTRAINT database_alerts_database_id_fkey FOREIGN KEY (database_id) REFERENCES public.monitored_databases(id) ON DELETE CASCADE;


--
-- Name: failure_experiments failure_experiments_database_id_fkey; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.failure_experiments
    ADD CONSTRAINT failure_experiments_database_id_fkey FOREIGN KEY (database_id) REFERENCES public.monitored_databases(id) ON DELETE CASCADE;


--
-- Name: database_metrics fk_database; Type: FK CONSTRAINT; Schema: public; Owner: -
--

ALTER TABLE ONLY public.database_metrics
    ADD CONSTRAINT fk_database FOREIGN KEY (database_id) REFERENCES public.monitored_databases(id) ON DELETE CASCADE;


--
-- PostgreSQL database dump complete
--

\unrestrict kWxKjTmCbqrKXNMYi3P8qgfZfkuvaUYd9OaKdUE9KJ3bOjYBYVBm03OWFq9NScM

