package com.learningnote.service;

import com.learningnote.domain.QuestionDifficulty;
import com.learningnote.domain.QuestionType;
import org.junit.jupiter.api.Test;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;

import static org.assertj.core.api.Assertions.assertThat;

class QuestionCsvParserTest {
    private final QuestionCsvParser parser = new QuestionCsvParser();

    @Test
    void parsesCsvWithUtf8Bom() {
        String csv = "\uFEFFquestionType,difficulty,questionText,options,correctAnswer,explanation,sampleAnswer,gradingCriteria,keyPoints,commonMistakes,relatedTopics,interviewTips,frontText,backText,hint,tags\n"
                + "MULTIPLE_CHOICE,EASY,What is equals()?,Reference equality|Logical equality,Logical equality,,,,,,,,,,java|equals\n";

        var items = parser.parse(new ByteArrayInputStream(csv.getBytes(StandardCharsets.UTF_8)));

        assertThat(items).hasSize(1);
        assertThat(items.get(0).questionType()).isEqualTo(QuestionType.MULTIPLE_CHOICE);
        assertThat(items.get(0).difficulty()).isEqualTo(QuestionDifficulty.EASY);
    }
}
