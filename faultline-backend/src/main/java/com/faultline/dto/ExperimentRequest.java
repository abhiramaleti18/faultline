package com.faultline.dto;

import com.faultline.enums.ExperimentType;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record ExperimentRequest(

        @NotNull(message = "Database ID is required")
        Long databaseId,

        @NotNull(message = "Experiment type is required")
        ExperimentType experimentType,

        @NotNull(message = "Duration is required")
        @Min(value = 1, message = "Duration must be at least 1 second")
        @Max(value = 30, message = "Duration cannot exceed 30 seconds")
        Integer durationSeconds

) {}