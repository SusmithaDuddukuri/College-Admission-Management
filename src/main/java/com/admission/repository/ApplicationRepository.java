package com.admission.repository;

import com.admission.model.Application;
import com.admission.model.User;
import com.admission.util.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import java.util.List;

public interface ApplicationRepository extends JpaRepository<Application, Long> {
    List<Application> findByUser(User user);
    List<Application> findByUserId(Long userId);
    List<Application> findByCourseId(Long courseId);
    List<Application> findByStatus(ApplicationStatus status);
    long countByStatus(ApplicationStatus status);

    @Query("SELECT a FROM Application a WHERE a.course.id = :courseId AND a.status IN ('VERIFIED', 'ACCEPTED', 'PENDING') ORDER BY a.percentage DESC")
    List<Application> findEligibleForMeritByCourse(Long courseId);
}
