package com.faultline.controller;

import com.faultline.dto.BenchmarkRequest;
import com.faultline.dto.BenchmarkResult;
import com.faultline.service.BenchmarkService;

import jakarta.validation.Valid;

import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/benchmarks")
public class BenchmarkController {

    private final BenchmarkService benchmarkService;

    public BenchmarkController(
            BenchmarkService benchmarkService) {

        this.benchmarkService = benchmarkService;
    }

    @PostMapping("/run")
    public BenchmarkResult runBenchmark(
            @Valid @RequestBody BenchmarkRequest request)
            throws InterruptedException {

        return benchmarkService.runBenchmark(request);
    }
}