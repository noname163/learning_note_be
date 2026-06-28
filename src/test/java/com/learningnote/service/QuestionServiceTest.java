package com.learningnote.service;

import com.learningnote.api.ResourceNotFoundException;
import com.learningnote.api.dto.QuestionRequest;
import com.learningnote.domain.*;
import com.learningnote.repository.NoteRepository;
import com.learningnote.repository.QuestionReviewLogRepository;
import com.learningnote.repository.QuestionRepository;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class QuestionServiceTest {
    @Mock CurrentUserService currentUser;
    @Mock NoteRepository notes;
    @Mock QuestionRepository questions;
    @Mock QuestionReviewLogRepository reviewLogs;
    @Mock ObjectMapper objectMapper;
    @InjectMocks QuestionService service;

    private final User user = new User("me@example.com", "hash", "Me");

    @Test
    void createRequiresOwnedNote() {
        when(currentUser.user()).thenReturn(user);
        when(notes.findByIdAndUserAndDeletedFalse(12L, user)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.create(new QuestionRequest(12L, QuestionType.FLASHCARD, null, null, null,
                null, null, null, null, "Q", "A", null, QuestionDifficulty.MEDIUM, null)))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Note not found");

        verify(notes).findByIdAndUserAndDeletedFalse(12L, user);
    }

    @Test
    void deleteScopesQuestionToCurrentUser() {
        var topic = new LearningTopic(user, "Spring");
        var note = new Note(user, topic, "Security");
        var question = new Question(user, note, "Q", "A");
        when(currentUser.user()).thenReturn(user);
        when(questions.findByIdAndUserAndDeletedFalse(7L, user)).thenReturn(Optional.of(question));

        service.delete(7L);

        verify(questions).findByIdAndUserAndDeletedFalse(7L, user);
    }
}
