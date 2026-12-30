
package com.admission.service;

import com.admission.model.Application;
import com.admission.model.Course;
import com.admission.model.MeritList;
import com.admission.model.Waitlist;
import com.admission.repository.ApplicationRepository;
import com.admission.repository.CourseRepository;
import com.admission.repository.MeritListRepository;
import com.admission.repository.WaitlistRepository;
import com.admission.util.ApplicationStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class WaitlistPromotionService {

    private final ApplicationRepository applicationRepository;
    private final CourseRepository courseRepository;
    private final WaitlistRepository waitlistRepository;
    private final MeritListRepository meritListRepository;

    public WaitlistPromotionService(
            ApplicationRepository applicationRepository,
            CourseRepository courseRepository,
            WaitlistRepository waitlistRepository,
            MeritListRepository meritListRepository) {

        this.applicationRepository = applicationRepository;
        this.courseRepository = courseRepository;
        this.waitlistRepository = waitlistRepository;
        this.meritListRepository = meritListRepository;
    }

    @Transactional
    public Application promoteNext(Long courseId) {

        Course course = courseRepository.findById(courseId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Course not found"));

        List<Waitlist> entries =
                waitlistRepository.findByCourseIdOrderByRankAsc(courseId);

        Application promoted = null;

        for (Waitlist entry : entries) {

            Application candidate = entry.getApplication();

            if (candidate != null
                    && candidate.getStatus() == ApplicationStatus.WAITLISTED) {

                candidate.setStatus(ApplicationStatus.ACCEPTED);
                promoted = applicationRepository.save(candidate);

                // Update the existing merit-list record.
                List<MeritList> meritEntries =
                        meritListRepository.findByCourseIdOrderByRankAsc(courseId);

                for (MeritList meritEntry : meritEntries) {
                    if (meritEntry.getApplication().getId()
                            .equals(candidate.getId())) {

                        meritEntry.setStatus("SELECTED");
                        meritListRepository.save(meritEntry);
                        break;
                    }
                }

                // Remove the promoted applicant from the waitlist.
                waitlistRepository.delete(entry);
                break;
            }
        }

        // Recalculate available seats using accepted and enrolled applicants.
        long accepted = applicationRepository.countByCourseIdAndStatus(
                courseId, ApplicationStatus.ACCEPTED);

        long enrolled = applicationRepository.countByCourseIdAndStatus(
                courseId, ApplicationStatus.ENROLLED);

        int totalSeats = course.getTotalSeats() == null
                ? 0 : Math.max(0, course.getTotalSeats());

        long occupiedSeats = accepted + enrolled;

        int availableSeats = (int) Math.max(
                0, totalSeats - occupiedSeats);

        course.setAvailableSeats(availableSeats);
        courseRepository.save(course);

        return promoted;
    }
}
