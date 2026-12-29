
package com.admission.repository;

import com.admission.model.Application;
import com.admission.model.User;
import com.admission.util.ApplicationStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ApplicationRepository extends JpaRepository<Application, Long> {

    List<Application> findByUser(User user);

    List<Application> findByUserId(Long userId);

    List<Application> findByCourseId(Long courseId);

    List<Application> findByStatus(ApplicationStatus status);

    long countByStatus(ApplicationStatus status);
    long countByCourseIdAndStatus(Long courseId, ApplicationStatus status);
    List<Application> findByCourseIdAndStatusOrderByIdAsc(
        Long courseId, ApplicationStatus status);

    @Query("SELECT a FROM Application a JOIN FETCH a.course LEFT JOIN FETCH a.user WHERE a.id = :id")
    Optional<Application> findByIdWithDetails(@Param("id") Long id);

    @Query("SELECT DISTINCT a FROM Application a JOIN FETCH a.course")
    List<Application> findAllWithCourse();

    @Query("SELECT a FROM Application a JOIN FETCH a.course WHERE a.user = :user")
    List<Application> findByUserWithCourse(@Param("user") User user);

    @Query("""
        SELECT a FROM Application a
        WHERE a.course.id = :courseId
        AND a.status IN (
            com.admission.util.ApplicationStatus.PENDING,
            com.admission.util.ApplicationStatus.VERIFIED,
            com.admission.util.ApplicationStatus.ACCEPTED,
            com.admission.util.ApplicationStatus.WAITLISTED
        )
        ORDER BY a.percentage DESC
        """)
    List<Application> findEligibleForMeritByCourse(
            @Param("courseId") Long courseId);
}
