package com.learningnote.service;

import com.learningnote.domain.*;
import com.learningnote.repository.*;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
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
    private final StudyPlanRepository plans;

    public LearningService(CurrentUserService currentUser, TopicRepository topics, NoteRepository notes, QuestionRepository questions, SkillRepository skills, StudyPlanRepository plans) {
        this.currentUser = currentUser;
        this.topics = topics;
        this.notes = notes;
        this.questions = questions;
        this.skills = skills;
        this.plans = plans;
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
        return questions.findByUserAndNextReviewDateLessThanEqualOrderByDifficultyDescNextReviewDate(currentUser.user(), LocalDate.now());
    }

    public Question saveQuestion(Long noteId, String text, String answer, String hint, String difficulty) {
        Note note = noteId == null ? null : notes.findByIdAndUserAndDeletedFalse(noteId, currentUser.user())
                .orElseThrow(() -> new IllegalArgumentException("Note not found"));
        return questions.save(new Question(currentUser.user(), note, text, answer, hint, difficulty));
    }

    public LocalDate review(long id, String rating) {
        int days = switch (rating.toUpperCase()) {
            case "AGAIN" -> 0;
            case "HARD" -> 1;
            case "GOOD" -> 3;
            case "EASY" -> 7;
            default -> throw new IllegalArgumentException("rating must be Again, Hard, Good, or Easy");
        };
        var question = questions.findByIdAndUser(id, currentUser.user())
                .orElseThrow(() -> new IllegalArgumentException("Question not found"));
        question.review(days);
        return question.getNextReviewDate();
    }

    public List<SkillItem> skills() {
        return skills.findByUserOrderByStatusAscNameAsc(currentUser.user());
    }

    public SkillItem saveSkill(String name, String category, String description, String level, String status, String proofQuestion, String proofAnswer, Integer confidence) {
        var skill = new SkillItem(currentUser.user(), name);
        skill.update(name, category, description, level, status, proofQuestion, proofAnswer, confidence);
        return skills.save(skill);
    }

    public SkillItem updateSkill(long id, String name, String category, String description, String level, String status, String proofQuestion, String proofAnswer, Integer confidence) {
        var skill = skills.findByIdAndUser(id, currentUser.user())
                .orElseThrow(() -> new IllegalArgumentException("Skill not found"));
        skill.update(name, category, description, level, status, proofQuestion, proofAnswer, confidence);
        return skill;
    }

    public List<StudyPlan> plans() {
        return plans.findByUserOrderByCreatedAtDesc(currentUser.user());
    }

    public StudyPlan savePlan(String title, LocalDate start, LocalDate end, String goal, Integer mins, String status) {
        var plan = new StudyPlan(currentUser.user(), title);
        plan.update(start, end, goal, mins, status);
        return plans.save(plan);
    }

    public Map<String, Object> dashboard() {
        var user = currentUser.user();
        return Map.of(
                "topics", topics.countByUserAndDeletedFalse(user),
                "notes", notes.countByUserAndDeletedFalse(user),
                "dueReviews", questions.countByUserAndNextReviewDateLessThanEqual(user, LocalDate.now()),
                "completedSkills", skills.countByUserAndStatus(user, "DONE"),
                "recentNotes", notes.findTop5ByUserAndDeletedFalseOrderByUpdatedAtDesc(user),
                "dueQuestions", due()
        );
    }
}
