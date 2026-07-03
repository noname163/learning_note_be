package com.learningnote.api;

import com.learningnote.api.dto.NoteResponse;
import com.learningnote.domain.NoteDifficulty;
import com.learningnote.logging.StructuredLogWriter;
import com.learningnote.security.JwtService;
import com.learningnote.service.NoteService;
import com.learningnote.service.QuestionImportService;
import com.learningnote.service.QuestionService;
import com.learningnote.service.QuestionTemplateService;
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

@WebMvcTest(NoteController.class)
@AutoConfigureMockMvc(addFilters = false)
class NoteControllerIntegrationTest {
    @Autowired MockMvc mvc;
    @MockBean NoteService service;
    @MockBean QuestionService questionService;
    @MockBean QuestionImportService importService;
    @MockBean QuestionTemplateService templateService;
    @MockBean JwtService jwtService;
    @MockBean StructuredLogWriter structuredLogWriter;

    @Test
    void searchReturnsStandardPaginationResponse() throws Exception {
        var response = new NoteResponse(1L, 2L, 3L, "Topic", "Note", "Body", null, NoteDifficulty.MEDIUM,
                null, List.of(), OffsetDateTime.now(), OffsetDateTime.now(), false);
        when(service.search(eq("java"), isNull(), isNull(), eq(NoteDifficulty.MEDIUM), any()))
                .thenReturn(new PageImpl<>(List.of(response), PageRequest.of(0, 10), 1));

        mvc.perform(get("/api/notes?q=java&difficulty=MEDIUM"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.data.content[0].title").value("Note"))
                .andExpect(jsonPath("$.data.content[0].topicTitle").value("Topic"))
                .andExpect(jsonPath("$.data.page").value(0))
                .andExpect(jsonPath("$.data.totalElements").value(1));
    }
}
