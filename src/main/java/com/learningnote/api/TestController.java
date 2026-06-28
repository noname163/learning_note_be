package com.learningnote.api;

import com.learningnote.api.dto.TestAnswerRequest;
import com.learningnote.api.dto.TestCreateRequest;
import com.learningnote.api.dto.TestItemResponse;
import com.learningnote.api.dto.TestResponse;
import com.learningnote.api.dto.TestResultResponse;
import com.learningnote.service.TestService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tests")
public class TestController {
    private final TestService service;

    public TestController(TestService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    TestResponse create(@RequestBody TestCreateRequest request) {
        return service.create(request);
    }

    @GetMapping
    List<TestResponse> list() {
        return service.list();
    }

    @GetMapping("/{testId}")
    TestResponse get(@PathVariable long testId) {
        return service.get(testId);
    }

    @PostMapping("/{testId}/start")
    TestResponse start(@PathVariable long testId) {
        return service.start(testId);
    }

    @PostMapping("/{testId}/items/{itemId}/answer")
    TestItemResponse answer(@PathVariable long testId, @PathVariable long itemId,
                            @RequestBody TestAnswerRequest request) {
        return service.answer(testId, itemId, request);
    }

    @PostMapping("/{testId}/submit")
    TestResultResponse submit(@PathVariable long testId) {
        return service.submit(testId);
    }

    @GetMapping("/{testId}/result")
    TestResultResponse result(@PathVariable long testId) {
        return service.result(testId);
    }

    @DeleteMapping("/{testId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    void delete(@PathVariable long testId) {
        service.delete(testId);
    }
}
