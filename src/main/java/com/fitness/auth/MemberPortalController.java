package com.fitness.auth;

import com.fitness.member.Member;
import com.fitness.member.MemberService;
import com.fitness.payment.Payment;
import com.fitness.payment.PaymentService;
import com.fitness.plan.PlanService;
import com.fitness.schedule.ClassService;
import com.fitness.trainer.TrainerService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.Comparator;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Controller
public class MemberPortalController {
    private final MemberService memberService;
    private final PlanService planService;
    private final PaymentService paymentService;
    private final ClassService classService;
    private final TrainerService trainerService;

    public MemberPortalController(MemberService memberService, PlanService planService,
                                  PaymentService paymentService, ClassService classService,
                                  TrainerService trainerService) {
        this.memberService = memberService;
        this.planService = planService;
        this.paymentService = paymentService;
        this.classService = classService;
        this.trainerService = trainerService;
    }

    @GetMapping("/my")
    public String portal(HttpSession session, Model model) {
        Object memberId = session.getAttribute("memberId");
        if (memberId == null) {
            return session.getAttribute("adminName") != null ? "redirect:/" : "redirect:/login";
        }
        Optional<Member> found = memberService.findById(memberId.toString());
        if (found.isEmpty()) {
            session.invalidate();
            return "redirect:/login";
        }
        Member member = found.get();
        long daysLeft = ChronoUnit.DAYS.between(LocalDate.now(), member.getExpiryDate());
        List<Payment> payments = paymentService.findAll().stream()
                .filter(p -> p.getMemberId().equals(member.getId()))
                .sorted(Comparator.comparing(Payment::getDate).thenComparing(Payment::getId).reversed())
                .collect(Collectors.toList());
        model.addAttribute("member", member);
        model.addAttribute("plan", planService.findById(member.getPlanId()).orElse(null));
        model.addAttribute("daysLeft", daysLeft);
        model.addAttribute("payments", payments);
        model.addAttribute("planNames", planService.planNames());
        model.addAttribute("classes", classService.findAll());
        model.addAttribute("trainerNames", trainerService.trainerNames());
        return "my/portal";
    }
}
