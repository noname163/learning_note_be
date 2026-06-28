package com.learningnote.api;

import com.learningnote.service.LearningService;
import org.springframework.web.bind.annotation.*;
import java.util.*;

@RestController
@RequestMapping("/api")
public class LearningController {
    private final LearningService service;

    LearningController(LearningService service) {
        this.service = service;
    }

    @GetMapping("/dashboard")
    Map<String, Object> dashboard() {
        return service.dashboard();
    }
}
