package com.faultline.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record AlertResponse(
        Long id,
        Long databaseId,
        String metricName,
        String alertType,
        String severity,
        String message,
        BigDecimal observedValue,
        BigDecimal thresholdValue,
        String status,
        LocalDateTime firstDetectedAt,
        LocalDateTime lastDetectedAt,
        LocalDateTime resolvedAt
) {}