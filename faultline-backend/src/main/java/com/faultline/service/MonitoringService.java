
package com.faultline.service;

import com.faultline.dto.DatabaseHealthResponse;
import com.faultline.dto.DatabaseMetricHistoryResponse;
import com.faultline.entity.DatabaseMetric;
import com.faultline.repository.MetricsRepository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.List;
import java.util.Map;


@Service
public class MonitoringService {

    private final JdbcTemplate jdbcTemplate;
    private final MetricsRepository metricsRepository;
    private static final int CURRENT_METRIC_SCOPE_VERSION = 2;

    public MonitoringService(
            JdbcTemplate jdbcTemplate,
            MetricsRepository metricsRepository
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.metricsRepository = metricsRepository;
    }

    public DatabaseHealthResponse getDatabaseHealth() {

        String connectionSql = """
                SELECT
                    COUNT(*) AS total_connections,
                    COUNT(*) FILTER (WHERE state = 'active') AS active_connections,
                    COUNT(*) FILTER (WHERE state = 'idle') AS idle_connections,
                    COUNT(*) FILTER (
                        WHERE state = 'idle in transaction'
                           OR state = 'idle in transaction (aborted)'
                    ) AS idle_in_transaction_connections
                FROM pg_stat_activity
                WHERE backend_type = 'client backend'
                """;

        Map<String, Object> connectionData =
                jdbcTemplate.queryForMap(connectionSql);

        String maxConnectionsSql = """
                SELECT current_setting('max_connections')::INTEGER
                """;

        Integer maxConnections =
                jdbcTemplate.queryForObject(maxConnectionsSql, Integer.class);

        String databaseStatsSql = """
                SELECT
                    xact_commit,
                    xact_rollback,
                    deadlocks,
                    blks_hit,
                    blks_read
                FROM pg_stat_database
                WHERE datname = current_database()
                """;

        Map<String, Object> databaseData =
                jdbcTemplate.queryForMap(databaseStatsSql);

        int totalConnections =
                ((Number) connectionData.get("total_connections")).intValue();

        int activeConnections =
                ((Number) connectionData.get("active_connections")).intValue();

        int idleConnections =
                ((Number) connectionData.get("idle_connections")).intValue();

        int idleInTransaction =
                ((Number) connectionData.get("idle_in_transaction_connections"))
                        .intValue();

        long committedTransactions =
                ((Number) databaseData.get("xact_commit")).longValue();

        long rolledBackTransactions =
                ((Number) databaseData.get("xact_rollback")).longValue();

        long deadlocks =
                ((Number) databaseData.get("deadlocks")).longValue();

        long blocksHit =
                ((Number) databaseData.get("blks_hit")).longValue();

        long blocksRead =
                ((Number) databaseData.get("blks_read")).longValue();

        double connectionUsage =
                totalConnections * 100.0 / maxConnections;

        double cacheHitRatio =
                (blocksHit + blocksRead) == 0
                        ? 0.0
                        : blocksHit * 100.0 / (blocksHit + blocksRead);
        String databaseName = jdbcTemplate.queryForObject(
                "SELECT current_database()",
                String.class
        );

        return new DatabaseHealthResponse(
                databaseName,
                totalConnections,
                activeConnections,
                idleConnections,
                idleInTransaction,
                maxConnections,
                Math.round(connectionUsage * 100.0) / 100.0,
                committedTransactions,
                rolledBackTransactions,
                deadlocks,
                Math.round(cacheHitRatio * 100.0) / 100.0,
                LocalDateTime.now()
        );
    }

    public List<DatabaseMetricHistoryResponse> getMetricHistory(
                Long databaseId
        ) {

        List<DatabaseMetric> metrics =
                metricsRepository
                        .findTop100ByMonitoredDatabase_IdAndMetricScopeVersionOrderByRecordedAtDesc(
                                databaseId,
                                CURRENT_METRIC_SCOPE_VERSION
                        );

        Collections.reverse(metrics);

        return metrics.stream()
                .map(metric -> new DatabaseMetricHistoryResponse(
                        metric.getRecordedAt(),
                        metric.getTotalConnections(),
                        metric.getActiveConnections(),
                        metric.getIdleConnections(),
                        metric.getConnectionUsagePercent(),
                        metric.getCacheHitRatio(),
                        metric.getDeadlocks(),
                        metric.getCommittedTransactions(),
                        metric.getRolledBackTransactions(),
                        metric.getCpuUsage()
                ))
                .toList();
        }
}
