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

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;

import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.ArgumentCaptor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class MeritListServiceTest {

    @Mock
    private MeritListRepository meritListRepository;

    @Mock
    private WaitlistRepository waitlistRepository;

    @Mock
    private ApplicationService applicationService;

    @Mock
    private CourseRepository courseRepository;

    @Mock
    private ScoreCalculator scoreCalculator;

    @InjectMocks
    private MeritListService meritListService;

    private Course course;

    @BeforeEach
    void setUp() {
        course = new Course(
                "Computer Science",
                "CS101",
                "4 Years",
                2,
                new BigDecimal("50000"),
                "Computer Science",
                "10+2"
        );

        lenient().when(courseRepository.findById(1L))
                .thenReturn(Optional.of(course));

        lenient().when(applicationService.countByCourseIdAndStatus(
                1L, ApplicationStatus.ENROLLED))
                .thenReturn(0L);

        lenient().when(applicationService.findEligibleForMerit(1L))
                .thenReturn(new ArrayList<>());

        lenient().when(meritListRepository.findByCourseIdOrderByRankAsc(1L))
                .thenReturn(new ArrayList<>());

        lenient().when(waitlistRepository.findByCourseIdOrderByRankAsc(1L))
                .thenReturn(new ArrayList<>());
    }

    @Test
    void shouldGenerateMeritListAndSelectApplicants() {
        Application first = createApplication(1L, 80.0);
        Application second = createApplication(2L, 70.0);

        when(applicationService.findEligibleForMerit(1L))
                .thenReturn(new ArrayList<>(List.of(first, second)));

        when(scoreCalculator.calculate(first)).thenReturn(90.0);
        when(scoreCalculator.calculate(second)).thenReturn(80.0);

        List<MeritList> result = meritListService.generateForCourse(1L);

        assertNotNull(result);

        assertEquals(ApplicationStatus.ACCEPTED, first.getStatus());
        assertEquals(ApplicationStatus.ACCEPTED, second.getStatus());

        assertEquals(0, course.getAvailableSeats());

        verify(meritListRepository).deleteByCourseId(1L);
        verify(waitlistRepository).deleteByCourseId(1L);

        verify(applicationService, times(2)).save(any(Application.class));
        verify(meritListRepository, times(2)).save(any(MeritList.class));
        verify(courseRepository).save(course);
    }

    @Test
    void shouldCreateWaitlistWhenApplicantsExceedAvailableSeats() {
        Application first = createApplication(1L, 90.0);
        Application second = createApplication(2L, 80.0);
        Application third = createApplication(3L, 70.0);

        when(applicationService.findEligibleForMerit(1L))
                .thenReturn(new ArrayList<>(List.of(first, second, third)));

        when(scoreCalculator.calculate(first)).thenReturn(95.0);
        when(scoreCalculator.calculate(second)).thenReturn(85.0);
        when(scoreCalculator.calculate(third)).thenReturn(75.0);

        meritListService.generateForCourse(1L);

        assertEquals(ApplicationStatus.ACCEPTED, first.getStatus());
        assertEquals(ApplicationStatus.ACCEPTED, second.getStatus());
        assertEquals(ApplicationStatus.WAITLISTED, third.getStatus());

        ArgumentCaptor<Waitlist> captor =
                ArgumentCaptor.forClass(Waitlist.class);

        verify(waitlistRepository).save(captor.capture());

        Waitlist savedWaitlist = captor.getValue();

        assertEquals(third, savedWaitlist.getApplication());
        assertEquals(course, savedWaitlist.getCourse());
        assertEquals(1, savedWaitlist.getRank());

        assertEquals(0, course.getAvailableSeats());
    }

    @Test
    void shouldRankApplicantsByScoreThenPercentage() {
        Application first = createApplication(1L, 80.0);
        Application second = createApplication(2L, 90.0);
        Application third = createApplication(3L, 70.0);

        when(applicationService.findEligibleForMerit(1L))
                .thenReturn(new ArrayList<>(List.of(first, second, third)));

        when(scoreCalculator.calculate(first)).thenReturn(85.0);
        when(scoreCalculator.calculate(second)).thenReturn(85.0);
        when(scoreCalculator.calculate(third)).thenReturn(75.0);

        meritListService.generateForCourse(1L);

        ArgumentCaptor<MeritList> captor =
                ArgumentCaptor.forClass(MeritList.class);

        verify(meritListRepository, times(3)).save(captor.capture());

        List<MeritList> savedEntries = captor.getAllValues();

        assertEquals(second, savedEntries.get(0).getApplication());
        assertEquals(first, savedEntries.get(1).getApplication());
        assertEquals(third, savedEntries.get(2).getApplication());

        assertEquals(1, savedEntries.get(0).getRank());
        assertEquals(2, savedEntries.get(1).getRank());
        assertEquals(3, savedEntries.get(2).getRank());
    }

    @Test
    void shouldReserveSeatsForAlreadyEnrolledApplicants() {
        course.setTotalSeats(5);

        Application first = createApplication(1L, 90.0);
        Application second = createApplication(2L, 80.0);
        Application third = createApplication(3L, 70.0);

        when(applicationService.countByCourseIdAndStatus(
                1L, ApplicationStatus.ENROLLED))
                .thenReturn(2L);

        when(applicationService.findEligibleForMerit(1L))
                .thenReturn(new ArrayList<>(List.of(first, second, third)));

        when(scoreCalculator.calculate(first)).thenReturn(95.0);
        when(scoreCalculator.calculate(second)).thenReturn(85.0);
        when(scoreCalculator.calculate(third)).thenReturn(75.0);

        meritListService.generateForCourse(1L);

        assertEquals(ApplicationStatus.ACCEPTED, first.getStatus());
        assertEquals(ApplicationStatus.ACCEPTED, second.getStatus());
        assertEquals(ApplicationStatus.ACCEPTED, third.getStatus());

        assertEquals(0, course.getAvailableSeats());

        verify(waitlistRepository, never()).save(any(Waitlist.class));
    }

    @Test
    void shouldReturnEmptyListWhenNoEligibleApplicantsExist() {
        when(applicationService.findEligibleForMerit(1L))
                .thenReturn(new ArrayList<>());

        List<MeritList> result = meritListService.generateForCourse(1L);

        assertNotNull(result);
        assertTrue(result.isEmpty());
        assertEquals(2, course.getAvailableSeats());

        verify(applicationService, never()).save(any(Application.class));
        verify(waitlistRepository, never()).save(any(Waitlist.class));
    }

    @Test
    void shouldThrowExceptionWhenCourseDoesNotExist() {
        when(courseRepository.findById(99L))
                .thenReturn(Optional.empty());

        assertThrows(
                IllegalArgumentException.class,
                () -> meritListService.generateForCourse(99L)
        );

        verify(meritListRepository, never()).deleteByCourseId(99L);
        verify(waitlistRepository, never()).deleteByCourseId(99L);
    }

    private Application createApplication(Long id, Double percentage) {
        Application application = new Application();
        application.setId(id);
        application.setFullName("Applicant " + id);
        application.setPercentage(percentage);
        application.setStatus(ApplicationStatus.PENDING);
        return application;
    }
}