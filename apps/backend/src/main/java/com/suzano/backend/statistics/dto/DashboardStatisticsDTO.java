package com.suzano.backend.statistics.dto;

public record DashboardStatisticsDTO(
        OccurrenceStats occurrences,
        ResourceStats resources,
        ReportStats reports
) {
    public record OccurrenceStats(long ongoing, long total) {
    }

    public record ResourceStats(long active, long total, int percentage) {
    }

    public record ReportStats(long total, long today) {
    }
}
