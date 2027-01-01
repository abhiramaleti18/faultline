package com.faultline.repository;

import com.faultline.entity.DatabaseMetric;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MetricsRepository
        extends JpaRepository<DatabaseMetric, Long> {

    List<DatabaseMetric>
    findTop100ByMonitoredDatabase_IdOrderByRecordedAtDesc(
            Long databaseId
    );

    List<DatabaseMetric>
    findTop100ByMonitoredDatabase_IdAndMetricScopeVersionOrderByRecordedAtDesc(
            Long databaseId,
            Integer metricScopeVersion
    );
}