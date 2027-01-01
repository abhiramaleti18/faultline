package com.faultline.service;

import org.springframework.stereotype.Service;

@Service
public class WorkloadGenerator {
    private final ExperimentJdbcExecutor queries;

    public WorkloadGenerator(ExperimentJdbcExecutor queries) {
        this.queries = queries;
    }

    TimedWorkload.Result run(Long databaseId, int workers, int warmupSeconds,
                             int measurementSeconds) throws InterruptedException {
        return TimedWorkload.run(workers, warmupSeconds, measurementSeconds,
                () -> queries.executeMetricsQuery(databaseId), true);
    }
}
