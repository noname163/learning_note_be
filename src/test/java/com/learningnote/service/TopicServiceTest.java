package com.learningnote.service;

import com.learningnote.api.ResourceNotFoundException;
import com.learningnote.api.dto.TopicRequest;
import com.learningnote.domain.LearningTopic;
import com.learningnote.domain.TopicPriority;
import com.learningnote.domain.TopicStatus;
import com.learningnote.domain.User;
import com.learningnote.repository.TopicRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TopicServiceTest {
    @Mock CurrentUserService currentUser;
    @Mock TopicRepository topics;
    @InjectMocks TopicService service;

    private final User user = new User("me@example.com", "hash", "Me");

    @Test
    void searchScopesResultsToCurrentUser() {
        var pageable = PageRequest.of(0, 10);
        when(currentUser.user()).thenReturn(user);
        when(topics.search(user, "spring", TopicPriority.HIGH, TopicStatus.LEARNING, pageable))
                .thenReturn(new PageImpl<>(List.of(new LearningTopic(user, "Spring"))));

        var result = service.search("spring", TopicPriority.HIGH, TopicStatus.LEARNING, pageable);

        assertThat(result.getContent()).hasSize(1);
        verify(topics).search(user, "spring", TopicPriority.HIGH, TopicStatus.LEARNING, pageable);
    }

    @Test
    void updateRejectsTopicNotOwnedByCurrentUser() {
        when(currentUser.user()).thenReturn(user);
        when(topics.findByIdAndUserAndDeletedFalse(99L, user)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.update(99L, request("Spring")))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessage("Topic not found");
    }

    private TopicRequest request(String title) {
        return new TopicRequest(title, null, TopicPriority.MEDIUM, TopicStatus.LEARNING, null);
    }
}
