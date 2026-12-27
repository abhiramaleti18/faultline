package com.faultline.service;

import com.faultline.dto.ExperimentRequest;
import com.faultline.dto.ExperimentResult;
import com.faultline.enums.ExperimentType;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class QuerySlowdownRunner implements ExperimentRunner {

    private final ExperimentJdbcExecutor experimentJdbcExecutor;

    public QuerySlowdownRunner(
            ExperimentJdbcExecutor experimentJdbcExecutor
    ) {
        this.experimentJdbcExecutor = experimentJdbcExecutor;
    }

    @Override
    public ExperimentType getType() {
        return ExperimentType.QUERY_SLOWDOWN;
    }

    @Override
    public ExperimentResult execute(ExperimentRequest request) {

        long startTime = System.nanoTime();

        int workers = 3;

        ExecutorService executor =
                Executors.newFixedThreadPool(workers);

        AtomicInteger successfulRequests = new AtomicInteger();
        AtomicInteger failedRequests = new AtomicInteger();
        AtomicLong totalLatencyNanos = new AtomicLong();

        long deadline = System.nanoTime()
                + TimeUnit.SECONDS.toNanos(request.durationSeconds());

        try {
            Future<?>[] futures = new Future<?>[workers];

            for (int i = 0; i < workers; i++) {

                futures[i] = executor.submit(() -> {

                    while (!Thread.currentThread().isInterrupted()
                            && System.nanoTime() < deadline) {

                        long queryStart = System.nanoTime();

                        try {
                            experimentJdbcExecutor.executeMetricsQuery(
                                request.databaseId()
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
                });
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
                    "Query slowdown experiment completed. Workers: "
                            + workers
                            + ", Requests: "
                            + total
                            + ", Average latency: "
                            + String.format("%.2f", averageLatencyMs)
                            + " ms",
                    failed > 0 ? failed + " queries failed." : null,
                    durationMs
            );

        } catch (Exception exception) {

            long durationMs =
                    (System.nanoTime() - startTime) / 1_000_000;

            return new ExperimentResult(
                    false,
                    "Query slowdown experiment failed.",
                    exception.getMessage(),
                    durationMs
            );

        } finally {
            executor.shutdownNow();

            try {
                executor.awaitTermination(5, TimeUnit.SECONDS);
            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
            }
        }
    }
}