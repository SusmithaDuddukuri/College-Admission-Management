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

    public AdmissionLetterService(AdmissionLetterRepository letterRepository,
                                  ApplicationService applicationService) {
        this.letterRepository = letterRepository;
        this.applicationService = applicationService;
    }

    public Optional<AdmissionLetter> findByApplicationId(Long applicationId) {
        return letterRepository.findByApplicationId(applicationId);
    }

    @Transactional
    public AdmissionLetter generate(Long applicationId) throws Exception {
        Application app = applicationService.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));

        if (app.getStatus() != ApplicationStatus.ACCEPTED && app.getStatus() != ApplicationStatus.ENROLLED) {
            throw new IllegalStateException("Admission letter only for Accepted/Enrolled applicants");
        }

        Optional<AdmissionLetter> existing = letterRepository.findByApplicationId(applicationId);
        if (existing.isPresent()) {
            return existing.get();
        }

        Path dir = Paths.get(uploadDir, "letters");
        Files.createDirectories(dir);

        String fileName = "admission_letter_" + applicationId + "_" + UUID.randomUUID().toString().substring(0, 8) + ".pdf";
        Path filePath = dir.resolve(fileName);

        Document pdf = new Document(PageSize.A4, 50, 50, 50, 50);
        PdfWriter.getInstance(pdf, new FileOutputStream(filePath.toFile()));
        pdf.open();

        Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 18, BaseColor.DARK_GRAY);
        Font headingFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12);
        Font normalFont = FontFactory.getFont(FontFactory.HELVETICA, 11);
        Font smallFont = FontFactory.getFont(FontFactory.HELVETICA, 9, BaseColor.GRAY);

        Paragraph title = new Paragraph("COLLEGE ADMISSION LETTER", titleFont);
        title.setAlignment(Element.ALIGN_CENTER);
        title.setSpacingAfter(5);
        pdf.add(title);

        Paragraph sub = new Paragraph("Data Alcott Systems – Higher Education Administration", smallFont);
        sub.setAlignment(Element.ALIGN_CENTER);
        sub.setSpacingAfter(20);
        pdf.add(sub);

        pdf.add(new Paragraph("Date: " + LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd MMM yyyy")), normalFont));
        pdf.add(Chunk.NEWLINE);

        pdf.add(new Paragraph("Dear " + app.getFullName() + ",", normalFont));
        pdf.add(Chunk.NEWLINE);

        pdf.add(new Paragraph(
                "We are pleased to inform you that you have been selected for admission to the following program:",
                normalFont));
        pdf.add(Chunk.NEWLINE);

        pdf.add(new Paragraph("Course: " + app.getCourse().getName() + " (" + app.getCourse().getCode() + ")", headingFont));
        pdf.add(new Paragraph("Application ID: " + app.getId(), normalFont));
        pdf.add(new Paragraph("Merit Score: " + (app.getScore() != null ? app.getScore() : "N/A"), normalFont));
        pdf.add(new Paragraph("Status: " + app.getStatus(), normalFont));
        pdf.add(Chunk.NEWLINE);

        pdf.add(new Paragraph(
                "Please complete the fee payment and submit required documents within 15 days of receiving this letter to confirm your seat.",
                normalFont));
        pdf.add(Chunk.NEWLINE);
        pdf.add(new Paragraph("Congratulations and welcome to our institution!", normalFont));
        pdf.add(Chunk.NEWLINE);
        pdf.add(Chunk.NEWLINE);
        pdf.add(new Paragraph("_________________________", normalFont));
        pdf.add(new Paragraph("Admission Officer", normalFont));
        pdf.add(new Paragraph("College Admission Management System", smallFont));

        pdf.close();

        AdmissionLetter letter = new AdmissionLetter();
        letter.setApplication(app);
        letter.setLetterUrl("letters/" + fileName);
        letter.setGeneratedAt(LocalDateTime.now());
        return letterRepository.save(letter);
    }
}
