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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class WaitlistPromotionServiceTest {

    @Mock
    private ApplicationRepository applicationRepository;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private WaitlistRepository waitlistRepository;

    @Mock
    private MeritListRepository meritListRepository;

    @InjectMocks
    private WaitlistPromotionService waitlistPromotionService;

    private Course course;

    @BeforeEach
    void setUp() {
        course = new Course(
                "Computer Science",
                "CS101",
                "4 Years",
                10,
                new BigDecimal("50000"),
                "Computer Science",
                "10+2"
        );

        lenient().when(courseRepository.findById(1L))
                .thenReturn(Optional.of(course));

        lenient().when(waitlistRepository.findByCourseIdOrderByRankAsc(1L))
                .thenReturn(List.of());

        lenient().when(meritListRepository.findByCourseIdOrderByRankAsc(1L))
                .thenReturn(List.of());

        lenient().when(applicationRepository.countByCourseIdAndStatus(
                1L, ApplicationStatus.ACCEPTED))
                .thenReturn(0L);

        lenient().when(applicationRepository.countByCourseIdAndStatus(
                1L, ApplicationStatus.ENROLLED))
                .thenReturn(0L);
    }

    @Test
    void shouldPromoteNextWaitlistedApplicant() {
        Application applicant = new Application();
        applicant.setId(101L);
        applicant.setFullName("Test Applicant");
        applicant.setStatus(ApplicationStatus.WAITLISTED);

        Waitlist waitlist = new Waitlist();
        waitlist.setApplication(applicant);
        waitlist.setCourse(course);
        waitlist.setRank(1);

        MeritList meritEntry = new MeritList();
        meritEntry.setApplication(applicant);
        meritEntry.setCourse(course);
        meritEntry.setRank(1);
        meritEntry.setStatus("WAITLISTED");

        when(waitlistRepository.findByCourseIdOrderByRankAsc(1L))
                .thenReturn(List.of(waitlist));

        when(meritListRepository.findByCourseIdOrderByRankAsc(1L))
                .thenReturn(List.of(meritEntry));

        when(applicationRepository.save(applicant))
                .thenReturn(applicant);

        when(applicationRepository.countByCourseIdAndStatus(
                1L, ApplicationStatus.ACCEPTED))
                .thenReturn(1L);

        when(applicationRepository.countByCourseIdAndStatus(
                1L, ApplicationStatus.ENROLLED))
                .thenReturn(2L);

        Application promoted =
                waitlistPromotionService.promoteNext(1L);

        assertNotNull(promoted);
        assertEquals(101L, promoted.getId());
        assertEquals(ApplicationStatus.ACCEPTED, promoted.getStatus());
        assertEquals("SELECTED", meritEntry.getStatus());
        assertEquals(7, course.getAvailableSeats());

        verify(applicationRepository).save(applicant);
        verify(meritListRepository).save(meritEntry);
        verify(waitlistRepository).delete(waitlist);
        verify(courseRepository).save(course);
    }

    @Test
    void shouldReturnNullWhenWaitlistIsEmpty() {
        Application promoted =
                waitlistPromotionService.promoteNext(1L);

        assertNull(promoted);
        assertEquals(10, course.getAvailableSeats());

        verify(applicationRepository, never()).save(any(Application.class));
        verify(waitlistRepository, never()).delete(any(Waitlist.class));
        verify(courseRepository).save(course);
    }

    @Test
    void shouldSkipApplicantsWhoAreNotWaitlisted() {
        Application applicant = new Application();
        applicant.setId(102L);
        applicant.setStatus(ApplicationStatus.REJECTED);

        Waitlist waitlist = new Waitlist();
        waitlist.setApplication(applicant);
        waitlist.setCourse(course);

        when(waitlistRepository.findByCourseIdOrderByRankAsc(1L))
                .thenReturn(List.of(waitlist));

        Application promoted =
                waitlistPromotionService.promoteNext(1L);

        assertNull(promoted);
        assertEquals(ApplicationStatus.REJECTED, applicant.getStatus());

        verify(applicationRepository, never()).save(any(Application.class));
        verify(waitlistRepository, never()).delete(any(Waitlist.class));
    }

    @Test
    void shouldSkipNullApplicantAndPromoteNextEligibleApplicant() {
        Waitlist invalidEntry = new Waitlist();
        invalidEntry.setApplication(null);

        Application applicant = new Application();
        applicant.setId(103L);
        applicant.setStatus(ApplicationStatus.WAITLISTED);

        Waitlist validEntry = new Waitlist();
        validEntry.setApplication(applicant);
        validEntry.setCourse(course);
        validEntry.setRank(2);

        when(waitlistRepository.findByCourseIdOrderByRankAsc(1L))
                .thenReturn(List.of(invalidEntry, validEntry));

        when(applicationRepository.save(applicant))
                .thenReturn(applicant);

        Application promoted =
                waitlistPromotionService.promoteNext(1L);

        assertNotNull(promoted);
        assertEquals(103L, promoted.getId());
        assertEquals(ApplicationStatus.ACCEPTED, promoted.getStatus());

        verify(waitlistRepository).delete(validEntry);
        verify(waitlistRepository, never()).delete(invalidEntry);
    }

    @Test
    void shouldThrowExceptionWhenCourseDoesNotExist() {
        when(courseRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> waitlistPromotionService.promoteNext(99L)
        );

        verify(waitlistRepository, never())
                .findByCourseIdOrderByRankAsc(99L);

        verify(courseRepository, never()).save(any(Course.class));
    }
}