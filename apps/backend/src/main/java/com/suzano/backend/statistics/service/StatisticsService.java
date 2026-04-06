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
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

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
    public DashboardStatisticsDTO getDashboardStatistics(String dateStr) {
        LocalDate filterDate = dateStr != null && !dateStr.isEmpty() ? LocalDate.parse(dateStr) : null;
        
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

        // Map colors and names for Report Sources
        List<DashboardStatisticsDTO.ReportSourceCountDTO> reportSources = new ArrayList<>();
        List<com.suzano.backend.incident.entity.ReportEntity> allReports = reportRepository.findAll();
        
        if (filterDate != null) {
            allReports = allReports.stream()
                .filter(r -> r.getCreatedAt() != null && r.getCreatedAt().atZone(ZoneId.of("America/Sao_Paulo")).toLocalDate().equals(filterDate))
                .toList();
        }

        Map<String, Long> groupedCounts = allReports.stream()
            .flatMap(r -> r.getSources() != null ? r.getSources().stream() : java.util.stream.Stream.<com.suzano.core.enums.ReportSource>empty())
            .collect(Collectors.groupingBy(Enum::name, Collectors.counting()));

        for (Map.Entry<String, Long> entry : groupedCounts.entrySet()) {
            String source = entry.getKey();
            long count = entry.getValue();
            
            String name = source;
            String color = "#3A52FF"; // Default
            switch (source) {
                case "PATROL": name = "Patrulha"; color = "#00D194"; break;
                case "SATELLITE": name = "Satélite"; color = "#3A52FF"; break;
                case "TOWER": name = "Torre de Vig."; color = "#FFB800"; break;
                case "CITIZEN": name = "Cidadão"; color = "#EF4444"; break;
                case "AIRCRAFT": name = "Aeronave"; color = "#6B7280"; break;
                case "CAMERA": name = "Câmera"; color = "#8B5CF6"; break;
            }
            reportSources.add(new DashboardStatisticsDTO.ReportSourceCountDTO(name, count, color));
        }

        // Response time logic based on recent SOLVED incidents
        List<DashboardStatisticsDTO.ResponseTimePointDTO> responseTimes = new ArrayList<>();
        List<com.suzano.backend.incident.entity.IncidentEntity> solvedIncidents = incidentRepository.findByStatus(IncidentStatus.SOLVED);
        
        if (filterDate != null) {
            solvedIncidents = solvedIncidents.stream()
                .filter(i -> i.getSolvedAt() != null && i.getSolvedAt().atZone(ZoneId.of("America/Sao_Paulo")).toLocalDate().equals(filterDate))
                .toList();
        }
        
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("HH'h'").withZone(ZoneId.of("America/Sao_Paulo"));
        Map<String, List<Long>> timeMap = new HashMap<>(); // Using explicit types

        for(com.suzano.backend.incident.entity.IncidentEntity incident : solvedIncidents) {
            if(incident.getSolvedAt() != null && incident.getCreatedAt() != null) {
                long minutes = java.time.Duration.between(incident.getCreatedAt(), incident.getSolvedAt()).toMinutes();
                String timeBucket = formatter.format(incident.getSolvedAt());
                timeMap.computeIfAbsent(timeBucket, k -> new ArrayList<>()).add(minutes);
            }
        }
        
        for (Map.Entry<String, List<Long>> entry : timeMap.entrySet()) {
            long avg = entry.getValue().stream().mapToLong(Long::longValue).sum() / entry.getValue().size();
            responseTimes.add(new DashboardStatisticsDTO.ResponseTimePointDTO(entry.getKey(), avg));
        }
        
        // Ensure some data so chart doesn't break if no solved incidents exist
        if(responseTimes.isEmpty()) {
             responseTimes.add(new DashboardStatisticsDTO.ResponseTimePointDTO("12h", 0));
        }

        return new DashboardStatisticsDTO(
                new DashboardStatisticsDTO.OccurrenceStats(ongoingOccurrences, totalOccurrences),
                new DashboardStatisticsDTO.ResourceStats(activeResources, totalResources, resourceUsagePercentage),
                new DashboardStatisticsDTO.ReportStats(totalReports, reportsToday),
                reportSources,
                responseTimes
        );
    }
}
