package com.learningnote.service;

import com.learningnote.api.ResourceNotFoundException;
import com.learningnote.api.dto.NoteRequest;
import com.learningnote.api.dto.NoteResponse;
import com.learningnote.api.dto.NoteTagRequest;
import com.learningnote.domain.LearningTopic;
import com.learningnote.domain.Note;
import com.learningnote.domain.NoteDifficulty;
import com.learningnote.domain.Tag;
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
    private final TagService tagService;

    public NoteService(CurrentUserService currentUser, TopicRepository topics, NoteRepository notes, TagService tagService) {
        this.currentUser = currentUser;
        this.topics = topics;
        this.notes = notes;
        this.tagService = tagService;
    }

    public Page<NoteResponse> search(String q, Long topicId, Long tagId, NoteDifficulty difficulty, Pageable pageable) {
        return notes.search(currentUser.user(), q, topicId, tagId, difficulty, pageable).map(NoteResponse::from);
    }

    public NoteResponse get(long noteId) {
        return NoteResponse.from(note(noteId));
    }

    public NoteResponse create(NoteRequest request) {
        User user = currentUser.user();
        LearningTopic topic = topic(request.topicId());
        Note note = new Note(user, topic, request.title().trim());
        note.update(topic, request.title().trim(), request.content(), request.difficulty(), request.sourceUrl(), request.summary());
        note.setTags(tagService.findOrCreateAll(user, request.tags()));
        return NoteResponse.from(notes.save(note));
    }

    public NoteResponse update(long noteId, NoteRequest request) {
        Note note = note(noteId);
        note.update(topic(request.topicId()), request.title().trim(), request.content(), request.difficulty(), request.sourceUrl(), request.summary());
        note.setTags(tagService.findOrCreateAll(currentUser.user(), request.tags()));
        return NoteResponse.from(note);
    }

    public NoteResponse addTags(long noteId, NoteTagRequest request) {
        Note note = note(noteId);
        note.addTags(tagService.findOrCreateAll(currentUser.user(), request.tags()));
        return NoteResponse.from(note);
    }

    public NoteResponse removeTag(long noteId, long tagId) {
        Note note = note(noteId);
        Tag tag = tagService.tag(tagId);
        note.removeTag(tag);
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
