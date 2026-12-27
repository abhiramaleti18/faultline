package com.faultline.service;

import com.faultline.dto.AlertResponse;
import com.faultline.entity.Alert;
import com.faultline.repository.AlertRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlertService {

    private final AlertRepository alertRepository;

    public AlertService(AlertRepository alertRepository) {
        this.alertRepository = alertRepository;
    }

    public List<AlertResponse> getActiveAlerts() {
        return alertRepository
                .findByStatusOrderByLastDetectedAtDesc("ACTIVE")
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public List<AlertResponse> getAlertsByDatabase(Long databaseId) {
        return alertRepository
                .findByDatabaseIdOrderByLastDetectedAtDesc(databaseId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private AlertResponse toResponse(Alert alert) {
        return new AlertResponse(
                alert.getId(),
                alert.getDatabaseId(),
                alert.getMetricName(),
                alert.getAlertType(),
                alert.getSeverity(),
                alert.getMessage(),
                alert.getObservedValue(),
                alert.getThresholdValue(),
                alert.getStatus(),
                alert.getFirstDetectedAt(),
                alert.getLastDetectedAt(),
                alert.getResolvedAt()
        );
    }
}