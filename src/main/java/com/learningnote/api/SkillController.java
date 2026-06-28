package com.learningnote.api;

import com.learningnote.api.dto.PageResponse;
import com.learningnote.api.dto.SkillRequest;
import com.learningnote.api.dto.SkillResponse;
import com.learningnote.domain.SkillLevel;
import com.learningnote.domain.SkillStatus;
import com.learningnote.service.SkillService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/skills")
public class SkillController {
    private final SkillService service;

    public SkillController(SkillService service) {
        this.service = service;
    }

    @GetMapping
    PageResponse<SkillResponse> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) SkillLevel level,
            @RequestParam(required = false) SkillStatus status,
            @RequestParam(required = false) Integer confidence,
            @PageableDefault(size = 50, sort = "category", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return PageResponse.from(service.search(q, level, status, confidence, pageable));
    }

    @GetMapping("/{id}")
    SkillResponse get(@PathVariable long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    SkillResponse create(@Valid @RequestBody SkillRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    SkillResponse update(@PathVariable long id, @Valid @RequestBody SkillRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) {
        service.delete(id);
    }
}
