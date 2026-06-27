package com.learningnote.api;

import com.learningnote.api.dto.TopicRequest;
import com.learningnote.api.dto.TopicResponse;
import com.learningnote.domain.TopicPriority;
import com.learningnote.domain.TopicStatus;
import com.learningnote.service.TopicService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/topics")
public class TopicController {
    private final TopicService service;

    public TopicController(TopicService service) {
        this.service = service;
    }

    @GetMapping
    Page<TopicResponse> search(
            Authentication authentication,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) TopicPriority priority,
            @RequestParam(required = false) TopicStatus status,
            @PageableDefault(size = 10, sort = "updatedAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return service.search(uid(authentication), q, priority, status, pageable);
    }

    @GetMapping("/{id}")
    TopicResponse get(Authentication authentication, @PathVariable long id) {
        return service.get(uid(authentication), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    TopicResponse create(Authentication authentication, @Valid @RequestBody TopicRequest request) {
        return service.create(uid(authentication), request);
    }

    @PutMapping("/{id}")
    TopicResponse update(Authentication authentication, @PathVariable long id, @Valid @RequestBody TopicRequest request) {
        return service.update(uid(authentication), id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(Authentication authentication, @PathVariable long id) {
        service.delete(uid(authentication), id);
    }

    private long uid(Authentication authentication) {
        return (Long) authentication.getPrincipal();
    }
}
