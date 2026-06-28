package com.learningnote.api;

import com.learningnote.api.dto.NoteRequest;
import com.learningnote.api.dto.NoteResponse;
import com.learningnote.domain.NoteDifficulty;
import com.learningnote.service.NoteService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/notes")
public class NoteController {
    private final NoteService service;

    public NoteController(NoteService service) {
        this.service = service;
    }

    @GetMapping
    Page<NoteResponse> search(
            Authentication authentication,
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long topicId,
            @RequestParam(required = false) NoteDifficulty difficulty,
            @PageableDefault(size = 10, sort = "updatedAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return service.search(uid(authentication), q, topicId, difficulty, pageable);
    }

    @GetMapping("/{id}")
    NoteResponse get(Authentication authentication, @PathVariable long id) {
        return service.get(uid(authentication), id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    NoteResponse create(Authentication authentication, @Valid @RequestBody NoteRequest request) {
        return service.create(uid(authentication), request);
    }

    @PutMapping("/{id}")
    NoteResponse update(Authentication authentication, @PathVariable long id, @Valid @RequestBody NoteRequest request) {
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
