package com.faultline.service;

import com.faultline.entity.MonitoredDatabase;
import com.faultline.repository.DatabaseRepository;
import com.faultline.exception.ResourceNotFoundException;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;


@Service
public class DatabaseTargetValidator {

    private final DatabaseRepository databaseRepository;
    private final JdbcTemplate jdbcTemplate;

    public DatabaseTargetValidator(
            DatabaseRepository databaseRepository,
            JdbcTemplate jdbcTemplate) {

        this.databaseRepository = databaseRepository;
        this.jdbcTemplate = jdbcTemplate;
    }

    public void validateTarget(Long databaseId) {

        if (databaseId == null) {
            throw new IllegalArgumentException(
                    "Database ID is required"
            );
        }

        MonitoredDatabase database =
                databaseRepository.findById(databaseId)
                        .orElseThrow(() ->
                                new ResourceNotFoundException(
                                    "Database not found: " + databaseId
                            )
                        );

        String connectedDatabase = jdbcTemplate.queryForObject(
                "SELECT current_database()",
                String.class
        );

        if (!database.getDatabaseName().equals(connectedDatabase)) {
            throw new IllegalArgumentException(
                    "Workload execution is only supported for "
                            + "the connected database: "
                            + connectedDatabase
            );
        }
    }
}