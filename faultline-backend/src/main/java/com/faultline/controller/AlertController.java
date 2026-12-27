package com.faultline.controller;

import com.faultline.dto.AlertResponse;
import com.faultline.service.AlertService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/alerts")
public class AlertController {

    private final AlertService alertService;

    public AlertController(AlertService alertService) {
        this.alertService = alertService;
    }

    @GetMapping("/active")
    public List<AlertResponse> getActiveAlerts() {
        return alertService.getActiveAlerts();
    }

    @GetMapping("/database/{databaseId}")
    public List<AlertResponse> getAlertsByDatabase(
            @PathVariable Long databaseId) {
        return alertService.getAlertsByDatabase(databaseId);
    }
}