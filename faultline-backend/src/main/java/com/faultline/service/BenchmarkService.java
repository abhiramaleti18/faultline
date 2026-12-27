
package com.faultline.service;

import com.faultline.dto.BenchmarkRequest;
import com.faultline.dto.BenchmarkResult;
import com.faultline.repository.DatabaseRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Service
public class BenchmarkService {

    private final WorkloadGate gate;
    private final WorkloadGenerator workloadGenerator;
    private final DatabaseRepository databaseRepository;

    public BenchmarkService(
            WorkloadGenerator workloadGenerator,
            DatabaseRepository databaseRepository, WorkloadGate gate) {
        this.gate = gate;
        this.workloadGenerator = workloadGenerator;
        this.databaseRepository = databaseRepository;
    }

    public BenchmarkResult runBenchmark(BenchmarkRequest request)
            throws InterruptedException {

        if (request == null || request.databaseId() == null) {
            throw new IllegalArgumentException(
                    "Database ID is required"
            );
        }

        int workers = request.concurrentWorkers() == null
                ? 5 : request.concurrentWorkers();

        int warmup = request.warmupSeconds() == null
                ? 5 : request.warmupSeconds();

        int duration = request.measurementSeconds() == null
                ? 15 : request.measurementSeconds();

        if (!databaseRepository.existsById(request.databaseId())) {
            throw new IllegalArgumentException(
                    "Database not found"
            );
        }

        if (workers < 1 || workers > 10) {
            throw new IllegalArgumentException(
                    "Workers must be between 1 and 10"
            );
        }

        if (warmup < 1 || warmup > 30) {
            throw new IllegalArgumentException(
                    "Warmup must be between 1 and 30 seconds"
            );
        }

        if (duration < 5 || duration > 60) {
            throw new IllegalArgumentException(
                    "Measurement duration must be between 5 and 60 seconds"
            );
        }

        gate.acquire();
        try {
            TimedWorkload.Result measurements = workloadGenerator.run(
                    request.databaseId(), workers, warmup, duration);
            List<Long> latencies = new ArrayList<>(measurements.sample);
            Collections.sort(latencies);
            return new BenchmarkResult(
                    measurements.successes + measurements.failures,
                    measurements.successes,
                    measurements.failures,
                    measurements.averageMs(),
                    percentile(latencies, 0.50),
                    percentile(latencies, 0.95),
                    percentile(latencies, 0.99),
                    measurements.throughput(),
                    workers, warmup, duration
            );
        } finally {
            gate.release();
        }
    }

    private double percentile(List<Long> sortedLatencies, double p) {

        if (sortedLatencies.isEmpty()) {
            return 0.0;
        }

        int rank = (int) Math.ceil(p * sortedLatencies.size());

        long latencyNanos = sortedLatencies.get(rank - 1);

        return latencyNanos / 1_000_000.0;
    }
}
