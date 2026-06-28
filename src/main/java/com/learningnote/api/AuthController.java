package com.learningnote.api;

import com.learningnote.api.dto.AuthResponse;
import com.learningnote.api.dto.LoginRequest;
import com.learningnote.api.dto.RegisterRequest;
import com.learningnote.api.dto.UserResponse;
import com.learningnote.domain.User;
import com.learningnote.repository.UserRepository;
import com.learningnote.security.JwtService;
import com.learningnote.service.CurrentUserService;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.util.Locale;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private static final String AUTH_COOKIE = "learning_note_auth";

    private final UserRepository users;
    private final CurrentUserService currentUser;
    private final JwtService jwt;
    private final PasswordEncoder passwordEncoder;
    private final boolean secureCookie;

    AuthController(UserRepository users, CurrentUserService currentUser, JwtService jwt, PasswordEncoder passwordEncoder,
                   @Value("${app.auth-cookie-secure:false}") boolean secureCookie) {
        this.users = users;
        this.currentUser = currentUser;
        this.jwt = jwt;
        this.passwordEncoder = passwordEncoder;
        this.secureCookie = secureCookie;
    }

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    AuthResponse register(@RequestBody @Valid RegisterRequest request, HttpServletResponse response) {
        String email = request.email().trim().toLowerCase(Locale.ROOT);
        if (users.existsByEmailIgnoreCase(email)) {
            throw new ConflictException("Email is already registered");
        }
        User user = users.save(new User(email, passwordEncoder.encode(request.password()), request.displayName().trim()));
        return startSession(user, response);
    }

    @PostMapping("/login")
    AuthResponse login(@RequestBody @Valid LoginRequest request, HttpServletResponse response) {
        User user = users.findByEmailIgnoreCase(request.email().trim())
                .filter(candidate -> passwordEncoder.matches(request.password(), candidate.getPasswordHash()))
                .orElseThrow(() -> new InvalidCredentialsException());
        return startSession(user, response);
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void logout(HttpServletResponse response) {
        response.addHeader(HttpHeaders.SET_COOKIE, cookie("", 0));
    }

    @GetMapping("/me")
    UserResponse me() {
        return UserResponse.from(currentUser.user());
    }

    private AuthResponse startSession(User user, HttpServletResponse response) {
        String token = jwt.create(user.getId(), user.getEmail());
        response.addHeader(HttpHeaders.SET_COOKIE, cookie(token, jwt.expirationSeconds()));
        return new AuthResponse(UserResponse.from(user));
    }

    private String cookie(String value, long maxAge) {
        return AUTH_COOKIE + "=" + value + "; Path=/; Max-Age=" + maxAge
                + "; HttpOnly; SameSite=Lax" + (secureCookie ? "; Secure" : "");
    }
}
