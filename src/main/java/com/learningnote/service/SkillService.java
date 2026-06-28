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
        seedDefaults(user);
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

    private void seedDefaults(User user) {
        if (skills.countByUserAndDeletedFalse(user) > 0) return;
        List<SkillItem> defaults = List.of(
                defaultSkill(user, "HashMap hoat dong nhu the nao?", "Java", SkillLevel.INTERMEDIATE,
                        "Giai thich hash, bucket, collision, resize va do phuc tap.", "Trinh bay co che put/get cua HashMap."),
                defaultSkill(user, "Thread Pool hoat dong ra sao?", "Java", SkillLevel.INTERMEDIATE,
                        "Nam core pool size, queue, worker thread va rejection policy.", "Mo ta vong doi mot task trong thread pool."),
                defaultSkill(user, "Race condition la gi?", "Java", SkillLevel.BEGINNER,
                        "Nhan dien loi dong thoi va cach phong tranh bang synchronization/atomic/lock.", "Cho vi du race condition va cach sua."),
                defaultSkill(user, "Index trong database hoat dong nhu the nao?", "Database", SkillLevel.INTERMEDIATE,
                        "Hieu B-tree, selectivity, covering index va chi phi ghi.", "Khi nao index giup nhanh hon va khi nao gay cham?"),
                defaultSkill(user, "Kafka khac RabbitMQ the nao?", "System Design", SkillLevel.ADVANCED,
                        "So sanh log-based streaming voi message broker theo queue/routing.", "Neu use case phu hop cho Kafka va RabbitMQ."),
                defaultSkill(user, "JWT trong HttpOnly cookie hoat dong ra sao?", "Spring", SkillLevel.INTERMEDIATE,
                        "Hieu cach luu JWT trong cookie, SameSite, Secure, CSRF va logout.", "Giai thich flow login va authenticate request."),
                defaultSkill(user, "Big-O cho sort/search co ban", "Algorithm", SkillLevel.BEGINNER,
                        "Nam do phuc tap cua binary search, hash lookup, quicksort va mergesort.", "So sanh O(log n), O(n), O(n log n).")
        );
        skills.saveAll(defaults);
    }

    private SkillItem defaultSkill(User user, String name, String category, SkillLevel level, String description, String proofQuestion) {
        SkillItem skill = new SkillItem(user, name);
        skill.update(name, category, description, level, SkillStatus.TODO, proofQuestion, null, 1);
        return skill;
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }
}
