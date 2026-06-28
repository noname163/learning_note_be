package com.learningnote.service;

import com.learningnote.api.ResourceNotFoundException;
import com.learningnote.api.dto.QuestionRequest;
import com.learningnote.api.dto.QuestionResponse;
import com.learningnote.api.dto.QuestionReviewRequest;
import com.learningnote.domain.Note;
import com.learningnote.domain.Question;
import com.learningnote.domain.User;
import com.learningnote.repository.NoteRepository;
import com.learningnote.repository.QuestionRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@Transactional
public class QuestionService {
    private final CurrentUserService currentUser;
    private final NoteRepository notes;
    private final QuestionRepository questions;

    public QuestionService(CurrentUserService currentUser, NoteRepository notes, QuestionRepository questions) {
        this.currentUser = currentUser;
        this.notes = notes;
        this.questions = questions;
    }

    public List<QuestionResponse> list(Long noteId) {
        User user = currentUser.user();
        if (noteId != null) note(noteId, user);
        return questions.findActive(user, noteId).stream().map(QuestionResponse::from).toList();
    }

    public List<QuestionResponse> reviewToday() {
        User user = currentUser.user();
        return questions.findDueForReview(user, LocalDate.now()).stream().map(QuestionResponse::from).toList();
    }

    public QuestionResponse get(long id) {
        return QuestionResponse.from(question(id));
    }

    public QuestionResponse create(QuestionRequest request) {
        User user = currentUser.user();
        Note note = note(request.noteId(), user);
        Question question = new Question(user, note, request.questionText().trim(), request.answer().trim());
        question.update(request.questionText().trim(), request.answer().trim(), trimToNull(request.hint()), request.difficulty(), request.nextReviewDate());
        return QuestionResponse.from(questions.save(question));
    }

    public QuestionResponse update(long id, QuestionRequest request) {
        User user = currentUser.user();
        Note note = note(request.noteId(), user);
        Question question = question(id);
        if (!question.getNote().getId().equals(note.getId())) {
            throw new ResourceNotFoundException("Question not found");
        }
        question.update(request.questionText().trim(), request.answer().trim(), trimToNull(request.hint()), request.difficulty(), request.nextReviewDate());
        return QuestionResponse.from(question);
    }

    public QuestionResponse review(long id, QuestionReviewRequest request) {
        Question question = question(id);
        question.review(request.rating());
        return QuestionResponse.from(question);
    }

    public void delete(long id) {
        question(id).delete();
    }

    private Question question(long id) {
        return questions.findByIdAndUserAndDeletedFalse(id, currentUser.user())
                .orElseThrow(() -> new ResourceNotFoundException("Question not found"));
    }

    private Note note(long noteId, User user) {
        return notes.findByIdAndUserAndDeletedFalse(noteId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Note not found"));
    }

    private String trimToNull(String value) {
        if (value == null || value.trim().isEmpty()) return null;
        return value.trim();
    }
}
