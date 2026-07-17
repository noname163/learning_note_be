package com.learningnote.service;

import com.learningnote.api.ResourceNotFoundException;
import com.learningnote.api.dto.TopicRequest;
import com.learningnote.api.dto.TopicResponse;
import com.learningnote.domain.LearningTopic;
import com.learningnote.domain.TopicPriority;
import com.learningnote.domain.TopicStatus;
import com.learningnote.repository.TopicRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

@Service
@Transactional
public class TopicService {
    private final CurrentUserService currentUser;
    private final TopicRepository topics;
    private final TemplateService templateService;

    public TopicService(CurrentUserService currentUser, TopicRepository topics, TemplateService templateService) {
        this.currentUser = currentUser;
        this.topics = topics;
        this.templateService = templateService;
    }

    public Page<TopicResponse> search(String q, TopicPriority priority, TopicStatus status, Pageable pageable) {
        return topics.search(currentUser.user(), q, priority, status, pageable).map(TopicResponse::from);
    }

    public TopicResponse get(long topicId) {
        return TopicResponse.from(topic(topicId));
    }

    public TopicResponse create(TopicRequest request) {
        LearningTopic topic = new LearningTopic(currentUser.user(), request.title().trim());
        topic.update(request.title().trim(), request.description(), request.priority(), request.status(), request.targetDate());
        LearningTopic saved = topics.save(topic);
        templateService.recordUsage(request.templateId(), com.learningnote.domain.TemplateType.TOPIC);
        return TopicResponse.from(saved);
    }

    public TopicResponse update(long topicId, TopicRequest request) {
        LearningTopic topic = topic(topicId);
        topic.update(request.title().trim(), request.description(), request.priority(), request.status(), request.targetDate());
        return TopicResponse.from(topic);
    }

    public void delete(long topicId) {
        topic(topicId).delete();
    }

    private LearningTopic topic(long topicId) {
        return topics.findByIdAndUserAndDeletedFalse(topicId, currentUser.user())
                .orElseThrow(() -> new ResourceNotFoundException("Topic not found"));
    }

    public com.learningnote.api.dto.TemplateResponse createTemplate(long topicId, com.learningnote.api.dto.CreateTemplateFromExistingRequest request) {
        return templateService.createFromTopic(topic(topicId), request);
    }
}
