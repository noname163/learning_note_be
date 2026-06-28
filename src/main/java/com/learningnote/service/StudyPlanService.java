package com.learningnote.service;

import com.learningnote.api.ResourceNotFoundException;
import com.learningnote.api.dto.StudyPlanRequest;
import com.learningnote.api.dto.StudyPlanResponse;
import com.learningnote.domain.StudyPlan;
import com.learningnote.repository.StudyPlanRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class StudyPlanService {
    private final CurrentUserService currentUser;
    private final StudyPlanRepository plans;

    public StudyPlanService(CurrentUserService currentUser, StudyPlanRepository plans) {
        this.currentUser = currentUser;
        this.plans = plans;
    }

    public List<StudyPlanResponse> list() {
        return plans.findByUserAndDeletedFalseOrderByCreatedAtDesc(currentUser.user())
                .stream()
                .map(StudyPlanResponse::from)
                .toList();
    }

    public StudyPlanResponse get(long id) {
        return StudyPlanResponse.from(plan(id));
    }

    public StudyPlanResponse create(StudyPlanRequest request) {
        StudyPlan plan = new StudyPlan(currentUser.user(), request.title().trim());
        apply(plan, request);
        return StudyPlanResponse.from(plans.save(plan));
    }

    public StudyPlanResponse update(long id, StudyPlanRequest request) {
        StudyPlan plan = plan(id);
        apply(plan, request);
        return StudyPlanResponse.from(plan);
    }

    public void delete(long id) {
        plan(id).delete();
    }

    private StudyPlan plan(long id) {
        return plans.findByIdAndUserAndDeletedFalse(id, currentUser.user())
                .orElseThrow(() -> new ResourceNotFoundException("Study plan not found"));
    }

    private void apply(StudyPlan plan, StudyPlanRequest request) {
        if (request.startDate() != null && request.endDate() != null && request.endDate().isBefore(request.startDate())) {
            throw new IllegalArgumentException("End date must be on or after start date");
        }
        plan.update(
                request.title().trim(),
                blankToNull(request.goal()),
                request.startDate(),
                request.endDate(),
                request.dailyTargetMinutes(),
                request.status()
        );
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
