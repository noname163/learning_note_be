package com.learningnote.api;

import com.learningnote.api.dto.EditorContentConversionRequest;
import com.learningnote.api.dto.EditorContentConversionResponse;
import com.learningnote.service.EditorContentConversionService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/editor-content")
public class EditorContentController {
    private final EditorContentConversionService conversionService;

    public EditorContentController(EditorContentConversionService conversionService) {
        this.conversionService = conversionService;
    }

    @PostMapping("/convert")
    public EditorContentConversionResponse convert(@Valid @RequestBody EditorContentConversionRequest request) {
        return conversionService.convert(request.sourceType(), request.targetType(), request.content());
    }
}
