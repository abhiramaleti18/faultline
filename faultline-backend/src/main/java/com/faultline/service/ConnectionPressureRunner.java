package com.faultline.service;

import com.faultline.dto.ExperimentRequest;
import com.faultline.dto.ExperimentResult;
import com.faultline.enums.ExperimentType;
import org.springframework.stereotype.Component;

@Component
public class ConnectionPressureRunner implements ExperimentRunner {
    private final ExperimentJdbcExecutor queries;

    public ConnectionPressureRunner(ExperimentJdbcExecutor queries) {
        this.queries = queries;
    }

    @Override
    public ExperimentType getType() {
        return ExperimentType.CONNECTION_PRESSURE;
    }

    @Override
    public ExperimentResult execute(ExperimentRequest request) {
        return LoadExperiment.run("Connection pressure", Math.min(10, request.durationSeconds() + 2),
                request.durationSeconds(), queries::executeConnectionCheck);
    }
}
