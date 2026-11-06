package com.fitness.trainer;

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
@RequestMapping("/trainers")
public class TrainerController {
    private final TrainerService trainerService;
    private final ObjectProvider<TrainerUsageChecker> usageCheckers;

    public TrainerController(TrainerService trainerService, ObjectProvider<TrainerUsageChecker> usageCheckers) {
        this.trainerService = trainerService;
        this.usageCheckers = usageCheckers;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword, Model model) {
        model.addAttribute("trainers", trainerService.search(keyword));
        model.addAttribute("keyword", keyword);
        return "trainer/list";
    }

    @GetMapping("/new")
    public String newForm() {
        return "trainer/form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable String id, Model model, RedirectAttributes ra) {
        Optional<Trainer> trainer = trainerService.findById(id);
        if (trainer.isEmpty()) {
            ra.addFlashAttribute("error", "Trainer not found");
            return "redirect:/trainers";
        }
        model.addAttribute("trainer", trainer.get());
        return "trainer/form";
    }

    @PostMapping("/save")
    public String save(@RequestParam(required = false) String id, @RequestParam String type,
                       @RequestParam String name, @RequestParam String phone, @RequestParam String email,
                       @RequestParam String specialization, @RequestParam double rate,
                       @RequestParam(required = false, defaultValue = "0") int hours, RedirectAttributes ra) {
        boolean isNew = id == null || id.isBlank();
        try {
            if (isNew) {
                Trainer t = trainerService.create(type, name, phone, email, specialization, rate, hours);
                ra.addFlashAttribute("message", t.getName() + " added as " + t.getId());
            } else {
                trainerService.update(id, type, name, phone, email, specialization, rate, hours);
                ra.addFlashAttribute("message", "Trainer details updated");
            }
            return "redirect:/trainers";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return isNew ? "redirect:/trainers/new" : "redirect:/trainers/edit/" + id;
        }
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable String id, RedirectAttributes ra) {
        if (usageCheckers.stream().anyMatch(checker -> checker.hasClasses(id))) {
            ra.addFlashAttribute("error", "This trainer still has classes. Reassign or delete those classes first.");
        } else if (trainerService.delete(id)) {
            ra.addFlashAttribute("message", "Trainer deleted");
        } else {
            ra.addFlashAttribute("error", "Trainer not found");
        }
        return "redirect:/trainers";
    }
}
