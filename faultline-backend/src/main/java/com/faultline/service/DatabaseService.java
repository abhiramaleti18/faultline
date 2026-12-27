package com.faultline.service;

import com.faultline.entity.MonitoredDatabase;
import com.faultline.repository.DatabaseRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class DatabaseService {

    private final DatabaseRepository databaseRepository;

    public DatabaseService(DatabaseRepository databaseRepository) {
        this.databaseRepository = databaseRepository;
    }

    @Transactional(readOnly = true)
    public List<MonitoredDatabase> getAllDatabases() {
        return databaseRepository.findAll();
    }
}