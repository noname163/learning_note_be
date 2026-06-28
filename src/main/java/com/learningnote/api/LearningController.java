package com.learningnote.api;

import com.learningnote.service.LearningService;
import org.springframework.security.core.Authentication;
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

    private long uid(Authentication a) {
        return (Long) a.getPrincipal();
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
    Map<String, Object> dashboard(Authentication a) {
        return service.dashboard(uid(a));
    }

    @GetMapping("/questions/due")
    Object due(Authentication a) {
        return service.due(uid(a));
    }

    @PostMapping("/questions")
    Object addQuestion(Authentication a, @RequestBody Map<String, Object> b) {
        return service.saveQuestion(uid(a), num(b, "noteId"), req(b, "questionText"), req(b, "answer"),
                str(b, "hint", null), str(b, "difficulty", "MEDIUM"));
    }

    @PostMapping("/questions/{id}/review")
    Map<String, Object> review(Authentication a, @PathVariable long id, @RequestBody Map<String, String> b) {
        return Map.of("nextReviewDate", service.review(uid(a), id, req(b, "rating")));
    }

    @GetMapping("/skills")
    Object skills(Authentication a) {
        return service.skills(uid(a));
    }

    @PostMapping("/skills")
    Object addSkill(Authentication a, @RequestBody Map<String, Object> b) {
        return service.saveSkill(uid(a), req(b, "name"), str(b, "category", null), str(b, "description", null),
                str(b, "level", "BEGINNER"), str(b, "status", "TODO"), str(b, "proofQuestion", null),
                str(b, "proofAnswer", null), integer(b, "confidence", null));
    }

    @PutMapping("/skills/{id}")
    Object updateSkill(Authentication a, @PathVariable long id, @RequestBody Map<String, Object> b) {
        return service.updateSkill(uid(a), id, req(b, "name"), str(b, "category", null), str(b, "description", null),
                str(b, "level", "BEGINNER"), str(b, "status", "TODO"), str(b, "proofQuestion", null),
                str(b, "proofAnswer", null), integer(b, "confidence", null));
    }

    @GetMapping("/study-plans")
    Object plans(Authentication a) {
        return service.plans(uid(a));
    }

    @PostMapping("/study-plans")
    Object addPlan(Authentication a, @RequestBody Map<String, Object> b) {
        return service.savePlan(uid(a), req(b, "title"), date(b, "startDate"), date(b, "endDate"), str(b, "goal", null),
                integer(b, "dailyTargetMinutes", 30), str(b, "status", "ACTIVE"));
    }
}
