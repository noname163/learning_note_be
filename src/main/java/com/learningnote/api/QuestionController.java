package com.learningnote.api;

import com.learningnote.api.dto.QuestionRequest;
import com.learningnote.api.dto.QuestionResponse;
import com.learningnote.api.dto.QuestionReviewRequest;
import com.learningnote.service.QuestionService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {
    private final QuestionService service;

    public QuestionController(QuestionService service) {
        this.service = service;
    }

    @GetMapping
    List<QuestionResponse> list(@RequestParam(required = false) Long noteId) {
        return service.list(noteId);
    }

    @GetMapping("/review-today")
    List<QuestionResponse> reviewToday() {
        return service.reviewToday();
    }

    @GetMapping("/{id}")
    QuestionResponse get(@PathVariable long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    QuestionResponse create(@Valid @RequestBody QuestionRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    QuestionResponse update(@PathVariable long id, @Valid @RequestBody QuestionRequest request) {
        return service.update(id, request);
    }

    @PostMapping("/{id}/review")
    QuestionResponse review(@PathVariable long id, @Valid @RequestBody QuestionReviewRequest request) {
        return service.review(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) {
        service.delete(id);
    }
}
