
package com.admission.controller;

import com.admission.model.AdmissionLetter;
import com.admission.model.Application;
import com.admission.service.AdmissionLetterService;
import com.admission.service.ApplicationService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

@Controller
@RequestMapping("/admission-letters")
public class AdmissionLetterController {

    private final AdmissionLetterService letterService;
    private final ApplicationService applicationService;

    @Value("${app.upload.dir:./uploads}")
    private String uploadDir;

    public AdmissionLetterController(
            AdmissionLetterService letterService,
            ApplicationService applicationService) {
        this.letterService = letterService;
        this.applicationService = applicationService;
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }

    private Application checkAccess(
            Long applicationId, Authentication authentication) {

        Application app = applicationService.findById(applicationId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Application not found"));

        if (!isAdmin(authentication)
                && (app.getUser() == null
                || !app.getUser().getEmail().equalsIgnoreCase(
                        authentication.getName()))) {
            throw new AccessDeniedException(
                    "You cannot access another applicant's admission letter");
        }

        return app;
    }

    @PostMapping("/generate/{applicationId}")
    public String generate(
            @PathVariable Long applicationId,
            Authentication authentication,
            RedirectAttributes ra) {

        try {
            checkAccess(applicationId, authentication);

            AdmissionLetter letter =
                    letterService.generate(applicationId);

            ra.addFlashAttribute("message",
                    "Admission letter generated successfully.");

        } catch (AccessDeniedException e) {
            throw e;
        } catch (Exception e) {
            ra.addFlashAttribute("error",
                    "Could not generate admission letter: " + e.getMessage());
        }

        return "redirect:/applications/" + applicationId;
    }

    @GetMapping("/download/{applicationId}")
    public ResponseEntity<Resource> download(
            @PathVariable Long applicationId,
            Authentication authentication) throws Exception {

        checkAccess(applicationId, authentication);

        AdmissionLetter letter = letterService
                .findByApplicationId(applicationId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Admission letter has not been generated"));

        String storedPath = letter.getLetterUrl();

        if (storedPath == null || storedPath.isBlank()
                || storedPath.contains("\\")
                || storedPath.startsWith("/")
                || !storedPath.startsWith("letters/")) {
            throw new SecurityException("Invalid admission letter path");
        }

        Path lettersDir = Paths.get(uploadDir, "letters")
                .toAbsolutePath().normalize();

        Path filePath = lettersDir.resolve(
                storedPath.substring("letters/".length()))
                .normalize();

        if (!filePath.startsWith(lettersDir)
                || !filePath.getParent().equals(lettersDir)) {
            throw new SecurityException("Invalid admission letter path");
        }

        if (!Files.exists(filePath)
                || !Files.isRegularFile(filePath)) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new UrlResource(filePath.toUri());

        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_PDF)
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"admission_letter_"
                                + applicationId + ".pdf\"")
                .body(resource);
    }
}
