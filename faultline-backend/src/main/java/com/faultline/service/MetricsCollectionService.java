
package com.faultline.service;

import com.faultline.dto.DatabaseHealthResponse;
import com.faultline.entity.DatabaseMetric;
import com.faultline.entity.MonitoredDatabase;
import com.faultline.repository.DatabaseRepository;
import com.faultline.repository.MetricsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.math.BigDecimal;

@Service
public class MetricsCollectionService {

    private final MonitoringService monitoringService;
    private final DatabaseRepository databaseRepository;
    private final MetricsRepository metricsRepository;

    private static final Logger log =
        LoggerFactory.getLogger(MetricsCollectionService.class);
    public MetricsCollectionService(
            MonitoringService monitoringService,
            DatabaseRepository databaseRepository,
            MetricsRepository metricsRepository) {

        this.monitoringService = monitoringService;
        this.databaseRepository = databaseRepository;
        this.metricsRepository = metricsRepository;
    }

    @Transactional
    public long collectAndStore() {

        DatabaseHealthResponse health =
                monitoringService.getDatabaseHealth();

        MonitoredDatabase database =
                databaseRepository.findByDatabaseName(health.databaseName())
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        health.databaseName() + " is not registered"
                                )
                        );

        DatabaseMetric metric = new DatabaseMetric();

        metric.setMetricScopeVersion(2);
        metric.setMonitoredDatabase(database);
        metric.setTotalConnections(health.totalConnections());
        metric.setActiveConnections(health.activeConnections());
        metric.setIdleConnections(health.idleConnections());
        metric.setIdleInTransactionConnections(
                health.idleInTransactionConnections()
        );
        metric.setMaxConnections(health.maxConnections());

        metric.setConnectionUsagePercent(
                BigDecimal.valueOf(health.connectionUsagePercent())
        );

        metric.setCommittedTransactions(
                health.committedTransactions()
        );

        metric.setRolledBackTransactions(
                health.rolledBackTransactions()
        );

        metric.setDeadlocks(health.deadlocks());

        metric.setCacheHitRatio(
                BigDecimal.valueOf(health.cacheHitRatio())
        );

        metric.setRecordedAt(health.collectedAt());

        metricsRepository.save(metric);
        log.debug(
                "Monitoring snapshot stored: database={}, usage={}%, recordedAt={}",
                health.databaseName(),
                health.connectionUsagePercent(),
                metric.getRecordedAt()
        );
        return database.getId();
    }
}
