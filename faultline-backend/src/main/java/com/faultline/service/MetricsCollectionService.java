
package com.faultline.service;

import com.faultline.dto.DatabaseHealthResponse;
import com.faultline.entity.DatabaseMetric;
import com.faultline.entity.MonitoredDatabase;
import com.faultline.repository.DatabaseRepository;
import com.faultline.repository.MetricsRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Service
public class MetricsCollectionService {

    private final MonitoringService monitoringService;
    private final DatabaseRepository databaseRepository;
    private final MetricsRepository metricsRepository;

    public MetricsCollectionService(
            MonitoringService monitoringService,
            DatabaseRepository databaseRepository,
            MetricsRepository metricsRepository) {

        this.monitoringService = monitoringService;
        this.databaseRepository = databaseRepository;
        this.metricsRepository = metricsRepository;
    }

    @Transactional
    public void collectAndStore() {

        DatabaseHealthResponse health =
                monitoringService.getDatabaseHealth();

        MonitoredDatabase database =
                databaseRepository.findByDatabaseName("faultline_db")
                        .orElseThrow(() ->
                                new IllegalStateException(
                                        "faultline_db is not registered"
                                )
                        );

        DatabaseMetric metric = new DatabaseMetric();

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

        metric.setRecordedAt(LocalDateTime.now());

        metricsRepository.save(metric);

        System.out.println(
                "Faultline: Monitoring snapshot stored at "
                        + metric.getRecordedAt()
        );
    }
}
