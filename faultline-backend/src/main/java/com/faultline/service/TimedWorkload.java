package com.faultline.service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.*;

/** A pool belongs to one run. Each phase starts after all its workers are ready. */
final class TimedWorkload {
    private TimedWorkload() {}

    static Result run(int workers, int warmup, int duration, Runnable query, boolean sample)
            throws InterruptedException {
        ExecutorService pool = Executors.newFixedThreadPool(workers);
        try {
            if (warmup > 0) {
                phase(pool, workers, warmup, query, false, true);
            }
            return phase(pool, workers, duration, query, sample, false);
        } finally {
            pool.shutdownNow();
            try {
                if (!pool.awaitTermination(7, TimeUnit.SECONDS)) {
                    throw new IllegalStateException("Workload workers did not stop in time");
                }
            } catch (InterruptedException interrupted) {
                Thread.currentThread().interrupt();
                throw interrupted;
            }
        }
    }

    private static Result phase(ExecutorService pool, int workers, int seconds,
                                Runnable query, boolean sample, boolean warmup)
            throws InterruptedException {
        Result result = new Result(sample);
        CountDownLatch ready = new CountDownLatch(workers);
        CompletableFuture<Long> deadline = new CompletableFuture<>();
        List<Future<Long>> tasks = new ArrayList<>();
        for (int i = 0; i < workers; i++) {
            tasks.add(pool.submit(() -> {
                ready.countDown();
                long end = deadline.get();
                while (!Thread.currentThread().isInterrupted() && System.nanoTime() - end < 0) {
                    long before = System.nanoTime();
                    try {
                        query.run();
                    } catch (RuntimeException failure) {
                        if (warmup) throw failure;
                        result.failure();
                        continue;
                    }
                    result.success(System.nanoTime() - before);
                }
                return System.nanoTime();
            }));
        }
        try {
            if (!ready.await(5, TimeUnit.SECONDS)) throw new TimeoutException();
            long start = System.nanoTime();
            long end = start + TimeUnit.SECONDS.toNanos(seconds);
            deadline.complete(end);
            // Include the drain time of queries that started before the cutoff.
            long stop = end + TimeUnit.SECONDS.toNanos(8);
            for (Future<Long> task : tasks) {
                long finished = task.get(stop - System.nanoTime(), TimeUnit.NANOSECONDS);
                result.elapsedNanos = Math.max(result.elapsedNanos, finished - start);
            }
            return result;
        } catch (ExecutionException e) {
            throw new IllegalStateException("Worker failed", e.getCause());
        } catch (TimeoutException e) {
            throw new IllegalStateException("Workload timed out", e);
        }
    }

    static final class Result {
        static final int SAMPLE_LIMIT = 50_000;
        final List<Long> sample = new ArrayList<>();
        private final boolean sampling;
        long successes;
        long failures;
        long elapsedNanos;
        double totalNanos;

        Result(boolean sampling) {
            this.sampling = sampling;
        }

        synchronized void failure() {
            failures++;
        }

        synchronized void success(long nanos) {
            successes++;
            totalNanos += nanos;
            if (!sampling) return;
            // Uniform reservoir: later requests have the same chance as earlier ones.
            if (successes <= SAMPLE_LIMIT) {
                sample.add(nanos);
            } else {
                long slot = ThreadLocalRandom.current().nextLong(successes);
                if (slot < SAMPLE_LIMIT) sample.set((int) slot, nanos);
            }
        }

        double averageMs() {
            return successes == 0 ? 0 : totalNanos / successes / 1_000_000.0;
        }

        double throughput() {
            return elapsedNanos == 0 ? 0 : successes * 1_000_000_000.0 / elapsedNanos;
        }
    }
}
