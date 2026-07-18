package com.learningnote.service;

import com.learningnote.api.ResourceNotFoundException;
import com.learningnote.api.dto.QuestionImportConfirmRequest;
import com.learningnote.api.dto.QuestionImportItemDto;
import com.learningnote.api.dto.QuestionImportPreviewResponse;
import com.learningnote.api.dto.QuestionRequest;
import com.learningnote.api.dto.QuestionResponse;
import com.learningnote.domain.LearningTopic;
import com.learningnote.domain.Note;
import com.learningnote.domain.User;
import com.learningnote.repository.NoteRepository;
import com.learningnote.repository.TopicRepository;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;

@Service
public class QuestionImportService {
    private static final long MAX_FILE_SIZE = 2L * 1024 * 1024;
    private static final int MAX_QUESTIONS = 500;

    private final CurrentUserService currentUser;
    private final TopicRepository topics;
    private final NoteRepository notes;
    private final QuestionCsvParser csvParser;
    private final QuestionJsonParser jsonParser;
    private final QuestionImportValidator validator;
    private final QuestionService questionService;

    public QuestionImportService(CurrentUserService currentUser, TopicRepository topics, NoteRepository notes,
                                 QuestionCsvParser csvParser, QuestionJsonParser jsonParser,
                                 QuestionImportValidator validator, QuestionService questionService) {
        this.currentUser = currentUser;
        this.topics = topics;
        this.notes = notes;
        this.csvParser = csvParser;
        this.jsonParser = jsonParser;
        this.validator = validator;
        this.questionService = questionService;
    }

    public QuestionImportPreviewResponse preview(MultipartFile file, Long topicId, Long referenceNoteId) {
        validateScope(topicId, referenceNoteId);
        List<QuestionImportItemDto> parsed = parse(file);
        return QuestionImportPreviewResponse.from(parsed.stream().map(validator::validate).toList());
    }

    public QuestionImportPreviewResponse previewForTopic(long topicId, MultipartFile file) {
        return preview(file, topicId, null);
    }

    public QuestionImportPreviewResponse previewForNote(long noteId, MultipartFile file) {
        Note note = note(noteId, currentUser.user());
        return preview(file, note.getTopic().getId(), note.getId());
    }

    public List<QuestionResponse> confirm(QuestionImportConfirmRequest request) {
        Scope scope = validateScope(request.topicId(), request.referenceNoteId());
        return importItems(scope, request.items());
    }

    public List<QuestionResponse> confirmForTopic(long topicId, QuestionImportConfirmRequest request) {
        Scope scope = validateScope(topicId, null);
        return importItems(scope, request.items());
    }

    public List<QuestionResponse> confirmForNote(long noteId, QuestionImportConfirmRequest request) {
        Note note = note(noteId, currentUser.user());
        Scope scope = validateScope(note.getTopic().getId(), note.getId());
        return importItems(scope, request.items());
    }

    private List<QuestionResponse> importItems(Scope scope, List<QuestionImportItemDto> items) {
        if (items == null || items.isEmpty()) throw new IllegalArgumentException("Items are required");
        if (items.size() > MAX_QUESTIONS) throw new IllegalArgumentException("Import can contain at most 500 questions");
        List<QuestionImportItemDto> validated = items.stream().map(validator::validate).toList();
        List<String> errors = validated.stream()
                .filter(item -> !Boolean.TRUE.equals(item.valid()))
                .flatMap(item -> item.errors().stream().map(error -> "Row " + item.rowNumber() + ": " + error))
                .toList();
        if (!errors.isEmpty()) throw new IllegalArgumentException(String.join("; ", errors));
        return validated.stream()
                .map(item -> questionService.create(toRequest(scope, item)))
                .toList();
    }

    private QuestionRequest toRequest(Scope scope, QuestionImportItemDto item) {
        return new QuestionRequest(
                scope.topic().getId(),
                scope.referenceNote() == null ? null : scope.referenceNote().getId(),
                scope.referenceNote() == null ? null : scope.referenceNote().getId(),
                item.questionType(),
                item.questionText(),
                null,
                item.options(),
                item.choiceMode(),
                item.correctAnswer(),
                item.correctAnswers(),
                item.sampleAnswer(),
                item.explanation(),
                item.gradingCriteria(),
                item.keyPoints(),
                item.commonMistakes(),
                item.relatedTopics(),
                item.interviewTips(),
                item.frontText(),
                item.backText(),
                item.hint(),
                item.difficulty(),
                null
        );
    }

    private List<QuestionImportItemDto> parse(MultipartFile file) {
        if (file == null || file.isEmpty()) throw new IllegalArgumentException("File is required");
        if (file.getSize() > MAX_FILE_SIZE) throw new IllegalArgumentException("File size must be 2MB or less");
        String name = file.getOriginalFilename() == null ? "" : file.getOriginalFilename().toLowerCase();
        try {
            List<QuestionImportItemDto> items;
            if (name.endsWith(".csv")) items = csvParser.parse(file.getInputStream());
            else if (name.endsWith(".json")) items = jsonParser.parse(file.getInputStream());
            else throw new IllegalArgumentException("Only .csv and .json files are supported");
            if (items.size() > MAX_QUESTIONS) throw new IllegalArgumentException("Import can contain at most 500 questions");
            return items;
        } catch (IOException e) {
            throw new IllegalArgumentException("Cannot read import file");
        }
    }

    private Scope validateScope(Long topicId, Long referenceNoteId) {
        if (topicId == null) throw new IllegalArgumentException("Topic is required");
        User user = currentUser.user();
        LearningTopic topic = topic(topicId, user);
        Note referenceNote = referenceNoteId == null ? null : note(referenceNoteId, user);
        if (referenceNote != null && !referenceNote.getTopic().getId().equals(topic.getId())) {
            throw new IllegalArgumentException("Reference note must belong to the selected topic");
        }
        return new Scope(topic, referenceNote);
    }

    private LearningTopic topic(long topicId, User user) {
        return topics.findByIdAndUserAndDeletedFalse(topicId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Topic not found"));
    }

    private Note note(long noteId, User user) {
        return notes.findByIdAndUserAndDeletedFalse(noteId, user)
                .orElseThrow(() -> new ResourceNotFoundException("Note not found"));
    }

    private record Scope(LearningTopic topic, Note referenceNote) {}
}
