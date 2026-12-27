
package com.faultline.dto;

public record BenchmarkResult(
        long totalRequests,
        long successfulRequests,
        long failedRequests,
        double averageLatencyMs,
        double p50LatencyMs,
        double p95LatencyMs,
        double p99LatencyMs,
        double throughputQps,
        int concurrentWorkers,
        int warmupSeconds,
        int measurementSeconds
) {}
