package com.learningnote.service;

import com.learningnote.api.ConflictException;
import com.learningnote.api.ResourceNotFoundException;
import com.learningnote.api.dto.TagRequest;
import com.learningnote.api.dto.TagResponse;
import com.learningnote.domain.Tag;
import com.learningnote.domain.User;
import com.learningnote.repository.TagRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

@Service
@Transactional
public class TagService {
    private final CurrentUserService currentUser;
    private final TagRepository tags;

    public TagService(CurrentUserService currentUser, TagRepository tags) {
        this.currentUser = currentUser;
        this.tags = tags;
    }

    public Page<TagResponse> search(String q, Pageable pageable) {
        return tags.search(currentUser.user(), q, pageable).map(TagResponse::from);
    }

    public TagResponse get(long tagId) {
        return TagResponse.from(tag(tagId));
    }

    public TagResponse create(TagRequest request) {
        User user = currentUser.user();
        String name = normalize(request.name());
        if (tags.existsByUserAndName(user, name)) {
            throw new ConflictException("Tag already exists");
        }
        return TagResponse.from(tags.save(new Tag(user, name)));
    }

    public TagResponse update(long tagId, TagRequest request) {
        User user = currentUser.user();
        Tag tag = tag(tagId);
        String name = normalize(request.name());
        tags.findByUserAndName(user, name)
                .filter(existing -> !existing.getId().equals(tag.getId()))
                .ifPresent(existing -> { throw new ConflictException("Tag already exists"); });
        tag.update(name);
        return TagResponse.from(tag);
    }

    public void delete(long tagId) {
        tags.delete(tag(tagId));
    }

    public Set<Tag> findOrCreateAll(User user, List<String> names) {
        Set<String> normalizedNames = normalizeAll(names);
        Set<Tag> result = new LinkedHashSet<>();
        if (normalizedNames.isEmpty()) return result;

        List<Tag> existing = tags.findByUserAndNameIn(user, normalizedNames);
        result.addAll(existing);

        Set<String> existingNames = new LinkedHashSet<>();
        for (Tag tag : existing) existingNames.add(tag.getName());
        for (String name : normalizedNames) {
            if (!existingNames.contains(name)) {
                result.add(tags.save(new Tag(user, name)));
            }
        }
        return result;
    }

    public Tag tag(long tagId) {
        return tags.findByIdAndUser(tagId, currentUser.user())
                .orElseThrow(() -> new ResourceNotFoundException("Tag not found"));
    }

    private Set<String> normalizeAll(List<String> names) {
        Set<String> normalizedNames = new LinkedHashSet<>();
        if (names == null) return normalizedNames;
        for (String name : names) {
            String normalized = name == null ? "" : name.trim().toLowerCase();
            if (normalized.isBlank()) continue;
            if (normalized.length() > 60) throw new IllegalArgumentException("Tag name must be at most 60 characters");
            normalizedNames.add(normalized);
        }
        return normalizedNames;
    }

    private String normalize(String value) {
        String normalized = value == null ? "" : value.trim().toLowerCase();
        if (normalized.isBlank()) throw new IllegalArgumentException("Tag name is required");
        if (normalized.length() > 60) throw new IllegalArgumentException("Tag name must be at most 60 characters");
        return normalized;
    }
}
