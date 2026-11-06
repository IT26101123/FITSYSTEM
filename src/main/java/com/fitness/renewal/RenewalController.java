package com.fitness.renewal;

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

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Controller
@RequestMapping("/renewals")
public class RenewalController {
    private final RenewalService renewalService;
    private final MemberService memberService;
    private final PlanService planService;

    public RenewalController(RenewalService renewalService, MemberService memberService, PlanService planService) {
        this.renewalService = renewalService;
        this.memberService = memberService;
        this.planService = planService;
    }

    @GetMapping
    public String list(Model model) {
        List<RenewalRequest> queue = renewalService.queueSnapshot();
        Map<String, Integer> positions = new HashMap<>();
        for (int i = 0; i < queue.size(); i++) {
            positions.put(queue.get(i).getId(), i + 1);
        }
        model.addAttribute("renewals", renewalService.findAll());
        model.addAttribute("positions", positions);
        model.addAttribute("pendingCount", queue.size());
        model.addAttribute("memberNames", memberService.memberNames());
        model.addAttribute("planNames", planService.planNames());
        return "renewal/list";
    }

    @GetMapping("/members")
    public String membersByLastRenewal(@RequestParam(defaultValue = "oldest") String order, Model model) {
        model.addAttribute("members", renewalService.membersByLastRenewal(!"newest".equals(order)));
        model.addAttribute("planNames", planService.planNames());
        model.addAttribute("order", order);
        return "renewal/members";
    }

    @PostMapping("/process-next")
    public String processNext(RedirectAttributes ra) {
        Optional<RenewalRequest> processed = renewalService.processNext();
        if (processed.isPresent()) {
            ra.addFlashAttribute("message", "Renewal " + processed.get().getId() + " approved and the membership extended");
        } else {
            ra.addFlashAttribute("error", "The renewal queue is empty");
        }
        return "redirect:/renewals";
    }

    @PostMapping("/reject/{id}")
    public String reject(@PathVariable String id, RedirectAttributes ra) {
        try {
            renewalService.reject(id);
            ra.addFlashAttribute("message", "Renewal request rejected");
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
        }
        return "redirect:/renewals";
    }

    @GetMapping("/new")
    public String newForm(@RequestParam(required = false) String memberId, Model model) {
        model.addAttribute("members", memberService.findAll());
        model.addAttribute("plans", planService.findAll());
        model.addAttribute("selectedMemberId", memberId);
        return "renewal/form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable String id, Model model, RedirectAttributes ra) {
        Optional<RenewalRequest> renewal = renewalService.findById(id);
        if (renewal.isEmpty()) {
            ra.addFlashAttribute("error", "Renewal not found");
            return "redirect:/renewals";
        }
        model.addAttribute("renewal", renewal.get());
        model.addAttribute("plans", planService.findAll());
        model.addAttribute("memberNames", memberService.memberNames());
        return "renewal/form";
    }

    @PostMapping("/save")
    public String save(@RequestParam(required = false) String id, @RequestParam String memberId,
                       @RequestParam String planId, RedirectAttributes ra) {
        boolean isNew = id == null || id.isBlank();
        try {
            if (isNew) {
                RenewalRequest r = renewalService.add(memberId, planId);
                ra.addFlashAttribute("message", "Renewal " + r.getId() + " added to the queue");
            } else {
                renewalService.update(id, planId);
                ra.addFlashAttribute("message", "Renewal updated");
            }
            return "redirect:/renewals";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return isNew ? "redirect:/renewals/new" : "redirect:/renewals/edit/" + id;
        }
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable String id, RedirectAttributes ra) {
        if (renewalService.delete(id)) {
            ra.addFlashAttribute("message", "Renewal record removed");
        } else {
            ra.addFlashAttribute("error", "Record not found");
        }
        return "redirect:/renewals";
    }
}
