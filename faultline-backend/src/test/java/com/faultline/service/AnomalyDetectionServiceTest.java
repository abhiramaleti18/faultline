
package com.faultline.service;

import com.faultline.entity.Alert;
import com.faultline.entity.DatabaseMetric;
import com.faultline.repository.AlertRepository;
import com.faultline.repository.MetricsRepository;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import org.springframework.test.util.ReflectionTestUtils;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AnomalyDetectionServiceTest {

    @Mock
    private MetricsRepository metricsRepository;

    @Mock
    private AlertRepository alertRepository;

    @InjectMocks
    private AnomalyDetectionService anomalyDetectionService;

    private DatabaseMetric metric(double usage) {
        DatabaseMetric metric = new DatabaseMetric();
        metric.setConnectionUsagePercent(
                BigDecimal.valueOf(usage)
        );
        return metric;
    }

    private List<DatabaseMetric> createMetrics(double currentUsage) {
        return List.of(
                metric(currentUsage),
                metric(currentUsage),
                metric(currentUsage),
                metric(currentUsage),
                metric(currentUsage),
                metric(currentUsage)
        );
        }

    private void mockMetrics(double usage) {
        when(metricsRepository
                .findTop100ByMonitoredDatabase_IdOrderByRecordedAtDesc(3L))
                .thenReturn(createMetrics(usage));
    }

    @Test
    void shouldCreateWarningAlert() {

        mockMetrics(85);

        when(alertRepository
                .findByDatabaseIdAndMetricNameAndAlertTypeAndStatus(
                        3L,
                        "connection_usage_percent",
                        "HIGH_CONNECTION_USAGE",
                        "ACTIVE"
                ))
                .thenReturn(Optional.empty());

        anomalyDetectionService.analyzeDatabase(3L);

        ArgumentCaptor<Alert> captor =
                ArgumentCaptor.forClass(Alert.class);

        verify(alertRepository, times(1)).save(captor.capture());

        List<Alert> savedAlerts = captor.getAllValues();

        assertTrue(savedAlerts.stream().anyMatch(
                alert -> "WARNING".equals(alert.getSeverity())
                        && "HIGH_CONNECTION_USAGE".equals(alert.getAlertType())
        ));

        assertTrue(savedAlerts.stream().allMatch(
                alert -> "ACTIVE".equals(alert.getStatus())
        ));
    }

    @Test
    void shouldCreateCriticalAlert() {

        mockMetrics(97);

        when(alertRepository
                .findByDatabaseIdAndMetricNameAndAlertTypeAndStatus(
                        3L,
                        "connection_usage_percent",
                        "HIGH_CONNECTION_USAGE",
                        "ACTIVE"
                ))
                .thenReturn(Optional.empty());

        anomalyDetectionService.analyzeDatabase(3L);

        ArgumentCaptor<Alert> captor =
                ArgumentCaptor.forClass(Alert.class);

        verify(alertRepository, times(1)).save(captor.capture());

        List<Alert> savedAlerts = captor.getAllValues();

        assertTrue(savedAlerts.stream().anyMatch(
                alert -> "CRITICAL".equals(alert.getSeverity())
                        && "HIGH_CONNECTION_USAGE".equals(alert.getAlertType())
        ));

        assertTrue(savedAlerts.stream().allMatch(
                alert -> "ACTIVE".equals(alert.getStatus())
        ));
    }

    @Test
    void shouldUpdateExistingAlertInsteadOfCreatingDuplicate() {

        mockMetrics(97);

        Alert existingAlert = new Alert();

        ReflectionTestUtils.setField(existingAlert, "id", 1L);

        existingAlert.setSeverity("WARNING");
        existingAlert.setStatus("ACTIVE");

        when(alertRepository
                .findByDatabaseIdAndMetricNameAndAlertTypeAndStatus(
                        3L,
                        "connection_usage_percent",
                        "HIGH_CONNECTION_USAGE",
                        "ACTIVE"
                ))
                .thenReturn(Optional.of(existingAlert));

        anomalyDetectionService.analyzeDatabase(3L);

        verify(alertRepository).save(existingAlert);

        assertEquals("CRITICAL", existingAlert.getSeverity());
        assertEquals("ACTIVE", existingAlert.getStatus());
    }

    @Test
    void shouldResolveAlertWhenUsageRecovers() {

        mockMetrics(70);

        Alert existingAlert = new Alert();

        ReflectionTestUtils.setField(existingAlert, "id", 1L);

        existingAlert.setStatus("ACTIVE");

        when(alertRepository
                .findByDatabaseIdAndMetricNameAndAlertTypeAndStatus(
                        3L,
                        "connection_usage_percent",
                        "HIGH_CONNECTION_USAGE",
                        "ACTIVE"
                ))
                .thenReturn(Optional.of(existingAlert));

        anomalyDetectionService.analyzeDatabase(3L);

        verify(alertRepository).save(existingAlert);

        assertEquals("RESOLVED", existingAlert.getStatus());
        assertNotNull(existingAlert.getResolvedAt());
    }

    @Test
    void shouldNotCreateAlertWhenNoMetricsExist() {

        when(metricsRepository
                .findTop100ByMonitoredDatabase_IdOrderByRecordedAtDesc(3L))
                .thenReturn(List.of());

        anomalyDetectionService.analyzeDatabase(3L);

        verifyNoInteractions(alertRepository);
    }

    @Test
    void shouldIgnoreMetricsWhenConnectionUsageIsNull() {

        DatabaseMetric metric = new DatabaseMetric();

        when(metricsRepository
                .findTop100ByMonitoredDatabase_IdOrderByRecordedAtDesc(3L))
                .thenReturn(List.of(metric));

        anomalyDetectionService.analyzeDatabase(3L);

        verifyNoInteractions(alertRepository);
    }

    @Test
    void shouldNotCreateConnectionAlertWhenUsageIsNormal() {

        mockMetrics(50);

        anomalyDetectionService.analyzeDatabase(3L);

        verify(alertRepository, never()).save(
                argThat(alert ->
                        "HIGH_CONNECTION_USAGE".equals(alert.getAlertType())
                )
        );
    }

    @Test
    void shouldKeepAlertActiveWithinRecoveryHysteresisRange() {

        mockMetrics(77);

        Alert existingAlert = new Alert();

        ReflectionTestUtils.setField(existingAlert, "id", 1L);

        existingAlert.setSeverity("WARNING");
        existingAlert.setStatus("ACTIVE");

        when(alertRepository
                .findByDatabaseIdAndMetricNameAndAlertTypeAndStatus(
                        3L,
                        "connection_usage_percent",
                        "HIGH_CONNECTION_USAGE",
                        "ACTIVE"
                ))
                .thenReturn(Optional.of(existingAlert));

        anomalyDetectionService.analyzeDatabase(3L);

        verify(alertRepository, never()).save(
                argThat(alert ->
                        "RESOLVED".equals(alert.getStatus())
                                && "HIGH_CONNECTION_USAGE".equals(alert.getAlertType())
                )
        );

        assertEquals("ACTIVE", existingAlert.getStatus());
    }

    @Test
    void shouldResolveStatisticalAlertWhenZScoreReturnsToNormal() {

        List<DatabaseMetric> metrics = List.of(
                metric(50),
                metric(49),
                metric(51),
                metric(49),
                metric(51),
                metric(50)
        );

        when(metricsRepository
                .findTop100ByMonitoredDatabase_IdOrderByRecordedAtDesc(3L))
                .thenReturn(metrics);

        Alert existingStatisticalAlert = new Alert();

        ReflectionTestUtils.setField(
                existingStatisticalAlert,
                "id",
                2L
        );

        existingStatisticalAlert.setStatus("ACTIVE");

        when(alertRepository
                .findByDatabaseIdAndMetricNameAndAlertTypeAndStatus(
                        3L,
                        "connection_usage_percent",
                        "HIGH_CONNECTION_USAGE",
                        "ACTIVE"
                ))
                .thenReturn(Optional.empty());

        when(alertRepository
                .findByDatabaseIdAndMetricNameAndAlertTypeAndStatus(
                        3L,
                        "connection_usage_percent_z_score",
                        "STATISTICAL_ANOMALY",
                        "ACTIVE"
                ))
                .thenReturn(Optional.of(existingStatisticalAlert));

        anomalyDetectionService.analyzeDatabase(3L);

        assertEquals("RESOLVED", existingStatisticalAlert.getStatus());

        assertNotNull(existingStatisticalAlert.getResolvedAt());

        verify(alertRepository).save(existingStatisticalAlert);
    }
    @Test
        void shouldDetectAnomalyWhenHistoricalVarianceIsZero() {

        when(metricsRepository
                .findTop100ByMonitoredDatabase_IdOrderByRecordedAtDesc(3L))
                .thenReturn(List.of(
                        metric(25),
                        metric(11),
                        metric(11),
                        metric(11),
                        metric(11),
                        metric(11)
                ));

        anomalyDetectionService.analyzeDatabase(3L);

        ArgumentCaptor<Alert> captor =
                ArgumentCaptor.forClass(Alert.class);

        verify(alertRepository).save(captor.capture());

        Alert alert = captor.getValue();

        assertEquals("STATISTICAL_ANOMALY", alert.getAlertType());
        assertEquals("CRITICAL", alert.getSeverity());
        assertEquals("ACTIVE", alert.getStatus());

        assertEquals(
                7.0,
                alert.getObservedValue().doubleValue(),
                0.001
        );
    }
    @Test
        void shouldIgnoreMinorFluctuationsInFlatBaseline() {

        when(metricsRepository
                .findTop100ByMonitoredDatabase_IdOrderByRecordedAtDesc(3L))
                .thenReturn(List.of(
                        metric(12),
                        metric(11),
                        metric(11),
                        metric(11),
                        metric(11),
                        metric(11)
                ));

        anomalyDetectionService.analyzeDatabase(3L);

        verify(alertRepository, never()).save(any(Alert.class));
    }
    @Test
        void shouldResolveStatisticalAlertWithFlatBaseline() {

        mockMetrics(11);

        Alert existingAlert = new Alert();

        existingAlert.setStatus("ACTIVE");

        when(alertRepository
                .findByDatabaseIdAndMetricNameAndAlertTypeAndStatus(
                        3L,
                        "connection_usage_percent",
                        "HIGH_CONNECTION_USAGE",
                        "ACTIVE"
                ))
                .thenReturn(Optional.empty());

        when(alertRepository
                .findByDatabaseIdAndMetricNameAndAlertTypeAndStatus(
                        3L,
                        "connection_usage_percent_z_score",
                        "STATISTICAL_ANOMALY",
                        "ACTIVE"
                ))
                .thenReturn(Optional.of(existingAlert));

        anomalyDetectionService.analyzeDatabase(3L);

        assertEquals("RESOLVED", existingAlert.getStatus());
        assertNotNull(existingAlert.getResolvedAt());

        verify(alertRepository).save(existingAlert);
        }
    @Test
        void shouldSkipStatisticalDetectionWithInsufficientHistory() {

        when(metricsRepository
                .findTop100ByMonitoredDatabase_IdOrderByRecordedAtDesc(3L))
                .thenReturn(List.of(
                        metric(65),
                        metric(11),
                        metric(11)
                ));

        anomalyDetectionService.analyzeDatabase(3L);

        verify(alertRepository, never())
                .findByDatabaseIdAndMetricNameAndAlertTypeAndStatus(
                        3L,
                        "connection_usage_percent_z_score",
                        "STATISTICAL_ANOMALY",
                        "ACTIVE"
                );

        verify(alertRepository, never()).save(any(Alert.class));
    }
}
