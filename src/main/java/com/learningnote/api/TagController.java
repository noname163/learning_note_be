package com.learningnote.api;

import com.learningnote.api.dto.PageResponse;
import com.learningnote.api.dto.TagRequest;
import com.learningnote.api.dto.TagResponse;
import com.learningnote.service.TagService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/tags")
public class TagController {
    private final TagService service;

    public TagController(TagService service) {
        this.service = service;
    }

    @GetMapping
    PageResponse<TagResponse> search(
            @RequestParam(required = false) String q,
            @PageableDefault(size = 50, sort = "name", direction = Sort.Direction.ASC) Pageable pageable
    ) {
        return PageResponse.from(service.search(q, pageable));
    }

    @GetMapping("/{id}")
    TagResponse get(@PathVariable long id) {
        return service.get(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    TagResponse create(@Valid @RequestBody TagRequest request) {
        return service.create(request);
    }

    @PutMapping("/{id}")
    TagResponse update(@PathVariable long id, @Valid @RequestBody TagRequest request) {
        return service.update(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) {
        service.delete(id);
    }
}
