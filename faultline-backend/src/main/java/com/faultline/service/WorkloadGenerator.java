
package com.faultline.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicLong;

@Service
public class WorkloadGenerator {

    private final JdbcTemplate jdbcTemplate;

    private static final String SQL = """
        SELECT
            id,
            active_connections,
            connection_usage_percent,
            cache_hit_ratio,
            recorded_at
        FROM database_metrics
        WHERE database_id = ?
        ORDER BY recorded_at DESC
        LIMIT 20
        """;

    public WorkloadGenerator(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public BenchmarkMeasurements run(
            Long databaseId,
            int workers,
            int warmupSeconds,
            int measurementSeconds
    ) throws InterruptedException {

        ExecutorService executor =
                Executors.newFixedThreadPool(workers);

        AtomicLong successfulRequests = new AtomicLong();
        AtomicLong failedRequests = new AtomicLong();

        ConcurrentLinkedQueue<Long> latencies =
                new ConcurrentLinkedQueue<>();

        CountDownLatch ready = new CountDownLatch(workers);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch measurementGate = new CountDownLatch(1);

        List<Future<?>> futures = new ArrayList<>();

        try {
            long warmupDeadline = System.nanoTime()
                    + TimeUnit.SECONDS.toNanos(warmupSeconds);

            for (int i = 0; i < workers; i++) {
                Future<?> future = executor.submit(() -> {
                    ready.countDown();

                    try {
                        start.await();

                        // Warm-up phase
                        while (System.nanoTime() < warmupDeadline) {
                            executeQuery(databaseId);
                        }

                        // Wait for the measurement phase
                        measurementGate.await();

                        // Measurement phase
                        while (System.nanoTime() < measurementDeadline) {
                            long queryStart = System.nanoTime();

                            try {
                                executeQuery(databaseId);

                                long elapsed =
                                        System.nanoTime() - queryStart;

                                latencies.add(elapsed);
                                successfulRequests.incrementAndGet();

                            } catch (Exception e) {
                                failedRequests.incrementAndGet();
                            }
                        }

                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                    }
                });

                futures.add(future);
            }

            ready.await();
            start.countDown();

            // Allow warm-up to finish
            TimeUnit.SECONDS.sleep(warmupSeconds);

            // Establish the measurement window
            measurementDeadline = System.nanoTime()
                    + TimeUnit.SECONDS.toNanos(measurementSeconds);

            measurementGate.countDown();

            // Wait for all workers
            for (Future<?> future : futures) {
                future.get();
            }

            executor.shutdown();

            if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                throw new IllegalStateException(
                        "Benchmark workers did not terminate"
                );
            }

            return new BenchmarkMeasurements(
                    successfulRequests.get(),
                    failedRequests.get(),
                    new ArrayList<>(latencies)
            );

        } catch (ExecutionException e) {
            throw new IllegalStateException(
                    "Benchmark worker failed", e.getCause()
            );

        } finally {
            if (!executor.isTerminated()) {
                executor.shutdownNow();
            }
        }
    }

    private void executeQuery(Long databaseId) {
        jdbcTemplate.query(
                SQL,
                (rs, rowNum) -> rs.getLong("id"),
                databaseId
        );
    }

    private volatile long measurementDeadline;

    public record BenchmarkMeasurements(
            long successfulRequests,
            long failedRequests,
            List<Long> latenciesNanos
    ) {}
}
