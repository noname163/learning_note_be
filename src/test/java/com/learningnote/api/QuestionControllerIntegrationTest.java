package com.learningnote.api;

import com.learningnote.api.dto.QuestionResponse;
import com.learningnote.domain.QuestionDifficulty;
import com.learningnote.domain.QuestionReviewStatus;
import com.learningnote.domain.QuestionSourceType;
import com.learningnote.domain.QuestionType;
import com.learningnote.logging.StructuredLogWriter;
import com.learningnote.security.JwtService;
import com.learningnote.service.QuestionImportService;
import com.learningnote.service.QuestionService;
import com.learningnote.service.QuestionTemplateService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(QuestionController.class)
@AutoConfigureMockMvc(addFilters = false)
class QuestionControllerIntegrationTest {
    @Autowired MockMvc mvc;
    @MockBean QuestionService service;
    @MockBean QuestionImportService importService;
    @MockBean QuestionTemplateService templateService;
    @MockBean JwtService jwtService;
    @MockBean StructuredLogWriter structuredLogWriter;

    @Test
    void reviewTodayReturnsDueQuestions() throws Exception {
        var response = new QuestionResponse(1L, 2L, 4L, "Topic", 3L, "Note", 3L, "Note",
                QuestionSourceType.NOTE, QuestionReviewStatus.ACTIVE, QuestionType.FLASHCARD, "What?", "Answer",
                List.of(), null, null, null, List.of(), List.of(), List.of(), List.of(), List.of(),
                "What?", "Answer", null, QuestionDifficulty.HARD,
                LocalDate.now(), 0, null, null, OffsetDateTime.now(), OffsetDateTime.now(), false);
        when(service.reviewToday()).thenReturn(List.of(response));

        mvc.perform(get("/api/questions/review-today"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("SUCCESS"))
                .andExpect(jsonPath("$.data[0].questionText").value("What?"))
                .andExpect(jsonPath("$.data[0].noteTitle").value("Note"));
    }
}
