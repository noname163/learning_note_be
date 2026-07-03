package com.learningnote.api;

import com.learningnote.repository.UserRepository;
import com.learningnote.logging.StructuredLogWriter;
import com.learningnote.security.JwtService;
import com.learningnote.service.CurrentUserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(AuthController.class)
@AutoConfigureMockMvc(addFilters = false)
class AuthControllerIntegrationTest {
    @Autowired MockMvc mvc;
    @MockBean UserRepository users;
    @MockBean CurrentUserService currentUser;
    @MockBean JwtService jwt;
    @MockBean PasswordEncoder passwordEncoder;
    @MockBean StructuredLogWriter structuredLogWriter;

    @Test
    void registerValidationUsesStandardErrorResponse() throws Exception {
        mvc.perform(post("/api/auth/register")
                        .contentType("application/json")
                        .content("{\"email\":\"bad\",\"password\":\"short\",\"displayName\":\"A\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value("ERROR"))
                .andExpect(jsonPath("$.message").value("Validation failed"))
                .andExpect(jsonPath("$.data.code").value("VALIDATION_FAILED"))
                .andExpect(jsonPath("$.data.errors.email").exists())
                .andExpect(jsonPath("$.data.errors.password").exists())
                .andExpect(jsonPath("$.data.errors.displayName").exists())
                .andExpect(jsonPath("$.data.path").value("/api/auth/register"));
    }
}
