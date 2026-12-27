package com.faultline.dto;

public record QueryStatResponse(
        Long queryId,
        String query,
        Long calls,
        Double totalExecutionTimeMs,
        Double meanExecutionTimeMs,
        Long rowsReturned,
        Long sharedBlocksHit,
        Long sharedBlocksRead
) {}