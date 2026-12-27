package com.faultline.service;

import com.faultline.dto.QueryStatResponse;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class QueryAnalysisService {

    private final JdbcTemplate jdbcTemplate;

    public QueryAnalysisService(JdbcTemplate jdbcTemplate) {
        this.jdbcTemplate = jdbcTemplate;
    }

    public List<QueryStatResponse> getTopQueries(int limit) {

        if (limit < 1 || limit > 100) {
            throw new IllegalArgumentException(
                    "Limit must be between 1 and 100"
            );
        }

        String sql = """
            SELECT
                queryid,
                query,
                calls,
                total_exec_time,
                mean_exec_time,
                rows,
                shared_blks_hit,
                shared_blks_read
            FROM pg_stat_statements
            WHERE dbid = (
                SELECT oid
                FROM pg_database
                WHERE datname = current_database()
            )
            ORDER BY total_exec_time DESC
            LIMIT ?
            """;

        return jdbcTemplate.query(
                sql,
                (rs, rowNum) -> new QueryStatResponse(
                        rs.getLong("queryid"),
                        rs.getString("query"),
                        rs.getLong("calls"),
                        rs.getDouble("total_exec_time"),
                        rs.getDouble("mean_exec_time"),
                        rs.getLong("rows"),
                        rs.getLong("shared_blks_hit"),
                        rs.getLong("shared_blks_read")
                ),
                limit
        );
    }
}