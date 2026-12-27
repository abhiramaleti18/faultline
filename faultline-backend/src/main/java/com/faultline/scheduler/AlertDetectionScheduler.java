
package com.faultline.scheduler;

import com.faultline.entity.DatabaseMetric;
import com.faultline.repository.DatabaseRepository;
import com.faultline.repository.MetricsRepository;
import com.faultline.service.AnomalyDetectionService;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
public class AlertDetectionScheduler {

    private final AnomalyDetectionService anomalyDetectionService;
    private final DatabaseRepository databaseRepository;
    private final MetricsRepository metricsRepository;

    private LocalDateTime lastProcessedSnapshotAt;

    public AlertDetectionScheduler(
            AnomalyDetectionService anomalyDetectionService,
            DatabaseRepository databaseRepository,
            MetricsRepository metricsRepository
    ) {
        this.anomalyDetectionService = anomalyDetectionService;
        this.databaseRepository = databaseRepository;
        this.metricsRepository = metricsRepository;
    }

    @Scheduled(fixedDelay = 15000)
    public void detectAnomalies() {

        databaseRepository.findByDatabaseName("faultline_db")
                .ifPresent(database -> {

                    List<DatabaseMetric> metrics =
                            metricsRepository
                                    .findTop100ByMonitoredDatabase_IdOrderByRecordedAtDesc(
                                            database.getId()
                                    );

                    if (metrics.isEmpty()) {
                        return;
                    }

                    DatabaseMetric latestMetric = metrics.get(0);

                    LocalDateTime snapshotTime =
                            latestMetric.getRecordedAt();

                    if (snapshotTime == null ||
                            snapshotTime.equals(lastProcessedSnapshotAt)) {
                        return;
                    }

                    anomalyDetectionService.analyzeDatabase(
                            database.getId()
                    );

                    lastProcessedSnapshotAt = snapshotTime;
                });
    }
}
