package com.learningnote.api;

import com.learningnote.api.dto.StudyPlanRequest;
import com.learningnote.api.dto.StudyPlanResponse;
import com.learningnote.service.StudyPlanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/study-plans")
public class StudyPlanController {
    private final StudyPlanService service;

    public StudyPlanController(StudyPlanService service) {
        this.service = service;
    }

    @GetMapping
    List<StudyPlanResponse> list() {
        return service.list();
    }

    @GetMapping("/{id}")
    StudyPlanResponse get(@PathVariable long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    StudyPlanResponse create(@Valid @RequestBody StudyPlanRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    StudyPlanResponse update(@PathVariable long id, @Valid @RequestBody StudyPlanRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) {
        service.delete(id);
    }
}
