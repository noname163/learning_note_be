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
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class NoteService {
    private final CurrentUserService currentUser;
    private final TopicRepository topics;
    private final NoteRepository notes;

    public NoteService(CurrentUserService currentUser, TopicRepository topics, NoteRepository notes) {
        this.currentUser = currentUser;
        this.topics = topics;
        this.notes = notes;
    }

    public Page<NoteResponse> search(String q, Long topicId, NoteDifficulty difficulty, Pageable pageable) {
        return notes.search(currentUser.user(), q, topicId, difficulty, pageable).map(NoteResponse::from);
    }

    public NoteResponse get(long noteId) {
        return NoteResponse.from(note(noteId));
    }

    public NoteResponse create(NoteRequest request) {
        User user = currentUser.user();
        LearningTopic topic = topic(request.topicId());
        Note note = new Note(user, topic, request.title().trim());
        note.update(topic, request.title().trim(), request.content(), request.difficulty(), request.sourceUrl(), request.summary());
        return NoteResponse.from(notes.save(note));
    }

    public NoteResponse update(long noteId, NoteRequest request) {
        Note note = note(noteId);
        note.update(topic(request.topicId()), request.title().trim(), request.content(), request.difficulty(), request.sourceUrl(), request.summary());
        return NoteResponse.from(note);
    }

    public void delete(long noteId) {
        note(noteId).delete();
    }

    private Note note(long noteId) {
        return notes.findByIdAndUserAndDeletedFalse(noteId, currentUser.user())
                .orElseThrow(() -> new ResourceNotFoundException("Note not found"));
    }

    private LearningTopic topic(long topicId) {
        return topics.findByIdAndUserAndDeletedFalse(topicId, currentUser.user())
                .orElseThrow(() -> new ResourceNotFoundException("Topic not found"));
    }
}
