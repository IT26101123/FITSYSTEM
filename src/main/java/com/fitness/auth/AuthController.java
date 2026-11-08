package com.fitness.auth;

import com.fitness.member.Member;
import com.fitness.member.MemberService;
import com.fitness.plan.PlanService;
import jakarta.servlet.http.HttpSession;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class AuthController {
    private final AuthService authService;
    private final MemberService memberService;
    private final PlanService planService;

    public AuthController(AuthService authService, MemberService memberService, PlanService planService) {
        this.authService = authService;
        this.memberService = memberService;
        this.planService = planService;
    }

    @GetMapping("/login")
    public String loginPage(HttpSession session) {
        return session.getAttribute("adminName") != null ? "redirect:/" : "login";
    }

    @PostMapping("/login")
    public String login(@RequestParam String username, @RequestParam String password,
                        HttpSession session, Model model) {
        Optional<Admin> admin = authService.authenticate(username, password);
        if (admin.isPresent()) {
            session.setAttribute("adminName", admin.get().getName());
            return "redirect:/";
        }
        model.addAttribute("error", "Wrong username or password. Check both and try again.");
        return "login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("plans", planService.findAll());
        return "register";
    }

    @PostMapping("/register")
    public String register(@RequestParam String name, @RequestParam String phone, @RequestParam String planId,
                           Model model, RedirectAttributes ra) {
        try {
            Member member = memberService.create("REGULAR", name, phone, planId);
            ra.addFlashAttribute("message", "Registration complete. Your member ID is " + member.getId()
                    + ". The gym admin can now see your account.");
            return "redirect:/login";
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
            model.addAttribute("plans", planService.findAll());
            model.addAttribute("name", name);
            model.addAttribute("phone", phone);
            model.addAttribute("selectedPlan", planId);
            return "register";
        }
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/login";
    }
}
