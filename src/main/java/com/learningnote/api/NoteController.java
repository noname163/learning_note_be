package com.learningnote.api;

import com.learningnote.api.dto.NoteRequest;
import com.learningnote.api.dto.NoteResponse;
import com.learningnote.api.dto.NoteTagRequest;
import com.learningnote.domain.NoteDifficulty;
import com.learningnote.service.NoteService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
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
            @RequestParam(required = false) String q,
            @RequestParam(required = false) Long topicId,
            @RequestParam(required = false) Long tagId,
            @RequestParam(required = false) NoteDifficulty difficulty,
            @PageableDefault(size = 10, sort = "updatedAt", direction = Sort.Direction.DESC) Pageable pageable
    ) {
        return service.search(q, topicId, tagId, difficulty, pageable);
    }

    @GetMapping("/{id}")
    NoteResponse get(@PathVariable long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    NoteResponse create(@Valid @RequestBody NoteRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    NoteResponse update(@PathVariable long id, @Valid @RequestBody NoteRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) {
        service.delete(id);
    }

    @PostMapping("/{id}/tags")
    NoteResponse addTags(@PathVariable long id, @RequestBody NoteTagRequest request) {
        return service.addTags(id, request);
    }

    @DeleteMapping("/{id}/tags/{tagId}")
    NoteResponse removeTag(@PathVariable long id, @PathVariable long tagId) {
        return service.removeTag(id, tagId);
    }
}
