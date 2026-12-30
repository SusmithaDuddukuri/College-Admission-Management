package com.admission;

import com.admission.util.ScoreCalculator;
import com.admission.model.Application;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AdmissionApplicationTests {

    @Autowired
    private ScoreCalculator scoreCalculator;

    private Application application;

    @BeforeEach
    void setUp() {
        application = new Application();
    }

    @Test
    void contextLoads() {
    }

    @Test
    void scoreCalculatorWorks() {
        application.setQualification("10+2 (Science)");
        application.setPercentage(90.0);
        application.setExtraCurricular(20.0);

        double score = scoreCalculator.calculate(application);

        assertTrue(score > 0 && score <= 100);
    }

    @Test
    void postGraduationGetsHigherQualificationScore() {
        application.setQualification("Post Graduation");
        application.setPercentage(90.0);
        application.setExtraCurricular(20.0);

        double score = scoreCalculator.calculate(application);

        assertEquals(80.0, score);
    }

    @Test
    void graduationScoreIsCalculatedCorrectly() {
        application.setQualification("Graduation");
        application.setPercentage(80.0);
        application.setExtraCurricular(50.0);

        double score = scoreCalculator.calculate(application);

        assertEquals(78.0, score);
    }

    @Test
    void diplomaScoreIsCalculatedCorrectly() {
        application.setQualification("Diploma");
        application.setPercentage(80.0);
        application.setExtraCurricular(50.0);

        double score = scoreCalculator.calculate(application);

        assertEquals(74.0, score);
    }

    @Test
    void intermediateScoreIsCalculatedCorrectly() {
        application.setQualification("Intermediate");
        application.setPercentage(80.0);
        application.setExtraCurricular(50.0);

        double score = scoreCalculator.calculate(application);

        assertEquals(70.0, score);
    }

    @Test
    void nullQualificationUsesDefaultQualificationScore() {
        application.setQualification(null);
        application.setPercentage(100.0);
        application.setExtraCurricular(100.0);

        double score = scoreCalculator.calculate(application);

        assertEquals(80.0, score);
    }

    @Test
    void nullPercentageAndExtraCurricularAreHandled() {
        application.setQualification("Graduation");
        application.setPercentage(null);
        application.setExtraCurricular(null);

        double score = scoreCalculator.calculate(application);

        assertEquals(36.0, score);
    }

    @Test
    void extraCurricularScoreAbove100IsCapped() {
        application.setQualification("Graduation");
        application.setPercentage(100.0);
        application.setExtraCurricular(150.0);

        double score = scoreCalculator.calculate(application);

        assertEquals(96.0, score);
    }

    @Test
    void zeroScoresAreHandled() {
        application.setQualification("Intermediate");
        application.setPercentage(0.0);
        application.setExtraCurricular(0.0);

        double score = scoreCalculator.calculate(application);

        assertEquals(28.0, score);
    }

    @Test
    void scoreIsRoundedToTwoDecimalPlaces() {
        application.setQualification("Diploma");
        application.setPercentage(83.33);
        application.setExtraCurricular(47.77);

        double score = scoreCalculator.calculate(application);

        assertEquals(74.89, score);
    }
}