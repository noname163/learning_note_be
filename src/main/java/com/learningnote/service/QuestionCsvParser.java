package com.learningnote.service;

import com.learningnote.api.dto.QuestionImportItemDto;
import com.learningnote.domain.ChoiceMode;
import com.learningnote.domain.QuestionDifficulty;
import com.learningnote.domain.QuestionType;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Component
public class QuestionCsvParser {
    private static final List<String> HEADERS = List.of(
            "questionType", "choiceMode", "difficulty", "questionText", "options", "correctAnswers", "explanation",
            "sampleAnswer", "gradingCriteria", "keyPoints", "commonMistakes", "relatedTopics", "interviewTips",
            "frontText", "backText", "hint", "tags"
    );
    private static final List<String> LEGACY_HEADERS = List.of(
            "questionType", "difficulty", "questionText", "options", "correctAnswer", "explanation",
            "sampleAnswer", "gradingCriteria", "keyPoints", "commonMistakes", "relatedTopics", "interviewTips",
            "frontText", "backText", "hint", "tags"
    );

    public List<QuestionImportItemDto> parse(InputStream inputStream) {
        String content;
        try {
            content = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new IllegalArgumentException("Cannot read CSV file");
        }
        content = stripBom(content);
        List<List<String>> rows = parseRows(content);
        if (rows.isEmpty()) return List.of();
        List<String> header = rows.get(0).stream().map(String::trim).toList();
        if (!header.equals(HEADERS) && !header.equals(LEGACY_HEADERS)) {
            throw new IllegalArgumentException("CSV header does not match the question import template");
        }
        List<String> headers = header.equals(HEADERS) ? HEADERS : LEGACY_HEADERS;
        List<QuestionImportItemDto> items = new ArrayList<>();
        for (int i = 1; i < rows.size(); i++) {
            List<String> row = rows.get(i);
            if (row.stream().allMatch(value -> value == null || value.isBlank())) continue;
            Map<String, String> values = new HashMap<>();
            for (int j = 0; j < headers.size(); j++) {
                values.put(headers.get(j), j < row.size() ? row.get(j) : "");
            }
            items.add(new QuestionImportItemDto(
                    i + 1,
                    null,
                    enumValue(QuestionType.class, values.get("questionType")),
                    enumValue(QuestionDifficulty.class, values.get("difficulty")),
                    blankToNull(values.get("questionText")),
                    split(values.get("options")),
                    enumValue(ChoiceMode.class, values.get("choiceMode")) == null ? ChoiceMode.SINGLE : enumValue(ChoiceMode.class, values.get("choiceMode")),
                    blankToNull(values.get("correctAnswer")),
                    split(values.get("correctAnswers")).isEmpty() ? split(values.get("correctAnswer")) : split(values.get("correctAnswers")),
                    blankToNull(values.get("explanation")),
                    blankToNull(values.get("sampleAnswer")),
                    split(values.get("gradingCriteria")),
                    split(values.get("keyPoints")),
                    split(values.get("commonMistakes")),
                    split(values.get("relatedTopics")),
                    split(values.get("interviewTips")),
                    blankToNull(values.get("frontText")),
                    blankToNull(values.get("backText")),
                    blankToNull(values.get("hint")),
                    split(values.get("tags")),
                    List.of()
            ));
        }
        return items;
    }

    private List<List<String>> parseRows(String content) {
        List<List<String>> rows = new ArrayList<>();
        List<String> row = new ArrayList<>();
        StringBuilder field = new StringBuilder();
        boolean quoted = false;
        for (int i = 0; i < content.length(); i++) {
            char c = content.charAt(i);
            if (quoted) {
                if (c == '"') {
                    if (i + 1 < content.length() && content.charAt(i + 1) == '"') {
                        field.append('"');
                        i++;
                    } else {
                        quoted = false;
                    }
                } else {
                    field.append(c);
                }
            } else if (c == '"') {
                quoted = true;
            } else if (c == ',') {
                row.add(field.toString());
                field.setLength(0);
            } else if (c == '\n') {
                row.add(field.toString());
                field.setLength(0);
                rows.add(row);
                row = new ArrayList<>();
            } else if (c != '\r') {
                field.append(c);
            }
        }
        row.add(field.toString());
        if (!(row.size() == 1 && row.get(0).isBlank())) rows.add(row);
        return rows;
    }

    private <T extends Enum<T>> T enumValue(Class<T> type, String value) {
        String trimmed = blankToNull(value);
        if (trimmed == null) return null;
        try {
            return Enum.valueOf(type, trimmed);
        } catch (IllegalArgumentException e) {
            return null;
        }
    }

    private List<String> split(String value) {
        String trimmed = blankToNull(value);
        if (trimmed == null) return List.of();
        return java.util.Arrays.stream(trimmed.split("\\|"))
                .map(String::trim)
                .filter(part -> !part.isEmpty())
                .toList();
    }

    private String blankToNull(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        return value.trim();
    }

    private String stripBom(String content) {
        if (content != null && !content.isEmpty() && content.charAt(0) == '\uFEFF') {
            return content.substring(1);
        }
        return content;
    }
}
