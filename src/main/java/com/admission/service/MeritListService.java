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
import java.util.stream.Collectors;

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
                .orElseThrow(() -> new IllegalArgumentException("Course not found"));

        // Clear previous merit list & waitlist for this course
        meritListRepository.deleteByCourseId(courseId);
        waitlistRepository.deleteByCourseId(courseId);

        List<Application> apps = applicationService.findEligibleForMerit(courseId);

        // Recalculate scores and sort
        apps.forEach(a -> a.setScore(scoreCalculator.calculate(a)));
        apps.sort(Comparator.comparing(Application::getScore, Comparator.nullsLast(Comparator.reverseOrder())));

        int seats = course.getTotalSeats() != null ? course.getTotalSeats() : 0;
        int rank = 1;
        int waitRank = 1;

        for (Application app : apps) {
            MeritList entry = new MeritList();
            entry.setApplication(app);
            entry.setCourse(course);
            entry.setScore(app.getScore());
            entry.setGeneratedAt(LocalDateTime.now());

            if (rank <= seats) {
                entry.setRank(rank);
                entry.setStatus("SELECTED");
                app.setStatus(ApplicationStatus.ACCEPTED);
                rank++;
            } else {
                entry.setRank(rank);
                entry.setStatus("WAITLISTED");
                app.setStatus(ApplicationStatus.WAITLISTED);

                Waitlist wl = new Waitlist();
                wl.setApplication(app);
                wl.setCourse(course);
                wl.setRank(waitRank++);
                waitlistRepository.save(wl);
                rank++;
            }
            applicationService.save(app);
            meritListRepository.save(entry);
        }

        // Update available seats
        int selected = Math.min(seats, apps.size());
        course.setAvailableSeats(Math.max(0, seats - selected));
        courseRepository.save(course);

        return meritListRepository.findByCourseIdOrderByRankAsc(courseId);
    }

    public List<Waitlist> getWaitlist(Long courseId) {
        return waitlistRepository.findByCourseIdOrderByRankAsc(courseId);
    }
}
