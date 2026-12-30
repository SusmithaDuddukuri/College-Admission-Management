package com.admission.config;

import com.admission.model.*;
import com.admission.repository.*;
import com.admission.service.UserService;
import com.admission.util.ApplicationStatus;
import com.admission.util.UserRole;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Component
@Profile("!prod")
public class DataInitializer implements CommandLineRunner {

    private final UserService userService;
    private final UserRepository userRepository;
    private final CourseRepository courseRepository;
    private final ApplicationRepository applicationRepository;
    private final ScholarshipRepository scholarshipRepository;

    public DataInitializer(UserService userService,
                           UserRepository userRepository,
                           CourseRepository courseRepository,
                           ApplicationRepository applicationRepository,
                           ScholarshipRepository scholarshipRepository) {
        this.userService = userService;
        this.userRepository = userRepository;
        this.courseRepository = courseRepository;
        this.applicationRepository = applicationRepository;
        this.scholarshipRepository = scholarshipRepository;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return; // already seeded
        }

        // Admin
        userService.createAdmin("System Admin", "admin@college.edu", "admin123");

        // Sample applicants
        User john = userService.register("John Smith", "john.smith@email.com", "password123", "+1 234 567 8900");
        User sarah = userService.register("Sarah Johnson", "sarah.j@email.com", "password123", "+1 234 567 8901");
        User michael = userService.register("Michael Brown", "michael.b@email.com", "password123", "+1 234 567 8902");
        User emily = userService.register("Emily Davis", "emily.d@email.com", "password123", "+1 234 567 8903");
        User david = userService.register("David Wilson", "david.w@email.com", "password123", "+1 234 567 8904");
        User lisa = userService.register("Lisa Anderson", "lisa.a@email.com", "password123", "+1 234 567 8905");

        // Courses
        Course btechCs = courseRepository.save(new Course(
                "B.Tech Computer Science", "BTCS", "4 Years", 50,
                new BigDecimal("125000"), "Undergraduate program in Computer Science and Engineering",
                "10+2 with PCM, minimum 60%"));
        Course bba = courseRepository.save(new Course(
                "BBA", "BBA", "3 Years", 40,
                new BigDecimal("85000"), "Bachelor of Business Administration",
                "10+2 any stream, minimum 50%"));
        Course mscDs = courseRepository.save(new Course(
                "M.Sc Data Science", "MSCDS", "2 Years", 30,
                new BigDecimal("150000"), "Postgraduate program in Data Science",
                "Graduation in Science/Engineering, minimum 55%"));
        Course bcom = courseRepository.save(new Course(
                "B.Com", "BCOM", "3 Years", 60,
                new BigDecimal("55000"), "Bachelor of Commerce",
                "10+2 Commerce preferred"));
        Course btechEc = courseRepository.save(new Course(
                "B.Tech Electronics", "BTEC", "4 Years", 40,
                new BigDecimal("120000"), "Undergraduate program in Electronics Engineering",
                "10+2 with PCM, minimum 60%"));
        Course mba = courseRepository.save(new Course(
                "MBA", "MBA", "2 Years", 35,
                new BigDecimal("200000"), "Master of Business Administration",
                "Graduation any stream, minimum 50%"));

        // Sample applications
        saveApp(john, btechCs, "John Smith", LocalDate.of(2000, 5, 15), "Male",
                "123 Main St, City", "+1 234 567 8900", "john.smith@email.com",
                "10+2 (Science)", 92.5, 15.0, ApplicationStatus.ACCEPTED);
        saveApp(sarah, bba, "Sarah Johnson", LocalDate.of(2001, 3, 20), "Female",
                "456 Oak Ave", "+1 234 567 8901", "sarah.j@email.com",
                "10+2 (Commerce)", 78.0, 10.0, ApplicationStatus.PENDING);
        saveApp(michael, mscDs, "Michael Brown", LocalDate.of(1998, 8, 10), "Male",
                "789 Pine Rd", "+1 234 567 8902", "michael.b@email.com",
                "B.Sc Computer Science", 88.0, 20.0, ApplicationStatus.VERIFIED);
        saveApp(emily, bcom, "Emily Davis", LocalDate.of(2000, 11, 5), "Female",
                "321 Elm St", "+1 234 567 8903", "emily.d@email.com",
                "10+2 (Commerce)", 78.5, 5.0, ApplicationStatus.WAITLISTED);
        saveApp(david, btechEc, "David Wilson", LocalDate.of(1999, 1, 25), "Male",
                "654 Maple Dr", "+1 234 567 8904", "david.w@email.com",
                "10+2 (Science)", 65.0, 0.0, ApplicationStatus.REJECTED);
        saveApp(lisa, mba, "Lisa Anderson", LocalDate.of(1997, 7, 12), "Female",
                "987 Cedar Ln", "+1 234 567 8905", "lisa.a@email.com",
                "BBA", 94.0, 25.0, ApplicationStatus.ENROLLED);

        // Scholarships
        Scholarship s1 = new Scholarship();
        s1.setName("Merit Scholarship");
        s1.setDescription("For top 10% merit list candidates");
        s1.setEligibility("Merit score >= 90");
        s1.setAmount(new BigDecimal("25000"));
        s1.setDeadline(LocalDate.now().plusMonths(2));
        scholarshipRepository.save(s1);

        Scholarship s2 = new Scholarship();
        s2.setName("Need-Based Aid");
        s2.setDescription("Financial assistance for economically weaker students");
        s2.setEligibility("Family income < 3 LPA");
        s2.setAmount(new BigDecimal("40000"));
        s2.setDeadline(LocalDate.now().plusMonths(1));
        scholarshipRepository.save(s2);

        System.out.println(">>> Sample data initialized successfully");
    }

    private void saveApp(User user, Course course, String fullName, LocalDate dob, String gender,
                         String address, String phone, String email, String qualification,
                         double percentage, double extra, ApplicationStatus status) {
        Application app = new Application();
        app.setUser(user);
        app.setCourse(course);
        app.setFullName(fullName);
        app.setDob(dob);
        app.setGender(gender);
        app.setAddress(address);
        app.setPhone(phone);
        app.setEmail(email);
        app.setQualification(qualification);
        app.setPercentage(percentage);
        app.setExtraCurricular(extra);
        app.setStatus(status);
        app.setAppliedAt(LocalDateTime.now().minusDays((long) (Math.random() * 20)));
        app.setScore(percentage * 0.6 + extra * 0.2 + 20); // approximate
        applicationRepository.save(app);
    }
}
