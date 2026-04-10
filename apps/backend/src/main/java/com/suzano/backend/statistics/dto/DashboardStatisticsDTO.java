package com.suzano.backend.statistics.dto;

import java.util.List;

public record DashboardStatisticsDTO(
        OccurrenceStats occurrences,
        ResourceStats resources,
        ReportStats reports,
        List<ReportSourceCountDTO> reportSources,
        List<ResponseTimePointDTO> responseTimes
) {
    public record OccurrenceStats(long ongoing, long total) {
    }

    public record ResourceStats(long active, long total, int percentage) {
    }

    public record ReportStats(long total, long today) {
    }

    public record ReportSourceCountDTO(String name, long value, String color) {
    }

    public record ResponseTimePointDTO(String time, long value) {
    }
}
