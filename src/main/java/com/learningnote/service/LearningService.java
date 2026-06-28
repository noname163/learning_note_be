package com.learningnote.service;

import com.learningnote.domain.*;
import com.learningnote.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.DayOfWeek;
import java.time.LocalDate;
import java.time.temporal.TemporalAdjusters;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class LearningService {
    private final CurrentUserService currentUser;
    private final TopicRepository topics;
    private final NoteRepository notes;
    private final QuestionRepository questions;
    private final SkillRepository skills;
    private final StudyLogRepository studyLogs;

    public LearningService(CurrentUserService currentUser, TopicRepository topics, NoteRepository notes,
            QuestionRepository questions, SkillRepository skills, StudyLogRepository studyLogs) {
        this.currentUser = currentUser;
        this.topics = topics;
        this.notes = notes;
        this.questions = questions;
        this.skills = skills;
        this.studyLogs = studyLogs;
    }

    public List<LearningTopic> topics() {
        return topics.findByUserAndDeletedFalseOrderByUpdatedAtDesc(currentUser.user());
    }

    private LearningTopic topic(long id) {
        return topics.findByIdAndUserAndDeletedFalse(id, currentUser.user())
                .orElseThrow(() -> new IllegalArgumentException("Topic not found"));
    }

    public Note saveNote(long topicId, String title, String content, String diff, String url, String summary) {
        LearningTopic topic = topic(topicId);
        var note = new Note(currentUser.user(), topic, title);
        note.update(topic, title, content, NoteDifficulty.valueOf(diff), url, summary);
        return notes.save(note);
    }

    public Note updateNote(long id, long topicId, String title, String content, String difficulty, String url, String summary) {
        var note = notes.findByIdAndUserAndDeletedFalse(id, currentUser.user())
                .orElseThrow(() -> new IllegalArgumentException("Note not found"));
        note.update(topic(topicId), title, content, NoteDifficulty.valueOf(difficulty), url, summary);
        return note;
    }

    public void deleteNote(long id) {
        notes.findByIdAndUserAndDeletedFalse(id, currentUser.user())
                .orElseThrow(() -> new IllegalArgumentException("Note not found"))
                .delete();
    }

    public List<Question> due() {
        return questions.findDueForReview(currentUser.user(), LocalDate.now());
    }

    public Question saveQuestion(Long noteId, String text, String answer, String hint, String difficulty) {
        Note note = notes.findByIdAndUserAndDeletedFalse(noteId, currentUser.user())
                .orElseThrow(() -> new IllegalArgumentException("Note not found"));
        Question question = new Question(currentUser.user(), note, text, answer);
        question.update(text, answer, hint, QuestionDifficulty.valueOf(difficulty), LocalDate.now());
        return questions.save(question);
    }

    public LocalDate review(long id, String rating) {
        var question = questions.findByIdAndUserAndDeletedFalse(id, currentUser.user())
                .orElseThrow(() -> new IllegalArgumentException("Question not found"));
        question.review(ReviewRating.valueOf(rating.toUpperCase()));
        return question.getNextReviewDate();
    }

    public Map<String, Object> dashboard() {
        var user = currentUser.user();
        LocalDate today = LocalDate.now();
        LocalDate weekStart = today.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));
        return Map.of(
                "topics", topics.countByUserAndDeletedFalse(user),
                "notes", notes.countByUserAndDeletedFalse(user),
                "dueReviews", questions.countByUserAndDeletedFalseAndReviewStatusAndNextReviewDateLessThanEqual(user, QuestionReviewStatus.ACTIVE, today),
                "completedSkills", skills.countByUserAndDeletedFalseAndStatus(user, SkillStatus.DONE),
                "todayStudyMinutes", studyLogs.sumMinutes(user, today, today),
                "weekStudyMinutes", studyLogs.sumMinutes(user, weekStart, today),
                "recentNotes", notes.findTop5ByUserAndDeletedFalseOrderByUpdatedAtDesc(user),
                "dueQuestions", due()
        );
    }
}
