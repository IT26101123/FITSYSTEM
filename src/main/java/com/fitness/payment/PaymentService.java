package com.fitness.payment;

import com.fitness.member.Member;
import com.fitness.member.MemberService;
import com.fitness.plan.MembershipPlan;
import com.fitness.plan.PlanService;
import com.fitness.renewal.RenewalService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class PaymentService {
    private final PaymentRepository repository;
    private final MemberService memberService;
    private final PlanService planService;
    private final RenewalService renewalService;

    public PaymentService(PaymentRepository repository, MemberService memberService, PlanService planService,
                          RenewalService renewalService) {
        this.repository = repository;
        this.memberService = memberService;
        this.planService = planService;
        this.renewalService = renewalService;
    }

    public List<Payment> findAll() {
        return repository.findAll();
    }

    public Optional<Payment> findById(String id) {
        return repository.findById(id);
    }

    public List<Payment> search(String keyword) {
        List<Payment> all = findAll().stream()
                .sorted(Comparator.comparing(Payment::getDate).reversed())
                .collect(Collectors.toList());
        if (keyword == null || keyword.isBlank()) {
            return all;
        }
        String k = keyword.toLowerCase().trim();
        Map<String, String> names = memberService.memberNames();
        return all.stream()
                .filter(p -> p.getId().toLowerCase().contains(k)
                        || p.getMemberId().toLowerCase().contains(k)
                        || names.getOrDefault(p.getMemberId(), "").toLowerCase().contains(k))
                .collect(Collectors.toList());
    }

    public double totalBalance() {
        return findAll().stream().mapToDouble(Payment::calculateTotal).sum();
    }

    public Payment create(String memberId, String planId, String method, Double amount) {
        Member member = memberService.findById(memberId)
                .orElseThrow(() -> new IllegalArgumentException("Member not found"));
        MembershipPlan plan = planService.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));
        double bill = (amount != null && amount > 0)
                ? amount
                : Math.round(plan.getEffectivePrice() * (1 - member.getDiscountRate()) * 100.0) / 100.0;
        Payment payment = Payment.of(method, repository.nextId("P"), memberId, planId, bill, LocalDate.now());
        repository.save(payment);
        renewalService.add(memberId, planId);
        return payment;
    }

    public void update(String id, String method, double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Amount must be greater than zero");
        }
        Payment old = findById(id).orElseThrow(() -> new IllegalArgumentException("Payment not found"));
        repository.save(Payment.of(method, id, old.getMemberId(), old.getPlanId(), amount, old.getDate()));
    }

    public boolean delete(String id) {
        return repository.deleteById(id);
    }
}
