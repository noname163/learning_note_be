package com.learningnote.api;

import com.learningnote.api.dto.LearnSessionAnswerRequest;
import com.learningnote.api.dto.LearnSessionNavigateRequest;
import com.learningnote.api.dto.LearnSessionRequest;
import com.learningnote.api.dto.LearnSessionSummaryResponse;
import com.learningnote.api.dto.ReviewSessionItemResponse;
import com.learningnote.api.dto.ReviewSessionResponse;
import com.learningnote.service.LearnSessionService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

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

    @GetMapping
    List<ReviewSessionResponse> list() {
        return service.list();
    }

    @GetMapping("/active")
    ReviewSessionResponse active() {
        return service.active();
    }

    @GetMapping("/{sessionId}")
    ReviewSessionResponse get(@PathVariable long sessionId) {
        return service.get(sessionId);
    }

    @PostMapping("/{sessionId}/start")
    ReviewSessionResponse start(@PathVariable long sessionId) {
        return service.start(sessionId);
    }

    @PostMapping("/{sessionId}/pause")
    ReviewSessionResponse pause(@PathVariable long sessionId) {
        return service.pause(sessionId);
    }

    @PostMapping("/{sessionId}/resume")
    ReviewSessionResponse resume(@PathVariable long sessionId) {
        return service.resume(sessionId);
    }

    @PostMapping("/{sessionId}/items/{itemId}/answer")
    ReviewSessionResponse answer(@PathVariable long sessionId, @PathVariable long itemId,
                                 @RequestBody LearnSessionAnswerRequest request) {
        return service.answer(sessionId, itemId, request);
    }

    @PutMapping("/{sessionId}/items/{itemId}/answer")
    ReviewSessionResponse editAnswer(@PathVariable long sessionId, @PathVariable long itemId,
                                     @RequestBody LearnSessionAnswerRequest request) {
        return service.editAnswer(sessionId, itemId, request);
    }

    @PostMapping("/{sessionId}/items/{itemId}/draft")
    ReviewSessionResponse draft(@PathVariable long sessionId, @PathVariable long itemId,
                                @RequestBody LearnSessionAnswerRequest request) {
        return service.draft(sessionId, itemId, request);
    }

    @GetMapping("/{sessionId}/items/{itemId}")
    ReviewSessionItemResponse item(@PathVariable long sessionId, @PathVariable long itemId) {
        return service.item(sessionId, itemId);
    }

    @PostMapping("/{sessionId}/navigate")
    ReviewSessionResponse navigate(@PathVariable long sessionId, @RequestBody LearnSessionNavigateRequest request) {
        return service.navigate(sessionId, request);
    }

    @PostMapping("/{sessionId}/items/{itemId}/skip")
    ReviewSessionResponse skip(@PathVariable long sessionId, @PathVariable long itemId) {
        return service.skip(sessionId, itemId);
    }

    @PostMapping("/{sessionId}/items/{itemId}/archive")
    ReviewSessionResponse archiveItem(@PathVariable long sessionId, @PathVariable long itemId) {
        return service.archiveItem(sessionId, itemId);
    }

    @PostMapping("/{sessionId}/finish")
    ReviewSessionResponse finish(@PathVariable long sessionId) {
        return service.finish(sessionId);
    }

    @PostMapping("/{sessionId}/cancel")
    ReviewSessionResponse cancel(@PathVariable long sessionId) {
        return service.cancel(sessionId);
    }

    @GetMapping("/{sessionId}/summary")
    LearnSessionSummaryResponse summary(@PathVariable long sessionId) {
        return service.summary(sessionId);
    }
}
