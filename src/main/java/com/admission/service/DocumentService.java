
package com.admission.service;

import com.admission.model.Application;
import com.admission.model.Document;
import com.admission.repository.DocumentRepository;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

@Service
public class DocumentService {

    private static final long MAX_FILE_SIZE = 10 * 1024 * 1024;

    private static final Set<String> ALLOWED_EXTENSIONS =
            Set.of("pdf", "jpg", "jpeg", "png", "doc", "docx");

    private final DocumentRepository documentRepository;

    @Value("${app.upload.dir:uploads}")
    private String uploadDir;

    public DocumentService(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    public List<Document> findByApplicationId(Long applicationId) {
        return documentRepository.findByApplicationId(applicationId);
    }

    public List<Document> findUnverified() {
        return documentRepository.findByVerificationStatus("PENDING");
    }

    // Upload and save applicant document
    @Transactional
    public Document upload(
            Application application,
            String documentType,
            MultipartFile file) throws IOException {

        if (application == null || application.getId() == null) {
            throw new IllegalArgumentException(
                    "A valid application is required.");
        }

        if (documentType == null || documentType.isBlank()) {
            throw new IllegalArgumentException(
                    "Document type is required.");
        }

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException(
                    "Please select a file.");
        }

        if (file.getSize() > MAX_FILE_SIZE) {
            throw new IllegalArgumentException(
                    "File size must not exceed 10 MB.");
        }

        String originalName = file.getOriginalFilename();

        if (originalName == null || originalName.isBlank()) {
            throw new IllegalArgumentException(
                    "Invalid filename.");
        }

        originalName = Paths.get(
                originalName.replace("\\", "/"))
                .getFileName().toString();

        int dotIndex = originalName.lastIndexOf('.');

        if (dotIndex <= 0 || dotIndex == originalName.length() - 1) {
            throw new IllegalArgumentException(
                    "Invalid file extension.");
        }

        String extension = originalName.substring(dotIndex + 1)
                .toLowerCase(Locale.ROOT);

        if (!ALLOWED_EXTENSIONS.contains(extension)) {
            throw new IllegalArgumentException(
                    "Unsupported document format.");
        }

        String safeName = originalName.replaceAll(
                "[^a-zA-Z0-9._-]", "_");

        String storedName = UUID.randomUUID()
                + "_" + safeName;

        Path dir = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();

        Files.createDirectories(dir);

        Path target = dir.resolve(storedName).normalize();

        if (!target.startsWith(dir) || !target.getParent().equals(dir)) {
            throw new SecurityException(
                    "Invalid file storage path.");
        }

        boolean fileStored = false;

        try {
            try (var inputStream = file.getInputStream()) {
                Files.copy(inputStream, target);
            }

            fileStored = true;

            Document doc = new Document();
            doc.setApplication(application);
            doc.setDocumentType(documentType);
            doc.setFileName(originalName);
            doc.setFileUrl(storedName);
            doc.setUploadedAt(LocalDateTime.now());
            doc.setVerificationStatus("PENDING");

            return documentRepository.save(doc);

        } catch (IOException | RuntimeException e) {

            if (fileStored) {
                Files.deleteIfExists(target);
            }

            throw e;
        }
    }

    // Admin document verification
    @Transactional
    public Document verify(
            Long documentId,
            boolean approved,
            String remarks) {

        Document doc = documentRepository.findById(documentId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Document not found."));

        doc.setVerificationStatus(
                approved ? "VERIFIED" : "REJECTED");

        doc.setVerifiedAt(LocalDateTime.now());
        doc.setRemarks(remarks);

        return documentRepository.save(doc);
    }

    // Safely retrieve stored document path
    public Path getFilePath(String fileUrl) {

        if (fileUrl == null || fileUrl.isBlank()
                || fileUrl.contains("/")
                || fileUrl.contains("\\")) {

            throw new SecurityException(
                    "Invalid document file path.");
        }

        Path dir = Paths.get(uploadDir)
                .toAbsolutePath()
                .normalize();

        Path target = dir.resolve(fileUrl).normalize();

        if (!target.startsWith(dir)
                || !target.getParent().equals(dir)) {

            throw new SecurityException(
                    "Access to the requested file path is denied.");
        }

        return target;
    }
}
