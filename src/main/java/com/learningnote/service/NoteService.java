package com.learningnote.service;

import com.learningnote.api.ResourceNotFoundException;
import com.learningnote.api.dto.NoteRequest;
import com.learningnote.api.dto.NoteResponse;
import com.learningnote.domain.LearningTopic;
import com.learningnote.domain.Note;
import com.learningnote.domain.NoteDifficulty;
import com.learningnote.domain.User;
import com.learningnote.repository.NoteRepository;
import com.learningnote.repository.TopicRepository;
import com.learningnote.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class NoteService {
    private final UserRepository users;
    private final TopicRepository topics;
    private final NoteRepository notes;

    public NoteService(UserRepository users, TopicRepository topics, NoteRepository notes) {
        this.users = users;
        this.topics = topics;
        this.notes = notes;
    }

    public Page<NoteResponse> search(long userId, String q, Long topicId, NoteDifficulty difficulty, Pageable pageable) {
        return notes.search(user(userId), blankToNull(q), topicId, difficulty, pageable).map(NoteResponse::from);
    }

    public NoteResponse get(long userId, long noteId) {
        return NoteResponse.from(note(userId, noteId));
    }

    public NoteResponse create(long userId, NoteRequest request) {
        User user = user(userId);
        LearningTopic topic = topic(userId, request.topicId());
        Note note = new Note(user, topic, request.title().trim());
        note.update(topic, request.title().trim(), request.content(), request.difficulty(), request.sourceUrl(), request.summary());
        return NoteResponse.from(notes.save(note));
    }

    public NoteResponse update(long userId, long noteId, NoteRequest request) {
        Note note = note(userId, noteId);
        note.update(topic(userId, request.topicId()), request.title().trim(), request.content(), request.difficulty(), request.sourceUrl(), request.summary());
        return NoteResponse.from(note);
    }

    public void delete(long userId, long noteId) {
        note(userId, noteId).delete();
    }

    private Note note(long userId, long noteId) {
        return notes.findByIdAndUserAndDeletedFalse(noteId, user(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Note not found"));
    }

    private LearningTopic topic(long userId, long topicId) {
        return topics.findByIdAndUserAndDeletedFalse(topicId, user(userId))
                .orElseThrow(() -> new ResourceNotFoundException("Topic not found"));
    }

    private User user(long userId) {
        return users.findById(userId).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
