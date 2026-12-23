package com.admission.util;

import com.admission.model.Application;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Merit score calculation logic.
 * Score = (qualificationWeight * qualScore) + (percentageWeight * percentage) + (extraCurricularWeight * extra)
 * Qualification mapping: 10+2 / Intermediate = 70, Diploma = 80, Graduation = 90, Post-Grad = 100 (normalized to 100)
 */
@Component
public class ScoreCalculator {

    @Value("${app.merit.score-weights.qualification:40}")
    private double qualificationWeight;

    @Value("${app.merit.score-weights.percentage:40}")
    private double percentageWeight;

    @Value("${app.merit.score-weights.extra-curricular:20}")
    private double extraCurricularWeight;

    public double calculate(Application app) {
        double qualScore = mapQualification(app.getQualification());
        double percentage = app.getPercentage() != null ? app.getPercentage() : 0.0;
        double extra = app.getExtraCurricular() != null ? app.getExtraCurricular() : 0.0;

        // Normalize weights to sum 100
        double totalWeight = qualificationWeight + percentageWeight + extraCurricularWeight;
        double qW = qualificationWeight / totalWeight * 100;
        double pW = percentageWeight / totalWeight * 100;
        double eW = extraCurricularWeight / totalWeight * 100;

        double score = (qW * qualScore / 100.0) + (pW * percentage / 100.0) + (eW * Math.min(extra, 100) / 100.0);
        return Math.round(score * 100.0) / 100.0;
    }

    private double mapQualification(String qualification) {
        if (qualification == null) return 50.0;
        String q = qualification.toLowerCase();
        if (q.contains("post") || q.contains("master") || q.contains("m.sc") || q.contains("mba") || q.contains("m.tech")) {
            return 100.0;
        } else if (q.contains("graduat") || q.contains("b.tech") || q.contains("b.sc") || q.contains("bba") || q.contains("b.com") || q.contains("bachelor")) {
            return 90.0;
        } else if (q.contains("diploma")) {
            return 80.0;
        } else if (q.contains("10+2") || q.contains("intermediate") || q.contains("hsc") || q.contains("12th")) {
            return 70.0;
        }
        return 60.0;
    }
}
