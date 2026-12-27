
package com.faultline.repository;

import com.faultline.entity.Alert;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AlertRepository extends JpaRepository<Alert, Long> {

    Optional<Alert> findByDatabaseIdAndMetricNameAndAlertTypeAndStatus(
            Long databaseId,
            String metricName,
            String alertType,
            String status
    );

    List<Alert> findByDatabaseIdOrderByLastDetectedAtDesc(Long databaseId);

    List<Alert> findByStatusOrderByLastDetectedAtDesc(String status);
}
