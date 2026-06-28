package com.learningnote.api;

import com.learningnote.api.dto.LearnSessionAnswerRequest;
import com.learningnote.api.dto.LearnSessionRequest;
import com.learningnote.api.dto.QuestionResponse;
import com.learningnote.api.dto.ReviewSessionResponse;
import com.learningnote.service.LearnSessionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/learn/sessions")
public class LearnController {
    private final LearnSessionService service;

    public LearnController(LearnSessionService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    ReviewSessionResponse create(@RequestBody LearnSessionRequest request) {
        return service.create(request);
    }

    @GetMapping("/{sessionId}")
    ReviewSessionResponse get(@PathVariable long sessionId) {
        return service.get(sessionId);
    }

    @PostMapping("/{sessionId}/items/{questionId}/answer")
    QuestionResponse answer(@PathVariable long sessionId, @PathVariable long questionId,
                            @RequestBody LearnSessionAnswerRequest request) {
        return service.answer(sessionId, questionId, request);
    }

    @PostMapping("/{sessionId}/finish")
    ReviewSessionResponse finish(@PathVariable long sessionId) {
        return service.finish(sessionId);
    }
}
