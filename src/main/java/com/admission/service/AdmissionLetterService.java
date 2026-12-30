
package com.admission.service;

import com.admission.model.AdmissionLetter;
import com.admission.model.Application;
import com.admission.repository.AdmissionLetterRepository;
import com.admission.util.ApplicationStatus;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.PdfWriter;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Optional;
import java.util.UUID;

@Service
public class AdmissionLetterService {

    private final AdmissionLetterRepository letterRepository;
    private final ApplicationService applicationService;

    @Value("${app.upload.dir:./uploads}")
    private String uploadDir;

    public AdmissionLetterService(
            AdmissionLetterRepository letterRepository,
            ApplicationService applicationService) {

        this.letterRepository = letterRepository;
        this.applicationService = applicationService;
    }

    // Find existing admission letter
    public Optional<AdmissionLetter> findByApplicationId(
            Long applicationId) {

        return letterRepository.findByApplicationId(applicationId);
    }

    // Generate admission letter PDF
    @Transactional
    public AdmissionLetter generate(Long applicationId)
            throws Exception {

        Application app = applicationService.findById(applicationId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Application not found"));

        // Validate application status
        if (app.getStatus() != ApplicationStatus.ACCEPTED
                && app.getStatus() != ApplicationStatus.ENROLLED) {

            throw new IllegalStateException(
                    "Admission letter only for Accepted/Enrolled applicants");
        }

        // Validate course
        if (app.getCourse() == null) {
            throw new IllegalStateException(
                    "Cannot generate admission letter without an assigned course.");
        }

        // Return existing letter if already generated
        Optional<AdmissionLetter> existing =
                letterRepository.findByApplicationId(applicationId);

        if (existing.isPresent()) {
            return existing.get();
        }

        // Create admission letter directory
        Path dir = Paths.get(uploadDir, "letters");

        Files.createDirectories(dir);

        // Generate unique filename
        String fileName = "admission_letter_"
                + applicationId + "_"
                + UUID.randomUUID().toString().substring(0, 8)
                + ".pdf";

        Path filePath = dir.resolve(fileName);

        LocalDateTime generatedAt = LocalDateTime.now();

        try {

            Document pdf = new Document(
                    PageSize.A4,
                    50, 50, 50, 50);

            // Keep the output stream open until the PDF document closes.
            try (FileOutputStream output =
                         new FileOutputStream(filePath.toFile())) {

                PdfWriter.getInstance(pdf, output);

                pdf.open();

                try {

                    Font titleFont = FontFactory.getFont(
                            FontFactory.HELVETICA_BOLD,
                            18,
                            BaseColor.DARK_GRAY);

                    Font headingFont = FontFactory.getFont(
                            FontFactory.HELVETICA_BOLD,
                            12);

                    Font normalFont = FontFactory.getFont(
                            FontFactory.HELVETICA,
                            11);

                    Font smallFont = FontFactory.getFont(
                            FontFactory.HELVETICA,
                            9,
                            BaseColor.GRAY);

                    // Title
                    Paragraph title = new Paragraph(
                            "COLLEGE ADMISSION LETTER",
                            titleFont);

                    title.setAlignment(Element.ALIGN_CENTER);
                    title.setSpacingAfter(5);

                    pdf.add(title);

                    // Subtitle
                    Paragraph sub = new Paragraph(
                            "Data Alcott Systems - Higher Education Administration",
                            smallFont);

                    sub.setAlignment(Element.ALIGN_CENTER);
                    sub.setSpacingAfter(20);

                    pdf.add(sub);

                    // Date
                    pdf.add(new Paragraph(
                            "Date: " + generatedAt.format(
                                    DateTimeFormatter.ofPattern("dd MMM yyyy")),
                            normalFont));

                    pdf.add(Chunk.NEWLINE);

                    // Applicant greeting
                    String applicantName =
                            app.getFullName() != null
                                    ? app.getFullName()
                                    : "Applicant";

                    pdf.add(new Paragraph(
                            "Dear " + applicantName + ",",
                            normalFont));

                    pdf.add(Chunk.NEWLINE);

                    // Admission confirmation
                    pdf.add(new Paragraph(
                            "We are pleased to inform you that you have been selected for admission to the following program:",
                            normalFont));

                    pdf.add(Chunk.NEWLINE);

                    // Course information
                    pdf.add(new Paragraph(
                            "Course: "
                                    + app.getCourse().getName()
                                    + " ("
                                    + app.getCourse().getCode()
                                    + ")",
                            headingFont));

                    pdf.add(new Paragraph(
                            "Application ID: " + app.getId(),
                            normalFont));

                    pdf.add(new Paragraph(
                            "Merit Score: "
                                    + (app.getScore() != null
                                    ? app.getScore()
                                    : "N/A"),
                            normalFont));

                    pdf.add(new Paragraph(
                            "Status: " + app.getStatus(),
                            normalFont));

                    pdf.add(Chunk.NEWLINE);

                    // Admission instructions
                    pdf.add(new Paragraph(
                            "Please complete the fee payment and submit required documents within 15 days of receiving this letter to confirm your seat.",
                            normalFont));

                    pdf.add(Chunk.NEWLINE);

                    pdf.add(new Paragraph(
                            "Congratulations and welcome to our institution!",
                            normalFont));

                    pdf.add(Chunk.NEWLINE);
                    pdf.add(Chunk.NEWLINE);

                    pdf.add(new Paragraph(
                            "_________________________",
                            normalFont));

                    pdf.add(new Paragraph(
                            "Admission Officer",
                            normalFont));

                    pdf.add(new Paragraph(
                            "College Admission Management System",
                            smallFont));

                } finally {

                    // Close the PDF BEFORE the output stream closes.
                    if (pdf.isOpen()) {
                        pdf.close();
                    }
                }
            }

            // Save admission letter record only after PDF creation succeeds.
            AdmissionLetter letter = new AdmissionLetter();

            letter.setApplication(app);

            letter.setLetterUrl(
                    "letters/" + fileName);

            letter.setGeneratedAt(generatedAt);

            return letterRepository.save(letter);

        } catch (Exception e) {

            // Remove incomplete PDF if generation or database save fails.
            try {
                Files.deleteIfExists(filePath);
            } catch (Exception cleanupException) {
                e.addSuppressed(cleanupException);
            }

            throw e;
        }
    }
}
