package com.fitness.auth;

import com.fitness.member.Member;
import com.fitness.member.MemberService;
import com.fitness.payment.PaymentService;
import com.fitness.plan.PlanService;
import com.fitness.renewal.RenewalService;
import com.fitness.schedule.ClassService;
import com.fitness.trainer.TrainerService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import java.util.List;

@Controller
public class DashboardController {
    private final MemberService memberService;
    private final PlanService planService;
    private final RenewalService renewalService;
    private final TrainerService trainerService;
    private final PaymentService paymentService;
    private final ClassService classService;

    public DashboardController(MemberService memberService, PlanService planService, RenewalService renewalService,
                               TrainerService trainerService, PaymentService paymentService,
                               ClassService classService) {
        this.memberService = memberService;
        this.planService = planService;
        this.renewalService = renewalService;
        this.trainerService = trainerService;
        this.paymentService = paymentService;
        this.classService = classService;
    }

    @GetMapping("/")
    public String dashboard(Model model) {
        List<Member> members = memberService.findAll();
        long active = members.stream().filter(Member::isActive).count();
        model.addAttribute("totalMembers", members.size());
        model.addAttribute("activeMembers", active);
        model.addAttribute("expiredMembers", members.size() - active);
        model.addAttribute("planCount", planService.findAll().size());
        model.addAttribute("renewalCount", renewalService.count());
        model.addAttribute("trainerCount", trainerService.findAll().size());
        model.addAttribute("classCount", classService.findAll().size());
        model.addAttribute("revenue", paymentService.totalBalance());
        return "dashboard";
    }
}
