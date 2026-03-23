package com.suzano.backend.statistics.controller;

import com.suzano.backend.statistics.dto.DashboardStatisticsDTO;
import com.suzano.backend.statistics.service.StatisticsService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {

    private final StatisticsService service;

    public StatisticsController(StatisticsService service) {
        this.service = service;
    }

    @GetMapping
    public DashboardStatisticsDTO getDashboardStatistics() {
        return service.getDashboardStatistics();
    }
}
