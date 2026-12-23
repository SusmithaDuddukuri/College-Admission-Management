package com.admission.repository;

import com.admission.model.AdmissionLetter;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AdmissionLetterRepository extends JpaRepository<AdmissionLetter, Long> {
    Optional<AdmissionLetter> findByApplicationId(Long applicationId);
}
