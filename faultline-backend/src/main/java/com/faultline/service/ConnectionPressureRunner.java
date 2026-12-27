package com.faultline.service;

import com.faultline.dto.ExperimentRequest;
import com.faultline.dto.ExperimentResult;
import com.faultline.enums.ExperimentType;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class ConnectionPressureRunner implements ExperimentRunner {

    private final JdbcTemplate jdbcTemplate;

    public ConnectionPressureRunner(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    @Override
    public ExperimentType getType() {
        return ExperimentType.CONNECTION_PRESSURE;
    }

    @Override
    public ExperimentResult execute(ExperimentRequest request) {

        long startTime = System.nanoTime();

        int workers = Math.min(10, request.durationSeconds() + 2);

        ExecutorService executor =
                Executors.newFixedThreadPool(workers);

        AtomicInteger successfulRequests = new AtomicInteger();
        AtomicInteger failedRequests = new AtomicInteger();
        AtomicLong totalLatencyNanos = new AtomicLong();

        List<Future<?>> futures = new ArrayList<>();

        long deadline = System.nanoTime()
                + TimeUnit.SECONDS.toNanos(request.durationSeconds());

        try {
            for (int i = 0; i < workers; i++) {

                futures.add(executor.submit(() -> {

                    while (!Thread.currentThread().isInterrupted()
                            && System.nanoTime() < deadline) {

                        long queryStart = System.nanoTime();

                        try {
                            jdbcTemplate.queryForObject(
                                    "SELECT 1",
                                    Integer.class
                            );

                            successfulRequests.incrementAndGet();

                        } catch (Exception exception) {
                            failedRequests.incrementAndGet();
                        } finally {
                            totalLatencyNanos.addAndGet(
                                    System.nanoTime() - queryStart
                            );
                        }
                    }
                }));
            }

            for (Future<?> future : futures) {
                future.get(
                        request.durationSeconds() + 10L,
                        TimeUnit.SECONDS
                );
            }

            int success = successfulRequests.get();
            int failed = failedRequests.get();
            int total = success + failed;

            double averageLatencyMs = total == 0
                    ? 0
                    : totalLatencyNanos.get() / 1_000_000.0 / total;

            long durationMs =
                    (System.nanoTime() - startTime) / 1_000_000;

            return new ExperimentResult(
                    failed == 0 && total > 0,
                    "Connection pressure completed. Workers: "
                            + workers
                            + ", Requests: "
                            + total
                            + ", Successful: "
                            + success
                            + ", Failed: "
                            + failed
                            + ", Average latency: "
                            + String.format("%.2f", averageLatencyMs)
                            + " ms",
                    failed > 0 ? failed + " requests failed." : null,
                    durationMs
            );

        } catch (Exception exception) {

            long durationMs =
                    (System.nanoTime() - startTime) / 1_000_000;

            return new ExperimentResult(
                    false,
                    "Connection pressure experiment failed.",
                    exception.getMessage(),
                    durationMs
            );

        } finally {
            executor.shutdownNow();

            try {
                if (!executor.awaitTermination(5, TimeUnit.SECONDS)) {
                    // Workers did not terminate within the cleanup window.
                }
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
        }
    }
}