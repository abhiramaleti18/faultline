
package com.faultline.service;

import com.faultline.entity.Alert;
import com.faultline.entity.DatabaseMetric;
import com.faultline.repository.AlertRepository;
import com.faultline.repository.MetricsRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Service
public class AnomalyDetectionService {

    private final MetricsRepository metricsRepository;
    private final AlertRepository alertRepository;

    private static final double STATISTICAL_WARNING_Z_SCORE = 3.0;
    private static final double STATISTICAL_CRITICAL_Z_SCORE = 5.0;
    private static final double STATISTICAL_RECOVERY_Z_SCORE = 2.0;
    private static final double MIN_STANDARD_DEVIATION = 2.0;

    private static final BigDecimal WARNING_THRESHOLD =
            new BigDecimal("80");

    private static final BigDecimal CRITICAL_THRESHOLD =
            new BigDecimal("95");

    private static final BigDecimal RECOVERY_THRESHOLD =
            new BigDecimal("75");

    public AnomalyDetectionService(
            MetricsRepository metricsRepository,
            AlertRepository alertRepository
    ) {
        this.metricsRepository = metricsRepository;
        this.alertRepository = alertRepository;
    }

    @Transactional
    public void analyzeDatabase(Long databaseId) {

        List<DatabaseMetric> metrics =
                metricsRepository
                        .findTop100ByMonitoredDatabase_IdOrderByRecordedAtDesc(
                                databaseId
                        );

        if (metrics.isEmpty()) {
            return;
        }

        DatabaseMetric currentMetric = metrics.get(0);

        BigDecimal currentUsage =
                currentMetric.getConnectionUsagePercent();

        if (currentUsage == null) {
            return;
        }

        List<BigDecimal> historicalValues = metrics.stream()
                .skip(1)
                .filter(metric ->
                        java.util.Objects.equals(
                                metric.getMetricScopeVersion(),
                                currentMetric.getMetricScopeVersion()
                        )
                )
                .limit(20)
                .map(DatabaseMetric::getConnectionUsagePercent)
                .filter(value -> value != null)
                .toList();

        double zScore = calculateZScore(
                currentUsage.doubleValue(),
                historicalValues
        );

        evaluateConnectionUsage(
                databaseId,
                currentUsage
        );

        if (Double.isFinite(zScore)) {
            evaluateStatisticalAnomaly(
                    databaseId,
                    currentUsage,
                    zScore
            );
        }
    }

    private double calculateZScore(
                double currentValue,
                List<BigDecimal> historicalValues
        ) {

        if (historicalValues.size() < 5) {
                return Double.NaN;
        }

        double mean = historicalValues.stream()
                .mapToDouble(BigDecimal::doubleValue)
                .average()
                .orElse(0);

        double variance = historicalValues.stream()
                .mapToDouble(value ->
                        Math.pow(value.doubleValue() - mean, 2))
                .average()
                .orElse(0);

        double standardDeviation = Math.sqrt(variance);

        double effectiveDeviation = Math.max(
                standardDeviation,
                MIN_STANDARD_DEVIATION
        );

        return (currentValue - mean) / effectiveDeviation;
        }

    private void evaluateConnectionUsage(
            Long databaseId,
            BigDecimal currentUsage
    ) {

        String metricName = "connection_usage_percent";
        String alertType = "HIGH_CONNECTION_USAGE";

        Optional<Alert> existingAlert =
                alertRepository
                        .findByDatabaseIdAndMetricNameAndAlertTypeAndStatus(
                                databaseId,
                                metricName,
                                alertType,
                                "ACTIVE"
                        );

        if (currentUsage.compareTo(CRITICAL_THRESHOLD) >= 0) {

            createOrUpdateAlert(
                    existingAlert,
                    databaseId,
                    metricName,
                    alertType,
                    "CRITICAL",
                    currentUsage,
                    CRITICAL_THRESHOLD,
                    "Database connection usage is critically high."
            );

        } else if (currentUsage.compareTo(WARNING_THRESHOLD) >= 0) {

            createOrUpdateAlert(
                    existingAlert,
                    databaseId,
                    metricName,
                    alertType,
                    "WARNING",
                    currentUsage,
                    WARNING_THRESHOLD,
                    "Database connection usage is high."
            );

        } else if (currentUsage.compareTo(RECOVERY_THRESHOLD) < 0) {

            existingAlert.ifPresent(alert -> {
                alert.setStatus("RESOLVED");
                alert.setResolvedAt(currentMetricTime());
                alertRepository.save(alert);
            });
        }
    }

    private void evaluateStatisticalAnomaly(
            Long databaseId,
            BigDecimal currentUsage,
            double zScore
    ) {

        String metricName = "connection_usage_percent_z_score";
        String alertType = "STATISTICAL_ANOMALY";

        double absoluteZScore = Math.abs(zScore);

        Optional<Alert> existingAlert =
                alertRepository
                        .findByDatabaseIdAndMetricNameAndAlertTypeAndStatus(
                                databaseId,
                                metricName,
                                alertType,
                                "ACTIVE"
                        );

        if (absoluteZScore >= STATISTICAL_CRITICAL_Z_SCORE) {

            createOrUpdateAlert(
                    existingAlert,
                    databaseId,
                    metricName,
                    alertType,
                    "CRITICAL",
                    BigDecimal.valueOf(absoluteZScore),
                    BigDecimal.valueOf(STATISTICAL_CRITICAL_Z_SCORE),
                    "Connection usage is an extreme statistical anomaly. "
                            + "Current usage: " + currentUsage
                            + "%, absolute Z-score: " + absoluteZScore
            );

        } else if (absoluteZScore >= STATISTICAL_WARNING_Z_SCORE) {

            createOrUpdateAlert(
                    existingAlert,
                    databaseId,
                    metricName,
                    alertType,
                    "WARNING",
                    BigDecimal.valueOf(absoluteZScore),
                    BigDecimal.valueOf(STATISTICAL_WARNING_Z_SCORE),
                    "Connection usage is statistically unusual. "
                            + "Current usage: " + currentUsage
                            + "%, absolute Z-score: " + absoluteZScore
            );

        } else if (absoluteZScore < STATISTICAL_RECOVERY_Z_SCORE) {

            existingAlert.ifPresent(alert -> {
                alert.setStatus("RESOLVED");
                alert.setResolvedAt(currentMetricTime());
                alertRepository.save(alert);
            });
        }
    }

    private void createOrUpdateAlert(
            Optional<Alert> existingAlert,
            Long databaseId,
            String metricName,
            String alertType,
            String severity,
            BigDecimal observedValue,
            BigDecimal thresholdValue,
            String message
    ) {

        Alert alert = existingAlert.orElseGet(Alert::new);

        if (alert.getId() == null) {
            alert.setDatabaseId(databaseId);
            alert.setMetricName(metricName);
            alert.setAlertType(alertType);
            alert.setFirstDetectedAt(currentMetricTime());
        }

        alert.setSeverity(severity);
        alert.setMessage(message);
        alert.setObservedValue(observedValue);
        alert.setThresholdValue(thresholdValue);
        alert.setStatus("ACTIVE");
        alert.setLastDetectedAt(currentMetricTime());
        alert.setResolvedAt(null);

        alertRepository.save(alert);
    }

    private java.time.LocalDateTime currentMetricTime() {
        return java.time.LocalDateTime.now();
    }
}
