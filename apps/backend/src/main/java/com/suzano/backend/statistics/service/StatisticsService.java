package com.suzano.backend.statistics.service;

import com.suzano.backend.incident.repository.IncidentRepository;
import com.suzano.backend.incident.repository.ReportRepository;
import com.suzano.backend.resource.repository.ResourceRepository;
import com.suzano.backend.statistics.dto.DashboardStatisticsDTO;
import com.suzano.core.enums.IncidentStatus;
import com.suzano.core.enums.OperationalStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;

@Service
public class StatisticsService {

    private static final List<IncidentStatus> ONGOING_INCIDENT_STATUSES = List.of(
            IncidentStatus.OPEN,
            IncidentStatus.WAITING_OPERATOR,
            IncidentStatus.IN_PROGRESS
    );

    private static final List<OperationalStatus> ACTIVE_RESOURCE_STATUSES = List.of(
            OperationalStatus.DISPATCHED,
            OperationalStatus.ON_SITE
    );

    private final IncidentRepository incidentRepository;
    private final ResourceRepository resourceRepository;
    private final ReportRepository reportRepository;
    private final Clock clock;

    @Autowired
    public StatisticsService(
            IncidentRepository incidentRepository,
            ResourceRepository resourceRepository,
            ReportRepository reportRepository
    ) {
        this(incidentRepository, resourceRepository, reportRepository, Clock.systemUTC());
    }

    StatisticsService(
            IncidentRepository incidentRepository,
            ResourceRepository resourceRepository,
            ReportRepository reportRepository,
            Clock clock
    ) {
        this.incidentRepository = incidentRepository;
        this.resourceRepository = resourceRepository;
        this.reportRepository = reportRepository;
        this.clock = clock;
    }

    @Transactional(readOnly = true)
    public DashboardStatisticsDTO getDashboardStatistics() {
        long ongoingOccurrences = incidentRepository.countByStatusIn(ONGOING_INCIDENT_STATUSES);
        long totalOccurrences = incidentRepository.count();

        long activeResources = resourceRepository.countByStatusIn(ACTIVE_RESOURCE_STATUSES);
        long totalResources = resourceRepository.count();

        long totalReports = reportRepository.count();
        long reportsToday = reportRepository.countByCreatedAtGreaterThanEqual(
                LocalDate.now(clock).atStartOfDay().toInstant(ZoneOffset.UTC)
        );

        int resourceUsagePercentage = totalResources == 0
                ? 0
                : (int) ((activeResources * 100) / totalResources);

        return new DashboardStatisticsDTO(
                new DashboardStatisticsDTO.OccurrenceStats(ongoingOccurrences, totalOccurrences),
                new DashboardStatisticsDTO.ResourceStats(activeResources, totalResources, resourceUsagePercentage),
                new DashboardStatisticsDTO.ReportStats(totalReports, reportsToday)
        );
    }
}
