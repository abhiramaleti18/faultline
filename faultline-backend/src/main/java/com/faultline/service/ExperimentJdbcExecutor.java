package com.faultline.service;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.jdbc.core.PreparedStatementCreator;
import org.springframework.stereotype.Component;

import java.sql.PreparedStatement;
import java.sql.ResultSet;

@Component
public class ExperimentJdbcExecutor {

    private final JdbcTemplate jdbcTemplate;

    public ExperimentJdbcExecutor(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public Integer executeConnectionCheck() {

        return jdbcTemplate.query(
                connectionCheckStatement(),
                (ResultSet rs) ->
                        rs.next() ? rs.getInt(1) : null
        );
    }

    public int executeMetricsQuery(Long databaseId) {

        return jdbcTemplate.query(
                connectionMetricsStatement(databaseId),
                (ResultSet rs) -> {
                    int rows = 0;

                    while (rs.next()) {
                        rs.getLong("id");
                        rows++;
                    }

                    return rows;
                }
        );
    }

    private PreparedStatementCreator connectionCheckStatement() {
        return connection -> {
            PreparedStatement statement =
                    connection.prepareStatement("SELECT 1");

            statement.setQueryTimeout(3);

            return statement;
        };
    }

    private PreparedStatementCreator connectionMetricsStatement(
            Long databaseId
    ) {
        return connection -> {
            PreparedStatement statement = connection.prepareStatement(
                    """
                    SELECT id, active_connections,
                           connection_usage_percent,
                           cache_hit_ratio, recorded_at
                    FROM database_metrics
                    WHERE database_id = ?
                    ORDER BY recorded_at DESC
                    LIMIT 20
                    """
            );

            statement.setLong(1, databaseId);
            statement.setQueryTimeout(3);

            return statement;
        };
    }
}