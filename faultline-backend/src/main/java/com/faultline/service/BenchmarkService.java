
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

    private final WorkloadGenerator workloadGenerator;
    private final DatabaseRepository databaseRepository;

    public BenchmarkService(
            WorkloadGenerator workloadGenerator,
            DatabaseRepository databaseRepository) {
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

        WorkloadGenerator.BenchmarkMeasurements measurements =
                workloadGenerator.run(
                        request.databaseId(),
                        workers,
                        warmup,
                        duration
                );

        List<Long> latencies =
                new ArrayList<>(measurements.latenciesNanos());

        Collections.sort(latencies);

        long totalRequests =
                measurements.successfulRequests()
                + measurements.failedRequests();

        double averageLatency = latencies.isEmpty()
                ? 0.0
                : latencies.stream()
                    .mapToLong(Long::longValue)
                    .average()
                    .orElse(0.0) / 1_000_000.0;

        double p50 = percentile(latencies, 0.50);
        double p95 = percentile(latencies, 0.95);
        double p99 = percentile(latencies, 0.99);

        double throughput =
                (double) measurements.successfulRequests() / duration;

        return new BenchmarkResult(
                totalRequests,
                measurements.successfulRequests(),
                measurements.failedRequests(),
                averageLatency,
                p50,
                p95,
                p99,
                throughput,
                workers,
                warmup,
                duration
        );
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
