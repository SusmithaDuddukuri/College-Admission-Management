package com.admission;

import com.admission.util.ScoreCalculator;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import com.admission.model.Application;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
class AdmissionApplicationTests {

    @Autowired
    private ScoreCalculator scoreCalculator;

    @Test
    void contextLoads() {
    }

    @Test
    void scoreCalculatorWorks() {
        Application app = new Application();
        app.setQualification("10+2 (Science)");
        app.setPercentage(90.0);
        app.setExtraCurricular(20.0);
        double score = scoreCalculator.calculate(app);
        assertTrue(score > 0 && score <= 100);
    }
}
