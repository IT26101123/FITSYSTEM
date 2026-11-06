package com.fitness.member;

import com.fitness.plan.MembershipPlan;
import com.fitness.plan.PlanService;
import com.fitness.plan.PlanUsageChecker;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class MemberService implements PlanUsageChecker {
    private final MemberRepository repository;
    private final PlanService planService;

    public MemberService(MemberRepository repository, PlanService planService) {
        this.repository = repository;
        this.planService = planService;
    }

    public List<Member> findAll() {
        return repository.findAll();
    }

    public Optional<Member> findById(String id) {
        return repository.findById(id);
    }

    public List<Member> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return findAll();
        }
        String k = keyword.toLowerCase().trim();
        return findAll().stream()
                .filter(m -> m.getId().toLowerCase().contains(k)
                        || m.getName().toLowerCase().contains(k)
                        || m.getPhone().contains(k))
                .collect(Collectors.toList());
    }

    public Member create(String type, String name, String phone, String planId) {
        validate(name, phone);
        MembershipPlan plan = planService.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Selected plan does not exist"));
        LocalDate today = LocalDate.now();
        Member member = Member.of(type, repository.nextId("M"), name.trim(), phone.trim(), planId,
                today, today, today.plusMonths(plan.getDurationMonths()));
        repository.save(member);
        return member;
    }

    public void update(String id, String type, String name, String phone, String planId) {
        validate(name, phone);
        Member old = findById(id).orElseThrow(() -> new IllegalArgumentException("Member not found"));
        planService.findById(planId).orElseThrow(() -> new IllegalArgumentException("Selected plan does not exist"));
        repository.save(Member.of(type, id, name.trim(), phone.trim(), planId,
                old.getJoinDate(), old.getLastRenewalDate(), old.getExpiryDate()));
    }

    public void renew(String memberId, String planId) {
        Member member = findById(memberId).orElseThrow(() -> new IllegalArgumentException("Member not found"));
        MembershipPlan plan = planService.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));
        LocalDate today = LocalDate.now();
        LocalDate start = member.getExpiryDate().isAfter(today) ? member.getExpiryDate() : today;
        member.setPlanId(planId);
        member.setLastRenewalDate(today);
        member.setExpiryDate(start.plusMonths(plan.getDurationMonths()));
        repository.save(member);
    }

    public void changeRenewedPlan(String memberId, int oldMonths, String planId) {
        Member member = findById(memberId).orElseThrow(() -> new IllegalArgumentException("Member not found"));
        MembershipPlan plan = planService.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));
        member.setPlanId(planId);
        member.setExpiryDate(member.getExpiryDate().minusMonths(oldMonths).plusMonths(plan.getDurationMonths()));
        repository.save(member);
    }

    public boolean delete(String id) {
        return repository.deleteById(id);
    }

    @Override
    public boolean isPlanInUse(String planId) {
        return findAll().stream().anyMatch(m -> m.getPlanId().equals(planId));
    }

    public Map<String, String> memberNames() {
        return findAll().stream().collect(Collectors.toMap(Member::getId, Member::getName, (a, b) -> a));
    }

    private void validate(String name, String phone) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }
        if (phone == null || !phone.trim().matches("\\d{10}")) {
            throw new IllegalArgumentException("Phone number must have exactly 10 digits");
        }
    }
}
