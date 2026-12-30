
package com.faultline.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "database_metrics")
public class DatabaseMetric {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "database_id", nullable = false)
    private MonitoredDatabase monitoredDatabase;

    @Column(name = "active_connections")
    private Integer activeConnections;

    @Column(name = "cpu_usage")
    private BigDecimal cpuUsage;

    @Column(name = "recorded_at")
    private LocalDateTime recordedAt;

    @Column(name = "total_connections")
    private Integer totalConnections;

    @Column(name = "idle_connections")
    private Integer idleConnections;

    @Column(name = "idle_in_transaction_connections")
    private Integer idleInTransactionConnections;

    @Column(name = "max_connections")
    private Integer maxConnections;

    @Column(name = "connection_usage_percent")
    private BigDecimal connectionUsagePercent;

    @Column(name = "committed_transactions")
    private Long committedTransactions;

    @Column(name = "rolled_back_transactions")
    private Long rolledBackTransactions;

    @Column(name = "deadlocks")
    private Long deadlocks;

    @Column(name = "cache_hit_ratio")
    private BigDecimal cacheHitRatio;

    @Column(name = "metric_scope_version", nullable = false)
    private Integer metricScopeVersion = 1;

    public DatabaseMetric() {
    }

    // Getters and setters

    public Long getId() { return id; }

    public MonitoredDatabase getMonitoredDatabase() {
        return monitoredDatabase;
    }

    public void setMonitoredDatabase(
            MonitoredDatabase monitoredDatabase) {
        this.monitoredDatabase = monitoredDatabase;
    }

    public Integer getActiveConnections() {
        return activeConnections;
    }

    public void setActiveConnections(Integer value) {
        this.activeConnections = value;
    }

    public BigDecimal getCpuUsage() { return cpuUsage; }

    public void setCpuUsage(BigDecimal value) {
        this.cpuUsage = value;
    }

    public LocalDateTime getRecordedAt() {
        return recordedAt;
    }

    public void setRecordedAt(LocalDateTime value) {
        this.recordedAt = value;
    }

    public Integer getTotalConnections() {
        return totalConnections;
    }

    public void setTotalConnections(Integer value) {
        this.totalConnections = value;
    }

    public Integer getIdleConnections() {
        return idleConnections;
    }

    public void setIdleConnections(Integer value) {
        this.idleConnections = value;
    }

    public Integer getIdleInTransactionConnections() {
        return idleInTransactionConnections;
    }

    public void setIdleInTransactionConnections(Integer value) {
        this.idleInTransactionConnections = value;
    }

    public Integer getMaxConnections() { return maxConnections; }

    public void setMaxConnections(Integer value) {
        this.maxConnections = value;
    }

    public BigDecimal getConnectionUsagePercent() {
        return connectionUsagePercent;
    }

    public void setConnectionUsagePercent(BigDecimal value) {
        this.connectionUsagePercent = value;
    }

    public Long getCommittedTransactions() {
        return committedTransactions;
    }

    public void setCommittedTransactions(Long value) {
        this.committedTransactions = value;
    }

    public Long getRolledBackTransactions() {
        return rolledBackTransactions;
    }

    public void setRolledBackTransactions(Long value) {
        this.rolledBackTransactions = value;
    }

    public Long getDeadlocks() { return deadlocks; }

    public void setDeadlocks(Long value) {
        this.deadlocks = value;
    }

    public BigDecimal getCacheHitRatio() {
        return cacheHitRatio;
    }

    public void setCacheHitRatio(BigDecimal value) {
        this.cacheHitRatio = value;
    }

    public Integer getMetricScopeVersion() {
        return metricScopeVersion;
    }

    public void setMetricScopeVersion(Integer metricScopeVersion) {
        this.metricScopeVersion = metricScopeVersion;
    }
}
