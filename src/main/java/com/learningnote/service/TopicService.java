package com.learningnote.service;

import com.learningnote.api.ResourceNotFoundException;
import com.learningnote.api.dto.TopicRequest;
import com.learningnote.api.dto.TopicResponse;
import com.learningnote.domain.LearningTopic;
import com.learningnote.domain.TopicPriority;
import com.learningnote.domain.TopicStatus;
import com.learningnote.domain.User;
import com.learningnote.repository.TopicRepository;
import com.learningnote.repository.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class TopicService {
    private final UserRepository users;
    private final TopicRepository topics;

    public TopicService(UserRepository users, TopicRepository topics) {
        this.users = users;
        this.topics = topics;
    }

    public Page<TopicResponse> search(long userId, String q, TopicPriority priority, TopicStatus status, Pageable pageable) {
        return topics.search(user(userId), blankToNull(q), priority, status, pageable).map(TopicResponse::from);
    }

    public TopicResponse get(long userId, long topicId) {
        return TopicResponse.from(topic(userId, topicId));
    }

    public TopicResponse create(long userId, TopicRequest request) {
        LearningTopic topic = new LearningTopic(user(userId), request.title().trim());
        topic.update(request.title().trim(), request.description(), request.priority(), request.status(), request.targetDate());
        return TopicResponse.from(topics.save(topic));
    }

    public TopicResponse update(long userId, long topicId, TopicRequest request) {
        LearningTopic topic = topic(userId, topicId);
        topic.update(request.title().trim(), request.description(), request.priority(), request.status(), request.targetDate());
        return TopicResponse.from(topic);
    }

    public void delete(long userId, long topicId) {
        topic(userId, topicId).delete();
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
