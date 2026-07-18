package com.learningnote.service;

import com.learningnote.api.ResourceNotFoundException;
import com.learningnote.api.dto.SkillRequest;
import com.learningnote.api.dto.SkillResponse;
import com.learningnote.domain.SkillItem;
import com.learningnote.domain.SkillLevel;
import com.learningnote.domain.SkillStatus;
import com.learningnote.domain.User;
import com.learningnote.repository.SkillRepository;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@Transactional
public class SkillService {
    private final CurrentUserService currentUser;
    private final SkillRepository skills;

    public SkillService(CurrentUserService currentUser, SkillRepository skills) {
        this.currentUser = currentUser;
        this.skills = skills;
    }

    public Page<SkillResponse> search(String q, SkillLevel level, SkillStatus status, Integer confidence, Pageable pageable) {
        User user = currentUser.user();
        return skills.search(user, q, level, status, confidence, pageable).map(SkillResponse::from);
    }

    public SkillResponse get(long skillId) {
        return SkillResponse.from(skill(skillId));
    }

    public SkillResponse create(SkillRequest request) {
        SkillItem skill = new SkillItem(currentUser.user(), request.name().trim());
        apply(skill, request);
        return SkillResponse.from(skills.save(skill));
    }

    public SkillResponse update(long skillId, SkillRequest request) {
        SkillItem skill = skill(skillId);
        apply(skill, request);
        return SkillResponse.from(skill);
    }

    public void delete(long skillId) {
        skill(skillId).delete();
    }

    private SkillItem skill(long skillId) {
        return skills.findByIdAndUserAndDeletedFalse(skillId, currentUser.user())
                .orElseThrow(() -> new ResourceNotFoundException("Skill not found"));
    }

    private void apply(SkillItem skill, SkillRequest request) {
        if (request.status() == SkillStatus.DONE && (request.proofAnswer() == null || request.proofAnswer().isBlank())) {
            throw new IllegalArgumentException("Proof answer is required when status is DONE");
        }
        skill.update(
                request.name().trim(),
                blankToNull(request.category()),
                blankToNull(request.description()),
                request.level(),
                request.status(),
                blankToNull(request.proofQuestion()),
                blankToNull(request.proofAnswer()),
                request.confidence()
        );
    }
    
    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
