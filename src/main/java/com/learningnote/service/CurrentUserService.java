package com.learningnote.service;

import com.learningnote.api.InvalidCredentialsException;
import com.learningnote.api.ResourceNotFoundException;
import com.learningnote.domain.User;
import com.learningnote.repository.UserRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class CurrentUserService {
    private final UserRepository users;

    public CurrentUserService(UserRepository users) {
        this.users = users;
    }

    public long id() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !(authentication.getPrincipal() instanceof Long userId)) {
            throw new InvalidCredentialsException();
        }
        return userId;
    }

    public User user() {
        return users.findById(id()).orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }
}
