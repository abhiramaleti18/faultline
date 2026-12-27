package com.faultline.controller;

import com.faultline.dto.DatabaseHealthResponse;
import com.faultline.dto.DatabaseMetricHistoryResponse;
import com.faultline.service.MonitoringService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/monitoring")
public class MonitoringController {

    private final MonitoringService monitoringService;

    public MonitoringController(MonitoringService monitoringService) {
        this.monitoringService = monitoringService;
    }

    @GetMapping("/health")
    public DatabaseHealthResponse getDatabaseHealth() {
        return monitoringService.getDatabaseHealth();
    }

    @GetMapping("/history/{databaseId}")
    public List<DatabaseMetricHistoryResponse> getMetricHistory(
            @PathVariable Long databaseId
    ) {
        return monitoringService.getMetricHistory(databaseId);
    }
}