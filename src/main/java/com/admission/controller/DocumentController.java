package com.admission.controller;

import com.admission.model.Application;
import com.admission.model.Document;
import com.admission.repository.DocumentRepository;
import com.admission.service.ApplicationService;
import com.admission.service.DocumentService;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.nio.file.Path;

@Controller
@RequestMapping("/documents")
public class DocumentController {

    private final DocumentService documentService;
    private final ApplicationService applicationService;
    private final DocumentRepository documentRepository;

    public DocumentController(DocumentService documentService,
                              ApplicationService applicationService,
                              DocumentRepository documentRepository) {
        this.documentService = documentService;
        this.applicationService = applicationService;
        this.documentRepository = documentRepository;
    }

    @GetMapping("/upload/{applicationId}")
    public String uploadForm(@PathVariable Long applicationId, Model model) {
        Application app = applicationService.findById(applicationId)
                .orElseThrow(() -> new IllegalArgumentException("Application not found"));
        model.addAttribute("application", app);
        model.addAttribute("documents", documentService.findByApplicationId(applicationId));
        return "documents/upload";
    }

    @PostMapping("/upload/{applicationId}")
    public String upload(@PathVariable Long applicationId,
                         @RequestParam String documentType,
                         @RequestParam("file") MultipartFile file,
                         RedirectAttributes ra) {
        try {
            Application app = applicationService.findById(applicationId)
                    .orElseThrow(() -> new IllegalArgumentException("Application not found"));
            documentService.upload(app, documentType, file);
            ra.addFlashAttribute("message", "Document uploaded successfully");
        } catch (Exception e) {
            ra.addFlashAttribute("error", "Upload failed: " + e.getMessage());
        }
        return "redirect:/documents/upload/" + applicationId;
    }

    @GetMapping("/verify")
    public String verifyList(Model model) {
        model.addAttribute("documents", documentService.findUnverified());
        return "documents/verify";
    }

    @PostMapping("/verify/{id}")
    public String verify(@PathVariable Long id,
                         @RequestParam boolean approved,
                         @RequestParam(required = false) String remarks,
                         RedirectAttributes ra) {
        Document doc = documentService.verify(id, approved, remarks);
        ra.addFlashAttribute("message", "Document " + (approved ? "verified" : "rejected"));
        return "redirect:/applications/" + doc.getApplication().getId();
    }

    @GetMapping("/download/{id}")
    public ResponseEntity<Resource> download(@PathVariable Long id) throws Exception {
        Document doc = documentRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Document not found"));
        Path path = documentService.getFilePath(doc.getFileUrl());
        Resource resource = new UrlResource(path.toUri());
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"" + doc.getFileName() + "\"")
                .body(resource);
    }
}
