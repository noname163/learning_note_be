package com.learningnote.api;

import com.learningnote.api.dto.TopicRequest;
import com.learningnote.api.dto.TopicResponse;
import com.learningnote.api.dto.PageResponse;
import com.learningnote.api.dto.QuestionRequest;
import com.learningnote.api.dto.QuestionResponse;
import com.learningnote.domain.TopicPriority;
import com.learningnote.domain.TopicStatus;
import com.learningnote.service.TopicService;
import com.learningnote.service.QuestionService;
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
    private final QuestionService questionService;

    public TopicController(TopicService service, QuestionService questionService) {
        this.service = service;
        this.questionService = questionService;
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

    @GetMapping("/{id}/questions")
    java.util.List<QuestionResponse> questions(@PathVariable long id) {
        return questionService.search(null, id, null, null, null, null, null);
    }

    @PostMapping("/{id}/questions")
    @ResponseStatus(HttpStatus.CREATED)
    QuestionResponse createQuestion(@PathVariable long id, @Valid @RequestBody QuestionRequest request) {
        return questionService.createForTopic(id, request);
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
