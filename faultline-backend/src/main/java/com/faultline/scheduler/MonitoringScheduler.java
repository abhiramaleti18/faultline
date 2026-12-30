
package com.faultline.scheduler;

import com.faultline.service.MetricsCollectionService;
import com.faultline.service.AnomalyDetectionService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class MonitoringScheduler {

    private static final Logger log =
            LoggerFactory.getLogger(MonitoringScheduler.class);

    private final MetricsCollectionService collectionService;
    private final AnomalyDetectionService anomalyDetectionService;

    public MonitoringScheduler(
            MetricsCollectionService collectionService,
            AnomalyDetectionService anomalyDetectionService) {

        this.collectionService = collectionService;
        this.anomalyDetectionService = anomalyDetectionService;
    }

    @Scheduled(fixedDelayString = "${faultline.monitoring.interval-ms:10000}")
    public void collectMetrics() {

        Long databaseId;

        try {
            databaseId = collectionService.collectAndStore();
        } catch (Exception e) {
            log.error("Faultline metric collection failed", e);
            return;
        }

        try {
            anomalyDetectionService.analyzeDatabase(databaseId);
        } catch (Exception e) {
            log.error(
                    "Anomaly detection failed for database {}",
                    databaseId,
                    e
            );
        }
    }
}
