package com.faultline.dto;

public record ExperimentResult(
        boolean success,
        String description,
        String errorMessage,
        Long durationMs
) {}