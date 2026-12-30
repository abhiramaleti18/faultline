package com.faultline.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record BenchmarkRequest(

        @NotNull(message = "Database ID is required")
        @Positive(message = "Database ID must be positive")
        Long databaseId,

        @Min(value = 1, message = "At least one worker is required")
        @Max(value = 10, message = "Workers must not exceed 10")
        Integer concurrentWorkers,

        @Min(value = 1, message = "Minimum warmup is 1 second")
        @Max(value = 30, message = "Maximum warmup is 30 seconds")
        Integer warmupSeconds,

        @Min(value = 5, message = "Minimum measurement is 5 seconds")
        @Max(value = 60, message = "Maximum measurement is 60 seconds")
        Integer measurementSeconds

) {}