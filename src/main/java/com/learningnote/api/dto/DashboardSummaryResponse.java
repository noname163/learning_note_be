package com.learningnote.api.dto;

import java.util.List;
import java.util.Map;

public record DashboardSummaryResponse(
        long totalTopics,
        long totalNotes,
        long totalQuestionsDueToday,
        long totalMultipleChoiceQuestions,
        long totalEssayQuestions,
        long totalFlashcards,
        Integer reviewAccuracy,
        long totalSkills,
        long completedSkills,
        long studyMinutesToday,
        long studyMinutesThisWeek,
        Map<String, Long> topicsByStatus,
        Map<String, Long> notesByDifficulty,
        List<SkillCategorySummary> skillsByCategory,
        List<NoteResponse> recentNotes,
        List<QuestionResponse> questionsDueToday,
        List<QuestionResponse> hardestQuestions
) {
}
