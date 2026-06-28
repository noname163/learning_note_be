package com.learningnote.api;

import com.learningnote.api.dto.TopicRequest;
import com.learningnote.api.dto.TopicResponse;
import com.learningnote.api.dto.PageResponse;
import com.learningnote.domain.TopicPriority;
import com.learningnote.domain.TopicStatus;
import com.learningnote.service.TopicService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/topics")
public class TopicController {
    private final TopicService service;

    public TopicController(TopicService service) {
        this.service = service;
    }

    @GetMapping
    PageResponse<TopicResponse> search(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) TopicPriority priority,
            @RequestParam(required = false) TopicStatus status,
            @PageableDefault(size = 10, sort = "updatedAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return PageResponse.from(service.search(q, priority, status, pageable));
    }

    @GetMapping("/{id}")
    TopicResponse get(@PathVariable long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    TopicResponse create(@Valid @RequestBody TopicRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    TopicResponse update(@PathVariable long id, @Valid @RequestBody TopicRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) {
        service.delete(id);
    }
}
