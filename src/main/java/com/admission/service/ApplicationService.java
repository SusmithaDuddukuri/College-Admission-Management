package com.admission.service;

import com.admission.model.Application;
import com.admission.model.User;
import com.admission.repository.ApplicationRepository;
import com.admission.util.ApplicationStatus;
import com.admission.util.ScoreCalculator;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class ApplicationService {

    private final ApplicationRepository applicationRepository;
    private final ScoreCalculator scoreCalculator;

    public ApplicationService(ApplicationRepository applicationRepository, ScoreCalculator scoreCalculator) {
        this.applicationRepository = applicationRepository;
        this.scoreCalculator = scoreCalculator;
    }

    @Transactional(readOnly = true)
    public List<Application> findAll() {
        return applicationRepository.findAllWithCourse();
    }

    @Transactional(readOnly = true)
    public Optional<Application> findById(Long id) {
        return applicationRepository.findByIdWithDetails(id);
    }

    @Transactional(readOnly = true)
    public List<Application> findByUser(User user) {
        return applicationRepository.findByUserWithCourse(user);
    }

    public List<Application> findByUserId(Long userId) {
        return applicationRepository.findByUserId(userId);
    }

    public List<Application> findByStatus(ApplicationStatus status) {
        return applicationRepository.findByStatus(status);
    }

    public long count() {
        return applicationRepository.count();
    }

    public long countByStatus(ApplicationStatus status) {
        return applicationRepository.countByStatus(status);
    }

    public long countByCourseIdAndStatus(Long courseId, ApplicationStatus status) {
        return applicationRepository.countByCourseIdAndStatus(courseId, status);
    }

    @Transactional(readOnly = true)
    public List<Application> findByCourseIdAndStatus(Long courseId, ApplicationStatus status) {
        return applicationRepository.findByCourseIdAndStatusOrderByIdAsc(courseId, status);
    }

    @Transactional
    public Application submit(Application application) {
        application.setScore(scoreCalculator.calculate(application));
        application.setStatus(ApplicationStatus.PENDING);
        return applicationRepository.save(application);
    }

    @Transactional
    public Application updateStatus(Long id, ApplicationStatus status) {
        Application app = applicationRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Application not found:"+id));
        app.setStatus(status);
        return applicationRepository.save(app);
    }

    @Transactional
    public Application save(Application application) {
        if (application.getScore() == null) {
            application.setScore(scoreCalculator.calculate(application));
        }
        return applicationRepository.save(application);
    }

    public List<Application> findEligibleForMerit(Long courseId) {
        return applicationRepository.findEligibleForMeritByCourse(courseId);
    }
}