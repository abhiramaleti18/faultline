package com.faultline.dto;

public record BenchmarkRequest(
        Long databaseId,
        Integer concurrentWorkers,
        Integer warmupSeconds,
        Integer measurementSeconds
) {}