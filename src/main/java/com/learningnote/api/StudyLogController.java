package com.learningnote.api;

import com.learningnote.api.dto.*;
import com.learningnote.service.StudyLogService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/study-logs")
public class StudyLogController {
    private final StudyLogService service;

    public StudyLogController(StudyLogService service) {
        this.service = service;
    }

    @GetMapping
    List<StudyLogResponse> list() {
        return service.list();
    }

    @GetMapping("/today")
    List<StudyLogResponse> today() {
        return service.today();
    }

    @GetMapping("/minutes")
    StudyMinutesSummary minutes(@RequestParam LocalDate startDate, @RequestParam LocalDate endDate) {
        return service.minutes(startDate, endDate);
    }

    @GetMapping("/stats")
    StudyLogStatsResponse stats() {
        return service.stats();
    }

    @GetMapping("/{id}")
    StudyLogResponse get(@PathVariable long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    StudyLogResponse create(@Valid @RequestBody StudyLogRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    StudyLogResponse update(@PathVariable long id, @Valid @RequestBody StudyLogRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) {
        service.delete(id);
    }
}
