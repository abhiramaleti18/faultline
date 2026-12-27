package com.faultline.repository;

import com.faultline.entity.FailureExperiment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExperimentRepository
        extends JpaRepository<FailureExperiment, Long> {

    List<FailureExperiment> findByDatabaseIdOrderByCreatedAtDesc(
            Long databaseId
    );

    List<FailureExperiment> findAllByOrderByCreatedAtDesc();
}