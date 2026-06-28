package com.learningnote.api;

import com.learningnote.api.dto.DashboardSummaryResponse;
import com.learningnote.service.DashboardService;
import com.learningnote.service.LearningService;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api")
public class LearningController {
    private final LearningService service;
    private final DashboardService dashboardService;

    LearningController(LearningService service, DashboardService dashboardService) {
        this.service = service;
        this.dashboardService = dashboardService;
    }

    @GetMapping("/dashboard")
    Map<String, Object> dashboard() {
        return service.dashboard();
    }

    @GetMapping("/dashboard/summary")
    DashboardSummaryResponse dashboardSummary() {
        return dashboardService.summary();
    }
}
