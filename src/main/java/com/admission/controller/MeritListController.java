package com.admission.controller;

import com.admission.model.MeritList;
import com.admission.service.CourseService;
import com.admission.service.MeritListService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.List;

@Controller
@RequestMapping("/merit-list")
public class MeritListController {

    private final MeritListService meritListService;
    private final CourseService courseService;

    public MeritListController(MeritListService meritListService, CourseService courseService) {
        this.meritListService = meritListService;
        this.courseService = courseService;
    }

    @GetMapping
    public String selectCourse(Model model) {
        model.addAttribute("courses", courseService.findAll());
        return "merit-list/generate";
    }

    @GetMapping("/{courseId}")
    public String view(@PathVariable Long courseId, Model model) {
        List<MeritList> list = meritListService.findByCourse(courseId);
        model.addAttribute("meritList", list);
        model.addAttribute("course", courseService.findById(courseId).orElse(null));
        model.addAttribute("waitlist", meritListService.getWaitlist(courseId));
        return "merit-list/list";
    }

    @PostMapping("/generate/{courseId}")
    public String generate(@PathVariable Long courseId, RedirectAttributes ra) {
        List<MeritList> list = meritListService.generateForCourse(courseId);
        ra.addFlashAttribute("message", "Merit list generated with " + list.size() + " entries");
        return "redirect:/merit-list/" + courseId;
    }
}
