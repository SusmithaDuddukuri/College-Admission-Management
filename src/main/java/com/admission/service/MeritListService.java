
package com.admission.service;

import com.admission.model.Application;
import com.admission.model.Course;
import com.admission.model.MeritList;
import com.admission.model.Waitlist;
import com.admission.repository.CourseRepository;
import com.admission.repository.MeritListRepository;
import com.admission.repository.WaitlistRepository;
import com.admission.util.ApplicationStatus;
import com.admission.util.ScoreCalculator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.List;

@Service
public class MeritListService {

    private final MeritListRepository meritListRepository;
    private final WaitlistRepository waitlistRepository;
    private final ApplicationService applicationService;
    private final CourseRepository courseRepository;
    private final ScoreCalculator scoreCalculator;

    public MeritListService(MeritListRepository meritListRepository,
                            WaitlistRepository waitlistRepository,
                            ApplicationService applicationService,
                            CourseRepository courseRepository,
                            ScoreCalculator scoreCalculator) {
        this.meritListRepository = meritListRepository;
        this.waitlistRepository = waitlistRepository;
        this.applicationService = applicationService;
        this.courseRepository = courseRepository;
        this.scoreCalculator = scoreCalculator;
    }

    public List<MeritList> findByCourse(Long courseId) {
        return meritListRepository.findByCourseIdOrderByRankAsc(courseId);
    }

    @Transactional
    public List<MeritList> generateForCourse(Long courseId) {

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Course not found"));

        int totalSeats = course.getTotalSeats() != null
                ? Math.max(0, course.getTotalSeats())
                : 0;

        // Reserve seats for applicants who have already enrolled.
        long enrolledCount = applicationService.countByCourseIdAndStatus(
                courseId, ApplicationStatus.ENROLLED);

        int remainingSeats = Math.max(
                0, totalSeats - (int) Math.min(enrolledCount, Integer.MAX_VALUE));

        // Remove previous merit list and waitlist entries.
        meritListRepository.deleteByCourseId(courseId);
        waitlistRepository.deleteByCourseId(courseId);

        // Retrieve eligible applicants, excluding rejected and enrolled applicants.
        List<Application> applications =
                applicationService.findEligibleForMerit(courseId);

        // Recalculate merit scores.
        applications.forEach(application ->
                application.setScore(scoreCalculator.calculate(application)));

        // Sort by merit score, then percentage, then application ID.
        applications.sort(
                Comparator.comparing(
                        Application::getScore,
                        Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(
                        Application::getPercentage,
                        Comparator.nullsLast(Comparator.reverseOrder()))
                .thenComparing(Application::getId)
        );

        int selectedCount = 0;
        int waitlistRank = 1;
        int overallRank = 1;

        LocalDateTime generatedAt = LocalDateTime.now();

        for (Application application : applications) {

            MeritList entry = new MeritList();
            entry.setApplication(application);
            entry.setCourse(course);
            entry.setScore(application.getScore());
            entry.setRank(overallRank++);
            entry.setGeneratedAt(generatedAt);

            if (selectedCount < remainingSeats) {

                entry.setStatus("SELECTED");
                application.setStatus(ApplicationStatus.ACCEPTED);
                selectedCount++;

            } else {

                entry.setStatus("WAITLISTED");
                application.setStatus(ApplicationStatus.WAITLISTED);

                Waitlist waitlist = new Waitlist();
                waitlist.setApplication(application);
                waitlist.setCourse(course);
                waitlist.setRank(waitlistRank++);

                waitlistRepository.save(waitlist);
            }

            applicationService.save(application);
            meritListRepository.save(entry);
        }

        // Update seats remaining after enrolled and newly selected applicants.
        int availableSeats = Math.max(
                0, totalSeats - (int) Math.min(
                        enrolledCount + selectedCount, Integer.MAX_VALUE));

        course.setAvailableSeats(availableSeats);
        courseRepository.save(course);

        return meritListRepository.findByCourseIdOrderByRankAsc(courseId);
    }

    public List<Waitlist> getWaitlist(Long courseId) {
        return waitlistRepository.findByCourseIdOrderByRankAsc(courseId);
    }
}
