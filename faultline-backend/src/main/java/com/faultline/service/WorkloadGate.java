package com.faultline.service;

import java.util.concurrent.atomic.AtomicBoolean;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

/** One workload at a time across benchmarks and experiments in this JVM. */
@Component
public final class WorkloadGate {
    private final AtomicBoolean busy = new AtomicBoolean();

    void acquire() {
        if (!busy.compareAndSet(false, true)) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "A workload is already running");
        }
    }

    void release() {
        busy.set(false);
    }
}
