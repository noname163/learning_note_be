package com.learningnote.api.dto;

import com.learningnote.domain.QuestionDifficulty;
import com.learningnote.domain.QuestionType;
import com.learningnote.domain.TestMode;

import java.util.List;

public record TestCreateRequest(
        Long topicId,
        String title,
        TestMode testMode,
        List<QuestionType> questionTypes,
        List<QuestionDifficulty> difficulties,
        Integer numberOfQuestions,
        Integer timeLimitMinutes,
        Boolean randomOrder,
        Boolean allowHint
) {
}
