package com.learningnote.api;

import com.learningnote.service.LearningService;
import org.springframework.web.bind.annotation.*;
import java.time.*;
import java.util.*;

@RestController
@RequestMapping("/api")
public class LearningController {
    private final LearningService service;

    LearningController(LearningService service) {
        this.service = service;
    }

    private String req(Map<String, ?> b, String k) {
        Object v = b.get(k);
        if (v == null || v.toString().isBlank())
            throw new IllegalArgumentException(k + " is required");
        return v.toString();
    }

    private String str(Map<String, ?> b, String k, String d) {
        Object v = b.get(k);
        return v == null ? d : v.toString();
    }

    private Long num(Map<String, ?> b, String k) {
        Object v = b.get(k);
        return v == null ? null : Long.valueOf(v.toString());
    }

    private Integer integer(Map<String, ?> b, String k, Integer d) {
        Object v = b.get(k);
        return v == null ? d : Integer.valueOf(v.toString());
    }

    private LocalDate date(Map<String, ?> b, String k) {
        Object v = b.get(k);
        return v == null || v.toString().isBlank() ? null : LocalDate.parse(v.toString());
    }

    @GetMapping("/dashboard")
    Map<String, Object> dashboard() {
        return service.dashboard();
    }

    @GetMapping("/study-plans")
    Object plans() {
        return service.plans();
    }

    @PostMapping("/study-plans")
    Object addPlan(@RequestBody Map<String, Object> b) {
        return service.savePlan(req(b, "title"), date(b, "startDate"), date(b, "endDate"), str(b, "goal", null),
                integer(b, "dailyTargetMinutes", 30), str(b, "status", "ACTIVE"));
    }
}
