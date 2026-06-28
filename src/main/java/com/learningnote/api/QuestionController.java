package com.learningnote.api;

import com.learningnote.api.dto.QuestionRequest;
import com.learningnote.api.dto.QuestionResponse;
import com.learningnote.api.dto.QuestionReviewRequest;
import com.learningnote.api.dto.QuestionImportConfirmRequest;
import com.learningnote.api.dto.QuestionImportPreviewResponse;
import com.learningnote.domain.QuestionDifficulty;
import com.learningnote.domain.QuestionReviewStatus;
import com.learningnote.domain.QuestionSourceType;
import com.learningnote.domain.QuestionType;
import com.learningnote.service.QuestionImportService;
import com.learningnote.service.QuestionService;
import com.learningnote.service.QuestionTemplateService;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/questions")
public class QuestionController {
    private final QuestionService service;
    private final QuestionImportService importService;
    private final QuestionTemplateService templateService;

    public QuestionController(QuestionService service, QuestionImportService importService, QuestionTemplateService templateService) {
        this.service = service;
        this.importService = importService;
        this.templateService = templateService;
    }

    @GetMapping
    List<QuestionResponse> list(@RequestParam(required = false) String keyword,
                                @RequestParam(required = false) String q,
                                @RequestParam(required = false) Long topicId,
                                @RequestParam(required = false) Long noteId,
                                @RequestParam(required = false) Long referenceNoteId,
                                @RequestParam(required = false) QuestionType questionType,
                                @RequestParam(required = false) QuestionDifficulty difficulty,
                                @RequestParam(required = false) QuestionReviewStatus reviewStatus,
                                @RequestParam(required = false) QuestionSourceType sourceType) {
        if (noteId != null && referenceNoteId == null) referenceNoteId = noteId;
        return service.search(keyword == null ? q : keyword, topicId, referenceNoteId,
                questionType, difficulty, reviewStatus, sourceType);
    }

    @GetMapping("/review-today")
    List<QuestionResponse> reviewToday() {
        return service.reviewToday();
    }

    @GetMapping("/import/template")
    ResponseEntity<String> template(@RequestParam(defaultValue = "csv") String format) {
        return templateResponse(format);
    }

    @PostMapping(value = "/import/preview", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    QuestionImportPreviewResponse previewImport(@RequestParam MultipartFile file,
                                                @RequestParam(required = false) Long topicId,
                                                @RequestParam(required = false) Long referenceNoteId) {
        return importService.preview(file, topicId, referenceNoteId);
    }

    @PostMapping("/import/confirm")
    List<QuestionResponse> confirmImport(@Valid @RequestBody QuestionImportConfirmRequest request) {
        return importService.confirm(request);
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

    @PatchMapping("/{id}/archive")
    QuestionResponse archive(@PathVariable long id) {
        return service.archive(id);
    }

    @PatchMapping("/{id}/restore")
    QuestionResponse restore(@PathVariable long id) {
        return service.restore(id);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long id) {
        service.delete(id);
    }

    private ResponseEntity<String> templateResponse(String format) {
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
}
