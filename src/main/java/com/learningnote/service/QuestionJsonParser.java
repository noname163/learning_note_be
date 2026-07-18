package com.learningnote.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.learningnote.api.dto.QuestionImportItemDto;
import org.springframework.stereotype.Component;

import java.io.IOException;
import java.io.InputStream;
import java.util.List;

@Component
public class QuestionJsonParser {
    private final ObjectMapper objectMapper;

    public QuestionJsonParser(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    public List<QuestionImportItemDto> parse(InputStream inputStream) {
        try {
            QuestionImportJsonRoot root = objectMapper.readValue(inputStream, QuestionImportJsonRoot.class);
            if (root.questions() == null) return List.of();
            for (int i = 0; i < root.questions().size(); i++) {
                QuestionImportItemDto item = root.questions().get(i);
                root.questions().set(i, new QuestionImportItemDto(
                        i + 1,
                        null,
                        item.questionType(),
                        item.difficulty(),
                        item.questionText(),
                        item.options() == null ? List.of() : item.options(),
                        item.choiceMode(),
                        item.correctAnswer(),
                        item.correctAnswers() == null || item.correctAnswers().isEmpty()
                                ? (item.correctAnswer() == null ? List.of() : List.of(item.correctAnswer()))
                                : item.correctAnswers(),
                        item.explanation(),
                        item.sampleAnswer(),
                        item.gradingCriteria() == null ? List.of() : item.gradingCriteria(),
                        item.keyPoints() == null ? List.of() : item.keyPoints(),
                        item.commonMistakes() == null ? List.of() : item.commonMistakes(),
                        item.relatedTopics() == null ? List.of() : item.relatedTopics(),
                        item.interviewTips() == null ? List.of() : item.interviewTips(),
                        item.frontText(),
                        item.backText(),
                        item.hint(),
                        item.tags() == null ? List.of() : item.tags(),
                        List.of()
                ));
            }
            return root.questions();
        } catch (IOException e) {
            throw new IllegalArgumentException("Cannot parse JSON file");
        }
    }

    private record QuestionImportJsonRoot(List<QuestionImportItemDto> questions) {}
}
