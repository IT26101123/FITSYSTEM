package com.fitness.plan;

import org.springframework.beans.factory.ObjectProvider;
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
@RequestMapping("/plans")
public class PlanController {
    private final PlanService planService;
    private final ObjectProvider<PlanUsageChecker> usageCheckers;

    public PlanController(PlanService planService, ObjectProvider<PlanUsageChecker> usageCheckers) {
        this.planService = planService;
        this.usageCheckers = usageCheckers;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword, Model model) {
        model.addAttribute("plans", planService.search(keyword));
        model.addAttribute("keyword", keyword);
        return "plan/list";
    }

    @GetMapping("/new")
    public String newForm() {
        return "plan/form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable String id, Model model, RedirectAttributes ra) {
        Optional<MembershipPlan> plan = planService.findById(id);
        if (plan.isEmpty()) {
            ra.addFlashAttribute("error", "Plan not found");
            return "redirect:/plans";
        }
        model.addAttribute("plan", plan.get());
        return "plan/form";
    }

    @PostMapping("/save")
    public String save(@RequestParam(required = false) String id, @RequestParam String type,
                       @RequestParam String name, @RequestParam(defaultValue = "12") int months,
                       @RequestParam double price, @RequestParam(required = false, defaultValue = "") String description,
                       RedirectAttributes ra) {
        boolean isNew = id == null || id.isBlank();
        try {
            if (isNew) {
                MembershipPlan plan = planService.create(type, name, months, price, description);
                ra.addFlashAttribute("message", "Plan " + plan.getName() + " created (" + plan.getId() + ")");
            } else {
                planService.update(id, type, name, months, price, description);
                ra.addFlashAttribute("message", "Plan updated");
            }
            return "redirect:/plans";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return isNew ? "redirect:/plans/new" : "redirect:/plans/edit/" + id;
        }
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable String id, RedirectAttributes ra) {
        if (usageCheckers.stream().anyMatch(checker -> checker.isPlanInUse(id))) {
            ra.addFlashAttribute("error", "This plan is used by members. Move them to another plan first.");
        } else if (planService.delete(id)) {
            ra.addFlashAttribute("message", "Plan deleted");
        } else {
            ra.addFlashAttribute("error", "Plan not found");
        }
        return "redirect:/plans";
    }
}
