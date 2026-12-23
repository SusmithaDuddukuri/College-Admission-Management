package com.admission.controller;

import com.admission.model.Course;
import com.admission.service.CourseService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;

@Controller
@RequestMapping("/courses")
public class CourseController {

    private final CourseService courseService;

    public CourseController(CourseService courseService) {
        this.courseService = courseService;
    }

    @GetMapping
    public String list(Model model) {
        model.addAttribute("courses", courseService.findAll());
        return "courses/list";
    }

    @GetMapping("/{id}")
    public String detail(@PathVariable Long id, Model model) {
        Course course = courseService.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Course not found"));
        model.addAttribute("course", course);
        return "courses/detail";
    }

    @PostMapping("/save")
    public String save(@RequestParam(required = false) Long id,
                       @RequestParam String name,
                       @RequestParam String code,
                       @RequestParam(required = false) String duration,
                       @RequestParam Integer totalSeats,
                       @RequestParam BigDecimal fee,
                       @RequestParam(required = false) String description,
                       @RequestParam(required = false) String eligibility,
                       RedirectAttributes ra) {
        Course course = id != null
                ? courseService.findById(id).orElse(new Course())
                : new Course();
        course.setName(name);
        course.setCode(code);
        course.setDuration(duration);
        course.setTotalSeats(totalSeats);
        if (course.getAvailableSeats() == null || id == null) {
            course.setAvailableSeats(totalSeats);
        }
        course.setFee(fee);
        course.setDescription(description);
        course.setEligibility(eligibility);
        courseService.save(course);
        ra.addFlashAttribute("message", "Course saved successfully");
        return "redirect:/admin/dashboard";
    }
}
