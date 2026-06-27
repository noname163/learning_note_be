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
    private final UserRepository users;
    private final TopicRepository topics;
    private final NoteRepository notes;
    private final QuestionRepository questions;
    private final SkillRepository skills;
    private final StudyPlanRepository plans;

    public LearningService(UserRepository users, TopicRepository topics, NoteRepository notes, QuestionRepository questions, SkillRepository skills, StudyPlanRepository plans) {
        this.users = users;
        this.topics = topics;
        this.notes = notes;
        this.questions = questions;
        this.skills = skills;
        this.plans = plans;
    }

    public User user(long id) {
        return users.findById(id).orElseThrow(() -> new IllegalArgumentException("User not found"));
    }

    public List<LearningTopic> topics(long userId) {
        return topics.findByUserAndDeletedFalseOrderByUpdatedAtDesc(user(userId));
    }

    private LearningTopic topic(long id, long userId) {
        return topics.findByIdAndUserAndDeletedFalse(id, user(userId))
                .orElseThrow(() -> new IllegalArgumentException("Topic not found"));
    }

    public List<Note> notes(long userId, String q, Long topic) {
        return notes.search(user(userId), q, topic);
    }

    public Note saveNote(long userId, long topicId, String title, String content, String diff, String url, String summary) {
        LearningTopic topic = topic(topicId, userId);
        var note = new Note(user(userId), topic, title);
        note.update(topic, title, content, diff, url, summary);
        return notes.save(note);
    }

    public Note updateNote(long userId, long id, long topicId, String title, String content, String difficulty, String url, String summary) {
        var note = notes.findByIdAndUserAndDeletedFalse(id, user(userId))
                .orElseThrow(() -> new IllegalArgumentException("Note not found"));
        note.update(topic(topicId, userId), title, content, difficulty, url, summary);
        return note;
    }

    public void deleteNote(long userId, long id) {
        notes.findByIdAndUserAndDeletedFalse(id, user(userId))
                .orElseThrow(() -> new IllegalArgumentException("Note not found"))
                .delete();
    }

    public List<Question> due(long userId) {
        return questions.findByUserAndNextReviewDateLessThanEqualOrderByDifficultyDescNextReviewDate(user(userId), LocalDate.now());
    }

    public Question saveQuestion(long userId, Long noteId, String text, String answer, String hint, String difficulty) {
        Note note = noteId == null ? null : notes.findByIdAndUserAndDeletedFalse(noteId, user(userId))
                .orElseThrow(() -> new IllegalArgumentException("Note not found"));
        return questions.save(new Question(user(userId), note, text, answer, hint, difficulty));
    }

    public LocalDate review(long userId, long id, String rating) {
        int days = switch (rating.toUpperCase()) {
            case "AGAIN" -> 0;
            case "HARD" -> 1;
            case "GOOD" -> 3;
            case "EASY" -> 7;
            default -> throw new IllegalArgumentException("rating must be Again, Hard, Good, or Easy");
        };
        var question = questions.findByIdAndUser(id, user(userId))
                .orElseThrow(() -> new IllegalArgumentException("Question not found"));
        question.review(days);
        return question.getNextReviewDate();
    }

    public List<SkillItem> skills(long userId) {
        return skills.findByUserOrderByStatusAscNameAsc(user(userId));
    }

    public SkillItem saveSkill(long userId, String name, String category, String description, String level, String status, String proofQuestion, String proofAnswer, Integer confidence) {
        var skill = new SkillItem(user(userId), name);
        skill.update(name, category, description, level, status, proofQuestion, proofAnswer, confidence);
        return skills.save(skill);
    }

    public SkillItem updateSkill(long userId, long id, String name, String category, String description, String level, String status, String proofQuestion, String proofAnswer, Integer confidence) {
        var skill = skills.findByIdAndUser(id, user(userId))
                .orElseThrow(() -> new IllegalArgumentException("Skill not found"));
        skill.update(name, category, description, level, status, proofQuestion, proofAnswer, confidence);
        return skill;
    }

    public List<StudyPlan> plans(long userId) {
        return plans.findByUserOrderByCreatedAtDesc(user(userId));
    }

    public StudyPlan savePlan(long userId, String title, LocalDate start, LocalDate end, String goal, Integer mins, String status) {
        var plan = new StudyPlan(user(userId), title);
        plan.update(start, end, goal, mins, status);
        return plans.save(plan);
    }

    public Map<String, Object> dashboard(long userId) {
        var user = user(userId);
        return Map.of(
                "topics", topics.countByUserAndDeletedFalse(user),
                "notes", notes.countByUserAndDeletedFalse(user),
                "dueReviews", questions.countByUserAndNextReviewDateLessThanEqual(user, LocalDate.now()),
                "completedSkills", skills.countByUserAndStatus(user, "DONE"),
                "recentNotes", notes.findTop5ByUserAndDeletedFalseOrderByUpdatedAtDesc(user),
                "dueQuestions", due(userId)
        );
    }
}
