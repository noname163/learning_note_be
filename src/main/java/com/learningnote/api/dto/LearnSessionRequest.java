package com.learningnote.api.dto;

import com.learningnote.domain.LearnMode;
import com.learningnote.domain.PracticeOrder;
import com.learningnote.domain.QuestionDifficulty;
import com.learningnote.domain.QuestionType;

import java.util.List;

public record LearnSessionRequest(
        LearnMode mode,
        Long topicId,
        Long referenceNoteId,
        QuestionType questionType,
        QuestionDifficulty difficulty,
        Integer numberOfQuestions,
        PracticeOrder order,
        Boolean applySpacedRepetition,
        List<Long> questionIds
) {}
