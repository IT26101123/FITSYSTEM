package com.fitness.member;

import com.fitness.plan.PlanService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;
import java.util.Optional;

@Controller
@RequestMapping("/members")
public class MemberController {
    private final MemberService memberService;
    private final PlanService planService;

    public MemberController(MemberService memberService, PlanService planService) {
        this.memberService = memberService;
        this.planService = planService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword, Model model) {
        List<Member> members = memberService.search(keyword);
        model.addAttribute("members", members);
        model.addAttribute("planNames", planService.planNames());
        model.addAttribute("keyword", keyword);
        return "member/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        model.addAttribute("plans", planService.findAll());
        return "member/form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable String id, Model model, RedirectAttributes ra) {
        Optional<Member> member = memberService.findById(id);
        if (member.isEmpty()) {
            ra.addFlashAttribute("error", "Member not found");
            return "redirect:/members";
        }
        model.addAttribute("member", member.get());
        model.addAttribute("plans", planService.findAll());
        return "member/form";
    }

    @PostMapping("/save")
    public String save(@RequestParam(required = false) String id, @RequestParam String type,
                       @RequestParam String name, @RequestParam String phone,
                       @RequestParam String planId, RedirectAttributes ra) {
        boolean isNew = id == null || id.isBlank();
        try {
            if (isNew) {
                Member member = memberService.create(type, name, phone, planId);
                ra.addFlashAttribute("message", member.getName() + " registered with ID " + member.getId());
            } else {
                memberService.update(id, type, name, phone, planId);
                ra.addFlashAttribute("message", "Member details updated");
            }
            return "redirect:/members";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return isNew ? "redirect:/members/new" : "redirect:/members/edit/" + id;
        }
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable String id, RedirectAttributes ra) {
        if (memberService.delete(id)) {
            ra.addFlashAttribute("message", "Member deleted");
        } else {
            ra.addFlashAttribute("error", "Member not found");
        }
        return "redirect:/members";
    }
}
