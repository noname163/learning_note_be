package com.learningnote.api.dto;

import java.util.List;
import java.util.Map;

public record DashboardSummaryResponse(
        long totalTopics,
        long totalNotes,
        long totalQuestionsDueToday,
        long totalActiveQuestions,
        long totalArchivedQuestions,
        long totalMultipleChoiceQuestions,
        long totalEssayQuestions,
        long totalFlashcards,
        Integer reviewAccuracy,
        long totalSkills,
        long completedSkills,
        long studyMinutesToday,
        long studyMinutesThisWeek,
        long reviewSessionsThisWeek,
        long testsCompletedThisWeek,
        Integer averageTestScore,
        String bestTestTopic,
        String weakestTestTopic,
        Map<String, Long> topicsByStatus,
        Map<String, Long> notesByDifficulty,
        Map<String, Long> questionsByType,
        Map<String, Long> questionsByTopic,
        Long continueSessionId,
        List<SkillCategorySummary> skillsByCategory,
        List<NoteResponse> recentNotes,
        List<QuestionResponse> questionsDueToday,
        List<QuestionResponse> hardestQuestions,
        List<TestResponse> recentTestResults
) {
}
