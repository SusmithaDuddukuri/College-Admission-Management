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
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
public class DocumentService {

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

    @Transactional
    public Document upload(Application application, String documentType, MultipartFile file) throws IOException {
        Path dir = Paths.get(uploadDir).toAbsolutePath().normalize();
        if (!Files.exists(dir)) {
            Files.createDirectories(dir);
        }

        String originalName = file.getOriginalFilename() != null ? file.getOriginalFilename() : "file";
        String safeName = originalName.replaceAll("[^a-zA-Z0-9._-]", "_");
        String storedName = UUID.randomUUID() + "_" + safeName;
        Path target = dir.resolve(storedName);
        Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

        Document doc = new Document();
        doc.setApplication(application);
        doc.setDocumentType(documentType != null ? documentType : "Other");
        doc.setFileName(originalName);
        doc.setFileUrl(storedName);
        doc.setUploadedAt(LocalDateTime.now());
        doc.setVerificationStatus("PENDING");
        return documentRepository.save(doc);
    }

    @Transactional
    public Document verify(Long documentId, boolean approved, String remarks) {
        Document doc = documentRepository.findById(documentId)
                .orElseThrow(() -> new IllegalArgumentException("Document not found"));
        doc.setVerificationStatus(approved ? "VERIFIED" : "REJECTED");
        doc.setVerifiedAt(LocalDateTime.now());
        doc.setRemarks(remarks);
        return documentRepository.save(doc);
    }

    public Path getFilePath(String fileUrl) {
        return Paths.get(uploadDir).toAbsolutePath().normalize().resolve(fileUrl);
    }
}