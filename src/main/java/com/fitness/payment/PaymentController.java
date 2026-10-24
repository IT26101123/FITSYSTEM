package com.fitness.payment;

import com.fitness.member.MemberService;
import com.fitness.plan.PlanService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
@RequestMapping("/payments")
public class PaymentController {
    private final PaymentService paymentService;
    private final MemberService memberService;
    private final PlanService planService;

    public PaymentController(PaymentService paymentService, MemberService memberService, PlanService planService) {
        this.paymentService = paymentService;
        this.memberService = memberService;
        this.planService = planService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword, Model model) {
        model.addAttribute("payments", paymentService.search(keyword));
        model.addAttribute("keyword", keyword);
        model.addAttribute("memberNames", memberService.memberNames());
        model.addAttribute("planNames", planService.planNames());
        return "payment/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("members", memberService.findAll());
        model.addAttribute("plans", planService.findAll());
        return "payment/form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable String id, Model model, RedirectAttributes ra) {
        Optional<Payment> payment = paymentService.findById(id);
        if (payment.isEmpty()) {
            ra.addFlashAttribute("error", "Payment not found");
            return "redirect:/payments";
        }
        model.addAttribute("payment", payment.get());
        model.addAttribute("memberNames", memberService.memberNames());
        model.addAttribute("planNames", planService.planNames());
        return "payment/form";
    }

    @PostMapping("/save")
    public String save(@RequestParam(required = false) String id, @RequestParam(required = false) String memberId,
                       @RequestParam(required = false) String planId, @RequestParam String method,
                       @RequestParam(required = false) Double amount,
                       RedirectAttributes ra) {
        boolean isNew = id == null || id.isBlank();
        try {
            if (isNew) {
                Payment p = paymentService.create(memberId, planId, method, amount);
                ra.addFlashAttribute("message", "Bill " + p.getId() + " created and the membership was renewed");
            } else {
                paymentService.update(id, method, amount == null ? 0 : amount);
                ra.addFlashAttribute("message", "Payment updated");
            }
            return "redirect:/payments";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return isNew ? "redirect:/payments/new" : "redirect:/payments/edit/" + id;
        }
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable String id, RedirectAttributes ra) {
        if (paymentService.delete(id)) {
            ra.addFlashAttribute("message", "Payment record deleted");
        } else {
            ra.addFlashAttribute("error", "Payment not found");
        }
        return "redirect:/payments";
    }
}
