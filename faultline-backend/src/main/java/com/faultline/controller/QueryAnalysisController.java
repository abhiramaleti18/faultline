package com.faultline.controller;

import com.faultline.dto.QueryStatResponse;
import com.faultline.service.QueryAnalysisService;

import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/queries")
public class QueryAnalysisController {

    private final QueryAnalysisService queryAnalysisService;

    public QueryAnalysisController(
            QueryAnalysisService queryAnalysisService) {
        this.queryAnalysisService = queryAnalysisService;
    }

    @GetMapping("/top")
    public List<QueryStatResponse> getTopQueries(
            @RequestParam(defaultValue = "10") int limit) {

        return queryAnalysisService.getTopQueries(limit);
    }
}