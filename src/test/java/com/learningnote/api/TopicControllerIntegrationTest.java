package com.learningnote.api;

import com.learningnote.api.dto.TopicResponse;
import com.learningnote.domain.TopicPriority;
import com.learningnote.domain.TopicStatus;
import com.learningnote.logging.StructuredLogWriter;
import com.learningnote.security.JwtService;
import com.learningnote.service.QuestionImportService;
import com.learningnote.service.QuestionService;
import com.learningnote.service.QuestionTemplateService;
import com.learningnote.service.TopicService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TopicController.class)
@AutoConfigureMockMvc(addFilters = false)
class TopicControllerIntegrationTest {
    @Autowired MockMvc mvc;
    @MockBean TopicService service;
    @MockBean QuestionService questionService;
    @MockBean QuestionImportService importService;
    @MockBean QuestionTemplateService templateService;
    @MockBean JwtService jwtService;
    @MockBean StructuredLogWriter structuredLogWriter;

    @Test
    void searchReturnsStandardPaginationResponse() throws Exception {
        var response = new TopicResponse(1L, 2L, "Spring", null, TopicPriority.HIGH, TopicStatus.LEARNING,
                null, OffsetDateTime.now(), OffsetDateTime.now(), false);
        when(service.search(eq("spring"), eq(TopicPriority.HIGH), eq(TopicStatus.LEARNING), any()))
                .thenReturn(new PageImpl<>(List.of(response), PageRequest.of(0, 10), 1));

        mvc.perform(get("/api/topics?q=spring&priority=HIGH&status=LEARNING"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.data.content[0].title").value("Spring"))
                .andExpect(jsonPath("$.data.page").value(0))
                .andExpect(jsonPath("$.data.size").value(10))
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }
}
