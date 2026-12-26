
package com.admission.repository;

import com.admission.model.Document;
import com.admission.model.Document.VerificationStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface DocumentRepository extends JpaRepository<Document, Long> {

    List<Document> findByApplicationId(Long applicationId);

    List<Document> findByVerificationStatus(VerificationStatus verificationStatus);
}
