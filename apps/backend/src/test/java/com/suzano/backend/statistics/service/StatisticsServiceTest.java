package com.suzano.backend.statistics.service;

import com.suzano.backend.incident.repository.IncidentRepository;
import com.suzano.backend.incident.repository.ReportRepository;
import com.suzano.backend.resource.repository.ResourceRepository;
import com.suzano.backend.statistics.dto.DashboardStatisticsDTO;
import com.suzano.core.enums.IncidentStatus;
import com.suzano.core.enums.OperationalStatus;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Collections;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
@DisplayName("StatisticsService")
class StatisticsServiceTest {

    @Mock
    private IncidentRepository incidentRepository;

    @Mock
    private ResourceRepository resourceRepository;

    @Mock
    private ReportRepository reportRepository;

    @Test
    @DisplayName("should aggregate dashboard metrics")
    void shouldAggregateDashboardMetrics() {
        Clock clock = Clock.fixed(Instant.parse("2026-03-23T15:45:00Z"), ZoneOffset.UTC);
        StatisticsService service = new StatisticsService(
                incidentRepository,
                resourceRepository,
                reportRepository,
                clock
        );

        when(incidentRepository.countByStatusIn(List.of(
                IncidentStatus.OPEN,
                IncidentStatus.WAITING_OPERATOR,
                IncidentStatus.IN_PROGRESS
        ))).thenReturn(5L);
        when(incidentRepository.count()).thenReturn(42L);
        when(resourceRepository.countByStatusIn(List.of(
                OperationalStatus.DISPATCHED,
                OperationalStatus.ON_SITE
        ))).thenReturn(18L);
        when(resourceRepository.count()).thenReturn(45L);
        when(reportRepository.count()).thenReturn(127L);
        when(reportRepository.countByCreatedAtGreaterThanEqual(Instant.parse("2026-03-23T00:00:00Z")))
                .thenReturn(12L);
        when(reportRepository.findAll()).thenReturn(Collections.emptyList());
        when(incidentRepository.findByStatus(IncidentStatus.SOLVED)).thenReturn(Collections.emptyList());

        DashboardStatisticsDTO result = service.getDashboardStatistics(null);

        assertThat(result.occurrences().ongoing()).isEqualTo(5L);
        assertThat(result.occurrences().total()).isEqualTo(42L);
        assertThat(result.resources().active()).isEqualTo(18L);
        assertThat(result.resources().total()).isEqualTo(45L);
        assertThat(result.resources().percentage()).isEqualTo(40);
        assertThat(result.reports().total()).isEqualTo(127L);
        assertThat(result.reports().today()).isEqualTo(12L);

        verify(incidentRepository).countByStatusIn(List.of(
                IncidentStatus.OPEN,
                IncidentStatus.WAITING_OPERATOR,
                IncidentStatus.IN_PROGRESS
        ));
        verify(resourceRepository).countByStatusIn(List.of(
                OperationalStatus.DISPATCHED,
                OperationalStatus.ON_SITE
        ));
        verify(reportRepository).countByCreatedAtGreaterThanEqual(Instant.parse("2026-03-23T00:00:00Z"));
    }

    @Test
    @DisplayName("should return zero percentage when there are no resources")
    void shouldReturnZeroPercentageWhenThereAreNoResources() {
        Clock clock = Clock.fixed(Instant.parse("2026-03-23T15:45:00Z"), ZoneOffset.UTC);
        StatisticsService service = new StatisticsService(
                incidentRepository,
                resourceRepository,
                reportRepository,
                clock
        );

        when(incidentRepository.countByStatusIn(List.of(
                IncidentStatus.OPEN,
                IncidentStatus.WAITING_OPERATOR,
                IncidentStatus.IN_PROGRESS
        ))).thenReturn(0L);
        when(incidentRepository.count()).thenReturn(0L);
        when(resourceRepository.countByStatusIn(List.of(
                OperationalStatus.DISPATCHED,
                OperationalStatus.ON_SITE
        ))).thenReturn(0L);
        when(resourceRepository.count()).thenReturn(0L);
        when(reportRepository.count()).thenReturn(0L);
        when(reportRepository.countByCreatedAtGreaterThanEqual(Instant.parse("2026-03-23T00:00:00Z")))
                .thenReturn(0L);
        when(reportRepository.findAll()).thenReturn(Collections.emptyList());
        when(incidentRepository.findByStatus(IncidentStatus.SOLVED)).thenReturn(Collections.emptyList());

        DashboardStatisticsDTO result = service.getDashboardStatistics(null);

        assertThat(result.resources().percentage()).isZero();
    }
}
