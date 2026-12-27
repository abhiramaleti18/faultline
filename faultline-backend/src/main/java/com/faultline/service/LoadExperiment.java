package com.faultline.service;

import com.faultline.dto.ExperimentResult;
import java.util.Locale;

final class LoadExperiment {
    private LoadExperiment() {}

    static ExperimentResult run(String name, int workers, int seconds, Runnable query) {
        long start = System.nanoTime();
        try {
            TimedWorkload.Result stats = TimedWorkload.run(workers, 0, seconds, query, false);
            boolean success = stats.successes > 0 && stats.failures == 0;
            String description = String.format(Locale.ROOT,
                    "%s. Workers: %d, Requests: %d, Successful: %d, Failed: %d, Average successful latency: %.2f ms",
                    name, workers, stats.successes + stats.failures, stats.successes,
                    stats.failures, stats.averageMs());
            String error = stats.failures > 0 ? stats.failures + " requests failed."
                    : stats.successes == 0 ? "No requests completed." : null;
            return new ExperimentResult(success, description, error, stats.elapsedNanos / 1_000_000);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
            return new ExperimentResult(false, name + " interrupted", "Workload interrupted",
                    (System.nanoTime() - start) / 1_000_000);
        }
    }
}
