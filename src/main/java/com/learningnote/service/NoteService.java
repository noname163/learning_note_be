package com.learningnote.service;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.learningnote.api.ResourceNotFoundException;
import com.learningnote.api.dto.ImportResultResponse;
import com.learningnote.api.dto.MarkdownImportRequest;
import com.learningnote.api.dto.NoteExportItem;
import com.learningnote.api.dto.NoteRequest;
import com.learningnote.api.dto.NoteResponse;
import com.learningnote.api.dto.NoteTagRequest;
import com.learningnote.api.dto.NotesExportResponse;
import com.learningnote.api.dto.NotesImportRequest;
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

import java.time.OffsetDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@Transactional
public class NoteService {
    private final CurrentUserService currentUser;
    private final TopicRepository topics;
    private final NoteRepository notes;
    private final TagService tagService;
    private final ObjectMapper objectMapper;
    private final TemplateService templateService;
    private final EditorContentSanitizationService editorContentSanitizationService;

    public NoteService(CurrentUserService currentUser, TopicRepository topics, NoteRepository notes, TagService tagService, ObjectMapper objectMapper, TemplateService templateService, EditorContentSanitizationService editorContentSanitizationService) {
        this.currentUser = currentUser;
        this.topics = topics;
        this.notes = notes;
        this.tagService = tagService;
        this.objectMapper = objectMapper;
        this.templateService = templateService;
        this.editorContentSanitizationService = editorContentSanitizationService;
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
        note.update(topic, request.title().trim(),
                editorContentSanitizationService.validate(request.contentEditorType(), request.content()), request.contentEditorType(),
                request.difficulty(), request.sourceUrl(),
                editorContentSanitizationService.validate(request.summaryEditorType(), request.summary()), request.summaryEditorType());
        note.setTags(tagService.findOrCreateAll(user, request.tags()));
        return NoteResponse.from(notes.save(note));
    }

    public NoteResponse update(long noteId, NoteRequest request) {
        Note note = note(noteId);
        note.update(topic(request.topicId()), request.title().trim(),
                editorContentSanitizationService.validate(request.contentEditorType(), request.content()), request.contentEditorType(),
                request.difficulty(), request.sourceUrl(),
                editorContentSanitizationService.validate(request.summaryEditorType(), request.summary()), request.summaryEditorType());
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

    public NotesExportResponse exportAll() {
        List<NoteExportItem> exported = notes.findByUserAndDeletedFalseOrderByUpdatedAtDesc(currentUser.user())
                .stream()
                .map(NoteExportItem::from)
                .toList();
        return new NotesExportResponse("learning-note.notes", 1, OffsetDateTime.now(), exported);
    }

    public String exportMarkdown(long noteId) {
        Note note = note(noteId);
        Map<String, Object> metadata = Map.of(
                "topicId", note.getTopic().getId(),
                "topicTitle", note.getTopic().getTitle(),
                "difficulty", note.getDifficulty().name(),
                "sourceUrl", note.getSourceUrl() == null ? "" : note.getSourceUrl(),
                "summary", note.getSummary() == null ? "" : note.getSummary(),
                "tags", note.getTags().stream().map(Tag::getName).toList()
        );
        try {
            return "<!-- learning-note: " + objectMapper.writeValueAsString(metadata) + " -->\n\n"
                    + "# " + note.getTitle() + "\n\n"
                    + (note.getContent() == null ? "" : note.getContent());
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Cannot export note metadata");
        }
    }

    public ImportResultResponse importJson(NotesImportRequest request) {
        User user = currentUser.user();
        ImportAccumulator result = new ImportAccumulator();
        int index = 1;
        for (NoteExportItem item : request.notes()) {
            try {
                importItem(user, item, "note " + index);
                result.imported++;
                result.messages.add("Imported note " + index + ": " + item.title());
            } catch (DuplicateNoteException e) {
                result.skipped++;
                result.messages.add("Skipped note " + index + ": " + e.getMessage());
            } catch (RuntimeException e) {
                result.failed++;
                result.messages.add("Failed note " + index + ": " + e.getMessage());
            }
            index++;
        }
        return result.toResponse();
    }

    public ImportResultResponse importMarkdown(MarkdownImportRequest request) {
        User user = currentUser.user();
        ImportAccumulator result = new ImportAccumulator();
        try {
            NoteExportItem item = parseMarkdown(request);
            importItem(user, item, "markdown note");
            result.imported++;
            result.messages.add("Imported Markdown note: " + item.title());
        } catch (DuplicateNoteException e) {
            result.skipped++;
            result.messages.add("Skipped Markdown note: " + e.getMessage());
        } catch (RuntimeException e) {
            result.failed++;
            result.messages.add("Failed Markdown note: " + e.getMessage());
        }
        return result.toResponse();
    }

    private Note note(long noteId) {
        return notes.findByIdAndUserAndDeletedFalse(noteId, currentUser.user())
                .orElseThrow(() -> new ResourceNotFoundException("Note not found"));
    }

    public com.learningnote.api.dto.TemplateResponse createTemplate(long noteId, com.learningnote.api.dto.CreateTemplateFromExistingRequest request) {
        return templateService.createFromNote(note(noteId), request);
    }

    private LearningTopic topic(long topicId) {
        return topics.findByIdAndUserAndDeletedFalse(topicId, currentUser.user())
                .orElseThrow(() -> new ResourceNotFoundException("Topic not found"));
    }

    private void importItem(User user, NoteExportItem item, String label) {
        String title = normalizeTitle(item.title(), label);
        LearningTopic topic = importTopic(user, item.topicId(), item.topicTitle(), label);
        if (notes.existsByUserAndTopicAndTitleIgnoreCaseAndDeletedFalse(user, topic, title)) {
            throw new DuplicateNoteException("duplicate title \"" + title + "\" in topic \"" + topic.getTitle() + "\"");
        }
        NoteDifficulty difficulty = item.difficulty() == null ? NoteDifficulty.MEDIUM : item.difficulty();
        Note note = new Note(user, topic, title);
        note.update(topic, title, item.content(), difficulty, blankToNull(item.sourceUrl()), blankToNull(item.summary()));
        note.setTags(tagService.findOrCreateAll(user, item.tags()));
        notes.save(note);
    }

    private LearningTopic importTopic(User user, Long topicId, String topicTitle, String label) {
        if (topicId != null) {
            var currentUserTopic = topics.findByIdAndUserAndDeletedFalse(topicId, user);
            if (currentUserTopic.isPresent()) return currentUserTopic.get();
        }
        String normalizedTitle = topicTitle == null ? "" : topicTitle.trim();
        if (normalizedTitle.isBlank()) {
            throw new IllegalArgumentException(label + " must include a topicId owned by current user or a matching topicTitle");
        }
        return topics.findByUserAndDeletedFalseOrderByUpdatedAtDesc(user).stream()
                .filter(topic -> topic.getTitle().equalsIgnoreCase(normalizedTitle))
                .findFirst()
                .orElseThrow(() -> new IllegalArgumentException(label + " references unknown topic \"" + normalizedTitle + "\""));
    }

    private NoteExportItem parseMarkdown(MarkdownImportRequest request) {
        String markdown = request.markdown();
        Long topicId = request.topicId();
        String topicTitle = request.topicTitle();
        String summary = null;
        String sourceUrl = null;
        NoteDifficulty difficulty = NoteDifficulty.MEDIUM;
        List<String> tags = List.of();

        String body = markdown.trim();
        if (body.startsWith("<!-- learning-note:")) {
            int end = body.indexOf("-->");
            if (end < 0) throw new IllegalArgumentException("Markdown metadata comment is not closed");
            String metadataJson = body.substring("<!-- learning-note:".length(), end).trim();
            Map<?, ?> metadata = readMetadata(metadataJson);
            topicId = topicId != null ? topicId : longValue(metadata.get("topicId"));
            topicTitle = hasText(topicTitle) ? topicTitle : stringValue(metadata.get("topicTitle"));
            summary = stringValue(metadata.get("summary"));
            sourceUrl = stringValue(metadata.get("sourceUrl"));
            difficulty = difficultyValue(stringValue(metadata.get("difficulty")));
            tags = tagsValue(metadata.get("tags"));
            body = body.substring(end + 3).trim();
        }

        String title = extractTitle(body);
        String content = stripTitle(body);
        return new NoteExportItem(null, topicId, topicTitle, title, content, summary, difficulty, sourceUrl, tags, null, null);
    }

    private Map<?, ?> readMetadata(String json) {
        try {
            return objectMapper.readValue(json, Map.class);
        } catch (JsonProcessingException e) {
            throw new IllegalArgumentException("Markdown metadata is invalid JSON");
        }
    }

    private String extractTitle(String markdown) {
        for (String line : markdown.split("\\R")) {
            String trimmed = line.trim();
            if (trimmed.startsWith("# ")) return normalizeTitle(trimmed.substring(2), "markdown note");
        }
        throw new IllegalArgumentException("Markdown note must start with a level-1 title, for example: # My note");
    }

    private String stripTitle(String markdown) {
        String[] lines = markdown.split("\\R", -1);
        List<String> remaining = new ArrayList<>();
        boolean removed = false;
        for (String line : lines) {
            if (!removed && line.trim().startsWith("# ")) {
                removed = true;
                continue;
            }
            remaining.add(line);
        }
        return String.join("\n", remaining).trim();
    }

    private String normalizeTitle(String title, String label) {
        String normalized = title == null ? "" : title.trim();
        if (normalized.isBlank()) throw new IllegalArgumentException(label + " title is required");
        if (normalized.length() > 200) throw new IllegalArgumentException(label + " title must be at most 200 characters");
        return normalized;
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private boolean hasText(String value) {
        return value != null && !value.trim().isBlank();
    }

    private String stringValue(Object value) {
        return value == null ? null : String.valueOf(value);
    }

    private Long longValue(Object value) {
        if (value instanceof Number number) return number.longValue();
        if (value instanceof String text && !text.isBlank()) return Long.parseLong(text);
        return null;
    }

    private NoteDifficulty difficultyValue(String value) {
        if (value == null || value.isBlank()) return NoteDifficulty.MEDIUM;
        try {
            return NoteDifficulty.valueOf(value.trim().toUpperCase());
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Difficulty must be EASY, MEDIUM, or HARD");
        }
    }

    private List<String> tagsValue(Object value) {
        if (value instanceof List<?> list) return list.stream().map(String::valueOf).toList();
        if (value instanceof String text && !text.isBlank()) return List.of(text.split("\\s*,\\s*"));
        return List.of();
    }

    private static class DuplicateNoteException extends RuntimeException {
        DuplicateNoteException(String message) {
            super(message);
        }
    }

    private static class ImportAccumulator {
        int imported;
        int skipped;
        int failed;
        List<String> messages = new ArrayList<>();

        ImportResultResponse toResponse() {
            return new ImportResultResponse(imported, skipped, failed, messages);
        }
    }
}
