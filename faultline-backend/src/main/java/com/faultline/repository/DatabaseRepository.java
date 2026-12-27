package com.faultline.repository;
import java.util.Optional;
import com.faultline.entity.MonitoredDatabase;
import com.faultline.entity.MonitoredDatabase;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DatabaseRepository extends JpaRepository<MonitoredDatabase, Long> {
        Optional<MonitoredDatabase> findByDatabaseName(
                String databaseName
        );
}
