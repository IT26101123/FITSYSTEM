package com.fitness.schedule;

import com.fitness.trainer.TrainerService;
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
@RequestMapping("/classes")
public class ClassController {
    private final ClassService classService;
    private final TrainerService trainerService;

    public ClassController(ClassService classService, TrainerService trainerService) {
        this.classService = classService;
        this.trainerService = trainerService;
    }

    @GetMapping
    public String list(@RequestParam(required = false) String keyword, Model model) {
        model.addAttribute("classes", classService.search(keyword));
        model.addAttribute("trainerNames", trainerService.trainerNames());
        model.addAttribute("keyword", keyword);
        return "schedule/list";
    }

    @GetMapping("/new")
    public String newForm(Model model) {
        addFormData(model);
        return "schedule/form";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable String id, Model model, RedirectAttributes ra) {
        Optional<FitnessClass> fitnessClass = classService.findById(id);
        if (fitnessClass.isEmpty()) {
            ra.addFlashAttribute("error", "Class not found");
            return "redirect:/classes";
        }
        model.addAttribute("fitnessClass", fitnessClass.get());
        addFormData(model);
        return "schedule/form";
    }

    @PostMapping("/save")
    public String save(@RequestParam(required = false) String id, @RequestParam String type,
                       @RequestParam String name, @RequestParam String trainerId, @RequestParam String day,
                       @RequestParam String startTime, @RequestParam int duration,
                       @RequestParam(required = false, defaultValue = "1") int capacity, RedirectAttributes ra) {
        boolean isNew = id == null || id.isBlank();
        try {
            if (isNew) {
                FitnessClass c = classService.create(type, name, trainerId, day, startTime, duration, capacity);
                ra.addFlashAttribute("message", c.getName() + " scheduled (" + c.getId() + ")");
            } else {
                classService.update(id, type, name, trainerId, day, startTime, duration, capacity);
                ra.addFlashAttribute("message", "Class updated");
            }
            return "redirect:/classes";
        } catch (IllegalArgumentException e) {
            ra.addFlashAttribute("error", e.getMessage());
            return isNew ? "redirect:/classes/new" : "redirect:/classes/edit/" + id;
        }
    }

    @PostMapping("/delete/{id}")
    public String delete(@PathVariable String id, RedirectAttributes ra) {
        if (classService.delete(id)) {
            ra.addFlashAttribute("message", "Class deleted");
        } else {
            ra.addFlashAttribute("error", "Class not found");
        }
        return "redirect:/classes";
    }

    private void addFormData(Model model) {
        model.addAttribute("trainers", trainerService.findAll());
        model.addAttribute("days", ClassService.DAYS);
    }
}
