package com.faultline.service;

import com.faultline.dto.ExperimentRequest;
import com.faultline.dto.ExperimentResult;
import com.faultline.enums.ExperimentType;
import org.springframework.stereotype.Component;

@Component
public class QuerySlowdownRunner implements ExperimentRunner {
    private final ExperimentJdbcExecutor queries;

    public QuerySlowdownRunner(ExperimentJdbcExecutor queries) {
        this.queries = queries;
    }

    @Override
    public ExperimentType getType() {
        return ExperimentType.QUERY_SLOWDOWN;
    }

    @Override
    public ExperimentResult execute(ExperimentRequest request) {
        return LoadExperiment.run("Query slowdown", 3,
                request.durationSeconds(), () -> queries.executeMetricsQuery(request.databaseId()));
    }
}
