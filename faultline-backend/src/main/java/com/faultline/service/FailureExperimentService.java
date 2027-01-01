
package com.faultline.service;

import com.faultline.dto.ExperimentRequest;
import com.faultline.dto.ExperimentResult;
import com.faultline.entity.FailureExperiment;
import com.faultline.enums.ExperimentType;
import com.faultline.repository.ExperimentRepository;
import com.faultline.exception.ResourceNotFoundException;

import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Service
public class FailureExperimentService {

    private final WorkloadGate gate;
    private final ExperimentRepository experimentRepository;
    private final DatabaseTargetValidator targetValidator;
    private final Map<ExperimentType, ExperimentRunner> runners;

    public FailureExperimentService(
            ExperimentRepository experimentRepository,
            DatabaseTargetValidator targetValidator,
            WorkloadGate gate,
            List<ExperimentRunner> runnerList) {

        this.gate = gate;
        this.experimentRepository = experimentRepository;
        this.targetValidator = targetValidator;

        this.runners = new EnumMap<>(ExperimentType.class);

        for (ExperimentRunner runner : runnerList) {

            ExperimentRunner previous =
                    runners.put(runner.getType(), runner);

            if (previous != null) {
                throw new IllegalStateException(
                        "Multiple runners registered for "
                                + runner.getType()
                );
            }
        }
    }

    public FailureExperiment runExperiment(
            ExperimentRequest request) {

        if (request == null || request.databaseId() == null) {
            throw new IllegalArgumentException(
                    "Database ID is required"
            );
        }

        if (request.durationSeconds() == null ||
                request.durationSeconds() < 1 ||
                request.durationSeconds() > 30) {

            throw new IllegalArgumentException(
                    "Experiment duration must be between 1 and 30 seconds"
            );
        }

        ExperimentRunner runner =
                runners.get(request.experimentType());

        if (runner == null) {
            throw new IllegalArgumentException(
                    "Unsupported experiment type: "
                            + request.experimentType()
            );
        }

        targetValidator.validateTarget(request.databaseId());

        gate.acquire();

        try {
            return executeAndRecord(request, runner);
        } finally {
            gate.release();
        }
    }

    private FailureExperiment executeAndRecord(
            ExperimentRequest request,
            ExperimentRunner runner) {

        FailureExperiment experiment =
                new FailureExperiment();

        experiment.setDatabaseId(request.databaseId());
        experiment.setExperimentType(
                request.experimentType().name()
        );
        experiment.setDescription("Experiment initialized");
        experiment.setStatus("RUNNING");
        experiment.setStartedAt(LocalDateTime.now());

        experiment = experimentRepository.saveAndFlush(
                experiment
        );

        long started = System.nanoTime();

        try {
            ExperimentResult result = runner.execute(request);

            experiment.setSuccess(result.success());
            experiment.setDescription(result.description());
            experiment.setErrorMessage(result.errorMessage());
            experiment.setDurationMs(result.durationMs());

            experiment.setStatus(
                    result.success() ? "COMPLETED" : "FAILED"
            );

        } catch (Exception exception) {

            experiment.setSuccess(false);
            experiment.setStatus("FAILED");
            experiment.setDescription(
                    "Experiment execution failed"
            );
            experiment.setDurationMs(
                    (System.nanoTime() - started) / 1_000_000
            );
            experiment.setErrorMessage(
                    exception.getClass().getSimpleName()
            );
        }

        experiment.setCompletedAt(LocalDateTime.now());

        return experimentRepository.save(experiment);
    }

    public List<FailureExperiment> getAllExperiments() {

        return experimentRepository
                .findAllByOrderByCreatedAtDesc();
    }

    public FailureExperiment getExperiment(Long id) {

        return experimentRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Experiment not found: " + id
                        )
                );
    }

    public List<FailureExperiment> getExperimentsByDatabase(
            Long databaseId) {

        return experimentRepository
                .findByDatabaseIdOrderByCreatedAtDesc(databaseId);
    }
}
