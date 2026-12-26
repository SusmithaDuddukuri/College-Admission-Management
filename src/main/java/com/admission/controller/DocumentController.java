
package com.admission.controller;

import com.admission.model.Application;
import com.admission.model.Document;
import com.admission.repository.DocumentRepository;
import com.admission.service.ApplicationService;
import com.admission.service.DocumentService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.Set;

@Controller
@RequestMapping("/documents")
public class DocumentController {

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    private static final Set<String> ALLOWED_EXTENSIONS =
            Set.of("pdf", "jpg", "jpeg", "png", "doc", "docx");

    private static final Set<String> ALLOWED_DOCUMENT_TYPES =
            Set.of("Marksheet", "ID Proof", "Photo", "Scorecard",
                    "Recommendation", "Other");

    private final DocumentService documentService;
    private final ApplicationService applicationService;
    private final DocumentRepository documentRepository;

    public DocumentController(
            DocumentService documentService,
            ApplicationService applicationService,
            DocumentRepository documentRepository) {
        this.documentService = documentService;
        this.applicationService = applicationService;
        this.documentRepository = documentRepository;
    }

    private boolean isAdmin(Authentication authentication) {
        return authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN"));
    }

    private void checkApplicationAccess(
            Application app, Authentication authentication) {

        if (!isAdmin(authentication)
                && !app.getUser().getEmail().equals(authentication.getName())) {
            throw new AccessDeniedException(
                    "You cannot access another applicant's documents");
        }
    }

    private void checkDocumentAccess(
            Document doc, Authentication authentication) {

        checkApplicationAccess(doc.getApplication(), authentication);
    }

    @GetMapping("/upload/{applicationId}")
    public String uploadForm(
            @PathVariable Long applicationId,
            Authentication authentication,
            Model model) {

        Application app = applicationService.findById(applicationId)
                .orElseThrow(() ->
                        new IllegalArgumentException("Application not found"));

        checkApplicationAccess(app, authentication);

        model.addAttribute("application", app);
        model.addAttribute("applicationId", applicationId);
        model.addAttribute("documents",
                documentService.findByApplicationId(applicationId));

        return "documents/upload";
    }

    @PostMapping("/upload/{id}")
    public String upload(
            @PathVariable Long id,
            @RequestParam String documentType,
            @RequestParam("file") MultipartFile file,
            Authentication authentication,
            RedirectAttributes ra) {

        try {
            Application app = applicationService.findById(id)
                    .orElseThrow(() ->
                            new IllegalArgumentException("Application not found"));

            checkApplicationAccess(app, authentication);

            if (documentType == null
                    || !ALLOWED_DOCUMENT_TYPES.contains(documentType)) {
                throw new IllegalArgumentException(
                        "Please select a valid document type");
            }

            if (file == null || file.isEmpty()) {
                throw new IllegalArgumentException("Please select a file");
            }

            if (file.getSize() > MAX_FILE_SIZE) {
                throw new IllegalArgumentException(
                        "File size must not exceed 10 MB");
            }

            String filename = file.getOriginalFilename();

            if (filename == null || !filename.contains(".")) {
                throw new IllegalArgumentException("Invalid file type");
            }

            String extension = filename.substring(
                    filename.lastIndexOf('.') + 1)
                    .toLowerCase(Locale.ROOT);

            if (!ALLOWED_EXTENSIONS.contains(extension)) {
                throw new IllegalArgumentException(
                        "Allowed formats: PDF, JPG, JPEG, PNG, DOC and DOCX");
            }

            documentService.upload(app, documentType, file);

            ra.addFlashAttribute("message",
                    "Document uploaded successfully and is pending verification.");

        } catch (AccessDeniedException e) {
            throw e;
        } catch (Exception e) {
            ra.addFlashAttribute("error",
                    "Document upload failed: " + e.getMessage());
        }

        return "redirect:/documents/upload/" + id;
    }

    @GetMapping("/verify")
    public String verifyList(Model model) {
        model.addAttribute("documents", documentService.findUnverified());
        return "documents/verify";
    }

    @PostMapping("/verify/{id}")
    public String verify(
            @PathVariable Long id,
            @RequestParam boolean approved,
            @RequestParam(required = false) String remarks,
            RedirectAttributes ra) {

        Document doc = documentService.verify(id, approved, remarks);

        ra.addFlashAttribute("message",
                "Document " + (approved ? "approved" : "rejected"));

        return "redirect:/applications/" + doc.getApplication().getId();
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> download(
            @PathVariable Long id,
            Authentication authentication) throws Exception {

        Document doc = documentRepository.findById(id)
                .orElseThrow(() ->
                        new IllegalArgumentException("Document not found"));

        checkDocumentAccess(doc, authentication);

        Path path = documentService.getFilePath(doc.getFileUrl());

        if (!Files.exists(path) || !Files.isRegularFile(path)) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new UrlResource(path.toUri());

        String contentType = Files.probeContentType(path);

        if (contentType == null) {
            contentType = MediaType.APPLICATION_OCTET_STREAM_VALUE;
        }

        String safeFilename = doc.getFileName()
                .replace("\"", "")
                .replace("\r", "")
                .replace("\n", "");

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION,
                        "attachment; filename=\"" + safeFilename + "\"")
                .body(resource);
    }
}
