package com.faultline.service;

import org.junit.jupiter.api.Test;
import org.springframework.web.server.ResponseStatusException;
import static org.junit.jupiter.api.Assertions.*;

class TimedWorkloadTest {
    @Test
    void samplesAreBoundedButCountersRemainExact() {
        var result = new TimedWorkload.Result(true);
        for (int i = 0; i < 100_000; i++) result.success(2_000_000);
        result.failure();
        result.elapsedNanos = 2_000_000_000L;
        assertEquals(50_000, result.sample.size());
        assertEquals(100_000L, result.successes);
        assertEquals(1L, result.failures);
        assertEquals(2.0, result.averageMs());
        assertEquals(50_000.0, result.throughput());
    }

    @Test
    void conflictsAreRejectedUntilRelease() {
        WorkloadGate gate = new WorkloadGate();
        gate.acquire();
        try {
            var error = assertThrows(ResponseStatusException.class, gate::acquire);
            assertEquals(409, error.getStatusCode().value());
        } finally {
            gate.release();
        }
        gate.acquire();
        gate.release();
    }

    @Test
    void failedWarmupStopsTheRun() {
        assertThrows(IllegalStateException.class, () ->
                TimedWorkload.run(2, 1, 5, () -> {
                    throw new IllegalStateException("Unavailable");
                }, true));
    }

    @Test
    void workersCountSuccessfulRequestsAndExcludeWarmup() throws Exception {
        var calls = new java.util.concurrent.atomic.AtomicLong();
        var result = TimedWorkload.run(2, 1, 1, () -> {
            calls.incrementAndGet();
            java.util.concurrent.locks.LockSupport.parkNanos(1_000_000);
        }, true);
        assertTrue(result.successes > 0);
        assertTrue(calls.get() > result.successes);
        assertEquals(0L, result.failures);
        assertTrue(result.elapsedNanos >= 1_000_000_000L);
    }
}
