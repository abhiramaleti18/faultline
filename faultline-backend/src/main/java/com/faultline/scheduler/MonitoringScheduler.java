
package com.faultline.scheduler;

import com.faultline.service.MetricsCollectionService;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class MonitoringScheduler {

    private final MetricsCollectionService collectionService;

    public MonitoringScheduler(
            MetricsCollectionService collectionService) {
        this.collectionService = collectionService;
    }

    @Scheduled(fixedDelay = 10000)
    public void collectMetrics() {

        try {
            collectionService.collectAndStore();
        } catch (Exception e) {
            System.err.println(
                    "Faultline monitoring collection failed: "
                            + e.getMessage()
            );
        }
    }
}
