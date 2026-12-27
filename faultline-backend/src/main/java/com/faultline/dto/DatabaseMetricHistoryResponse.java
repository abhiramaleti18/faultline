package com.faultline.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record DatabaseMetricHistoryResponse(
        LocalDateTime recordedAt,
        Integer totalConnections,
        Integer activeConnections,
        Integer idleConnections,
        BigDecimal connectionUsagePercent,
        BigDecimal cacheHitRatio,
        Long deadlocks,
        Long committedTransactions,
        Long rolledBackTransactions,
        BigDecimal cpuUsage
) {
}