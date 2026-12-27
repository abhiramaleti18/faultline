package com.faultline.dto;

import java.time.LocalDateTime;

public record MonitoredDatabaseResponse(
        Long id,
        String databaseName,
        String host,
        Integer port,
        LocalDateTime createdAt
) {
}