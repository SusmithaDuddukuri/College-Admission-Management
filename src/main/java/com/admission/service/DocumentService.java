
package com.admission.service;

import com.admission.model.Application;
import com.admission.model.Document;
import com.admission.model.Document.VerificationStatus;
import com.admission.repository.DocumentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class DocumentService {

    private final DocumentRepository documentRepository;

    @Value("${app.upload.dir:./uploads}")
    private String uploadDir;

    public DocumentService(DocumentRepository documentRepository) {
        this.documentRepository = documentRepository;
    }

    public List<Document> findByApplicationId(Long applicationId) {
        return documentRepository.findByApplicationId(applicationId);
    }

    public List<Document> findUnverified() {
        return documentRepository.findByVerificationStatus(VerificationStatus.PENDING);
    }

    @Transactional
    public Document upload(Application application, String documentType, MultipartFile file)
            throws IOException {

        if (file == null || file.isEmpty()) {
            throw new IllegalArgumentException("Please select a document to upload");
        }

        Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
        Files.createDirectories(dir);

        String originalName = file.getOriginalFilename() != null
                ? Paths.get(file.getOriginalFilename()).getFileName().toString()
                : "file";

        String storedName = UUID.randomUUID() + "_"
                + originalName.replaceAll("[^a-zA-Z0-9._-]", "_");

        Path target = dir.resolve(storedName).normalize();

        if (!target.startsWith(dir)) {
            throw new IllegalArgumentException("Invalid file name");
        }

        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        Document doc = new Document();
        doc.setApplication(application);
        doc.setDocumentType(documentType);
        doc.setFileName(originalName);
        doc.setFileUrl(storedName);
        doc.setUploadedAt(LocalDateTime.now());

        return documentRepository.save(doc);
    }

    @Transactional
    public Document verify(Long documentId, boolean approved, String remarks) {

        Document doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found"));

        doc.setVerificationStatus(
                approved ? VerificationStatus.APPROVED : VerificationStatus.REJECTED
        );
        doc.setRemarks(remarks);

        return documentRepository.save(doc);
    }

    public Path getFilePath(String fileUrl) {
        Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
        Path file = dir.resolve(fileUrl).normalize();

        if (!file.startsWith(dir)) {
            throw new IllegalArgumentException("Invalid file path");
        }

        return file;
    }
}
