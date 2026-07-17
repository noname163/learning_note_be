package com.learningnote.api;

import com.learningnote.api.dto.TopicRequest;
import com.learningnote.api.dto.TopicResponse;
import com.learningnote.api.dto.PageResponse;
import com.learningnote.api.dto.QuestionImportConfirmRequest;
import com.learningnote.api.dto.QuestionImportPreviewResponse;
import com.learningnote.api.dto.QuestionRequest;
import com.learningnote.api.dto.QuestionResponse;
import com.learningnote.domain.TopicPriority;
import com.learningnote.domain.TopicStatus;
import com.learningnote.service.QuestionImportService;
import com.learningnote.service.TopicService;
import com.learningnote.service.QuestionService;
import com.learningnote.service.QuestionTemplateService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/topics")
public class TopicController {
    private final TopicService service;
    private final QuestionService questionService;
    private final QuestionImportService importService;
    private final QuestionTemplateService templateService;

    public TopicController(TopicService service, QuestionService questionService,
                           QuestionImportService importService, QuestionTemplateService templateService) {
        this.service = service;
        this.questionService = questionService;
        this.importService = importService;
        this.templateService = templateService;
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

    @GetMapping("/{id}/questions/import/template")
    ResponseEntity<String> questionTemplate(@PathVariable long id, @RequestParam(defaultValue = "csv") String format) {
        if ("json".equalsIgnoreCase(format)) {
            return ResponseEntity.ok()
                    .contentType(MediaType.APPLICATION_JSON)
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"questions-template.json\"")
                    .body(templateService.jsonTemplate());
        }
        if ("csv".equalsIgnoreCase(format)) {
            return ResponseEntity.ok()
                    .contentType(MediaType.parseMediaType("text/csv; charset=UTF-8"))
                    .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"questions-template.csv\"")
                    .body(templateService.csvTemplate());
        }
        throw new IllegalArgumentException("Template format must be csv or json");
    }

    @PostMapping(value = "/{id}/questions/import/preview", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    QuestionImportPreviewResponse previewQuestionsImport(@PathVariable long id, @RequestParam MultipartFile file) {
        return importService.previewForTopic(id, file);
    }

    @PostMapping("/{id}/questions/import/confirm")
    java.util.List<QuestionResponse> confirmQuestionsImport(@PathVariable long id,
                                                            @Valid @RequestBody QuestionImportConfirmRequest request) {
        return importService.confirmForTopic(id, request);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    TopicResponse create(@Valid @RequestBody TopicRequest request) {
        return service.create(request);
    }

    @PostMapping("/{id}/create-template")
    @ResponseStatus(HttpStatus.CREATED)
    com.learningnote.api.dto.TemplateResponse createTemplate(@PathVariable long id, @Valid @RequestBody com.learningnote.api.dto.CreateTemplateFromExistingRequest request) {
        return service.createTemplate(id, request);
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
