package com.faultline.controller;

import com.faultline.dto.ExperimentRequest;
import com.faultline.entity.FailureExperiment;
import com.faultline.service.FailureExperimentService;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/experiments")
public class FailureExperimentController {

    private final FailureExperimentService experimentService;

    public FailureExperimentController(
            FailureExperimentService experimentService
    ) {
        this.experimentService = experimentService;
    }

    @PostMapping("/run")
    public ResponseEntity<FailureExperiment> runExperiment(
            @Valid @RequestBody ExperimentRequest request
    ) {
        return ResponseEntity.ok(
                experimentService.runExperiment(request)
        );
    }

    @GetMapping
    public ResponseEntity<List<FailureExperiment>> getAllExperiments() {
        return ResponseEntity.ok(
                experimentService.getAllExperiments()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<FailureExperiment> getExperiment(
            @PathVariable Long id
    ) {
        return ResponseEntity.ok(
                experimentService.getExperiment(id)
        );
    }

    @GetMapping("/database/{databaseId}")
    public ResponseEntity<List<FailureExperiment>> getExperimentsByDatabase(
            @PathVariable Long databaseId
    ) {
        return ResponseEntity.ok(
                experimentService.getExperimentsByDatabase(databaseId)
        );
    }
}