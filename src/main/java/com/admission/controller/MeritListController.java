
package com.admission.controller;

import com.admission.model.Application;
import com.admission.model.MeritList;
import com.admission.service.ApplicationService;
import com.admission.service.CourseService;
import com.admission.service.MeritListService;
import com.admission.util.ApplicationStatus;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.io.PrintWriter;
import java.util.List;

@Controller
@RequestMapping("/merit-list")
public class MeritListController {

    private final MeritListService meritListService;
    private final CourseService courseService;
    private final ApplicationService applicationService;

    public MeritListController(MeritListService meritListService,
                               CourseService courseService,
                               ApplicationService applicationService) {
        this.meritListService = meritListService;
        this.courseService = courseService;
        this.applicationService = applicationService;
    }

    @GetMapping
    public String selectCourse(Model model) {
        model.addAttribute("courses", courseService.findAll());
        return "merit-list/generate";
    }

    @GetMapping("/{courseId}")
    public String view(@PathVariable Long courseId, Model model) {

        model.addAttribute("meritList",
                meritListService.findByCourse(courseId));

        model.addAttribute("course",
                courseService.findById(courseId).orElse(null));

        model.addAttribute("waitlist",
                meritListService.getWaitlist(courseId));

        List<Application> enrolledApplicants =
                applicationService.findByCourseIdAndStatus(
                        courseId, ApplicationStatus.ENROLLED);

        model.addAttribute("enrolledApplicants", enrolledApplicants);

        return "merit-list/list";
    }

    @PostMapping("/generate/{courseId}")
    public String generate(@PathVariable Long courseId,
                           RedirectAttributes ra) {
        try {
            List<MeritList> list =
                    meritListService.generateForCourse(courseId);

            ra.addFlashAttribute("message",
                    "Merit list generated with " + list.size() + " entries");

        } catch (Exception e) {
            ra.addFlashAttribute("error",
                    "Generate failed: " + e.getMessage());
        }

        return "redirect:/merit-list/" + courseId;
    }

    @GetMapping("/{courseId}/export")
    public void exportCsv(@PathVariable Long courseId,
                          HttpServletResponse response) throws Exception {

        List<MeritList> list =
                meritListService.findByCourse(courseId);

        response.setContentType("text/csv; charset=UTF-8");
        response.setHeader("Content-Disposition",
                "attachment; filename=merit_list_course_" + courseId + ".csv");

        PrintWriter writer = response.getWriter();
        writer.println("Rank,Applicant,Score,Status,Percentage");

        for (MeritList m : list) {

            String name = m.getApplication() != null
                    && m.getApplication().getFullName() != null
                    ? m.getApplication().getFullName().replace(",", " ")
                    : "";

            double score = m.getScore() != null ? m.getScore() : 0;
            String status = m.getStatus() != null ? m.getStatus() : "";

            double percentage =
                    m.getApplication() != null
                    && m.getApplication().getPercentage() != null
                    ? m.getApplication().getPercentage()
                    : 0;

            int rank = m.getRank() != null ? m.getRank() : 0;

            writer.printf("%d,%s,%.2f,%s,%.2f%n",
                    rank, name, score, status, percentage);
        }

        writer.flush();
    }
}
