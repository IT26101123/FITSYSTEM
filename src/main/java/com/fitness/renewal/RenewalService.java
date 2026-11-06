package com.fitness.renewal;

import com.fitness.member.Member;
import com.fitness.member.MemberService;
import com.fitness.plan.MembershipPlan;
import com.fitness.plan.PlanService;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedList;
import java.util.List;
import java.util.Optional;
import java.util.Queue;
import java.util.stream.Collectors;

@Service
public class RenewalService {
    private final RenewalRepository repository;
    private final MemberService memberService;
    private final PlanService planService;

    public RenewalService(RenewalRepository repository, MemberService memberService, PlanService planService) {
        this.repository = repository;
        this.memberService = memberService;
        this.planService = planService;
    }

    public List<RenewalRequest> findAll() {
        return repository.findAll().stream()
                .sorted(Comparator.comparing(RenewalRequest::getRequestDate).reversed()
                        .thenComparing(RenewalRequest::getId, Comparator.reverseOrder()))
                .collect(Collectors.toList());
    }

    public int count() {
        return repository.findAll().size();
    }

    public Optional<RenewalRequest> findById(String id) {
        return repository.findById(id);
    }

    public Queue<RenewalRequest> pendingQueue() {
        Queue<RenewalRequest> queue = new LinkedList<>();
        repository.findAll().stream()
                .filter(RenewalRequest::isPending)
                .sorted(Comparator.comparing(RenewalRequest::getRequestDate).thenComparing(RenewalRequest::getId))
                .forEach(queue::offer);
        return queue;
    }

    public List<RenewalRequest> queueSnapshot() {
        return new ArrayList<>(pendingQueue());
    }

    public synchronized RenewalRequest add(String memberId, String planId) {
        if (memberService.findById(memberId).isEmpty()) {
            throw new IllegalArgumentException("Member not found");
        }
        if (planService.findById(planId).isEmpty()) {
            throw new IllegalArgumentException("Plan not found");
        }
        RenewalRequest request = new RenewalRequest(repository.nextId("R"), memberId, planId,
                LocalDate.now(), RenewalRequest.PENDING);
        repository.save(request);
        return request;
    }

    public synchronized Optional<RenewalRequest> processNext() {
        RenewalRequest next = pendingQueue().poll();
        if (next == null) {
            return Optional.empty();
        }
        memberService.renew(next.getMemberId(), next.getPlanId());
        next.setStatus(RenewalRequest.APPROVED);
        repository.save(next);
        return Optional.of(next);
    }

    public synchronized void reject(String id) {
        RenewalRequest request = findById(id).orElseThrow(() -> new IllegalArgumentException("Renewal not found"));
        if (!request.isPending()) {
            throw new IllegalArgumentException("Only pending requests can be rejected");
        }
        request.setStatus(RenewalRequest.REJECTED);
        repository.save(request);
    }

    public synchronized void update(String id, String planId) {
        RenewalRequest request = findById(id).orElseThrow(() -> new IllegalArgumentException("Renewal not found"));
        MembershipPlan newPlan = planService.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));
        if (RenewalRequest.APPROVED.equals(request.getStatus())) {
            int oldMonths = planService.findById(request.getPlanId())
                    .map(MembershipPlan::getDurationMonths).orElse(newPlan.getDurationMonths());
            memberService.changeRenewedPlan(request.getMemberId(), oldMonths, planId);
        }
        request.setPlanId(planId);
        repository.save(request);
    }

    public boolean delete(String id) {
        return repository.deleteById(id);
    }

    public List<Member> membersByLastRenewal(boolean oldestFirst) {
        List<Member> members = new ArrayList<>(memberService.findAll());
        Comparator<Member> byDate = Comparator.comparing(Member::getLastRenewalDate);
        InsertionSort.sort(members, oldestFirst ? byDate : byDate.reversed());
        return members;
    }
}
