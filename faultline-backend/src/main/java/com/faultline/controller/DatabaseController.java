package com.faultline.controller;

import com.faultline.dto.MonitoredDatabaseResponse;
import com.faultline.service.DatabaseService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/databases")
public class DatabaseController {

    private final DatabaseService databaseService;

    public DatabaseController(DatabaseService databaseService) {
        this.databaseService = databaseService;
    }

    @GetMapping
    public List<MonitoredDatabaseResponse> getAllDatabases() {

        return databaseService.getAllDatabases()
                .stream()
                .map(database -> new MonitoredDatabaseResponse(
                        database.getId(),
                        database.getDatabaseName(),
                        database.getHost(),
                        database.getPort(),
                        database.getCreatedAt()
                ))
                .toList();
    }
}