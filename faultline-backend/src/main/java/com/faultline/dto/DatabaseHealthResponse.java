package com.faultline.dto;

import java.time.LocalDateTime;

public record DatabaseHealthResponse(
        String databaseName,
        Integer totalConnections,
        Integer activeConnections,
        Integer idleConnections,
        Integer idleInTransactionConnections,
        Integer maxConnections,
        Double connectionUsagePercent,
        Long committedTransactions,
        Long rolledBackTransactions,
        Long deadlocks,
        Double cacheHitRatio,
        LocalDateTime collectedAt
) {
}