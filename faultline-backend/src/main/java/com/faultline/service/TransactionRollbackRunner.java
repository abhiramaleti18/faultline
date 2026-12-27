package com.faultline.service;

import com.faultline.dto.ExperimentRequest;
import com.faultline.dto.ExperimentResult;
import com.faultline.enums.ExperimentType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Component;
import org.springframework.transaction.support.TransactionTemplate;

import java.util.UUID;

@Component
public class TransactionRollbackRunner implements ExperimentRunner {

    private final JdbcTemplate jdbcTemplate;
    private final TransactionTemplate transactionTemplate;

    public TransactionRollbackRunner(
            JdbcTemplate jdbcTemplate,
            TransactionTemplate transactionTemplate
    ) {
        this.jdbcTemplate = jdbcTemplate;
        this.transactionTemplate = transactionTemplate;
    }

    @Override
    public ExperimentType getType() {
        return ExperimentType.TRANSACTION_ROLLBACK;
    }

    @Override
    public ExperimentResult execute(ExperimentRequest request) {

        long startTime = System.nanoTime();

        String marker = "rollback-" + UUID.randomUUID();

        try {
            transactionTemplate.executeWithoutResult(status -> {

                jdbcTemplate.update(
                        """
                        INSERT INTO experiment_rollback_test
                        (experiment_marker)
                        VALUES (?)
                        """,
                        marker
                );

                status.setRollbackOnly();
            });

            Integer count = jdbcTemplate.queryForObject(
                    """
                    SELECT COUNT(*)
                    FROM experiment_rollback_test
                    WHERE experiment_marker = ?
                    """,
                    Integer.class,
                    marker
            );

            long durationMs =
                    (System.nanoTime() - startTime) / 1_000_000;

            if (count != null && count == 0) {
                return new ExperimentResult(
                        true,
                        "Transaction rolled back successfully. No test data persisted.",
                        null,
                        durationMs
                );
            }

            return new ExperimentResult(
                    false,
                    "Rollback verification failed.",
                    "Test record unexpectedly persisted.",
                    durationMs
            );

        } catch (Exception exception) {

            long durationMs =
                    (System.nanoTime() - startTime) / 1_000_000;

            return new ExperimentResult(
                    false,
                    "Transaction rollback experiment failed.",
                    exception.getMessage(),
                    durationMs
            );
        }
    }
}