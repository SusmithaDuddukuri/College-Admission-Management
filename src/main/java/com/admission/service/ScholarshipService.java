package com.admission.service;

import com.admission.model.Scholarship;
import com.admission.repository.ScholarshipRepository;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;

@Service
public class ScholarshipService {

    private final ScholarshipRepository scholarshipRepository;

    public ScholarshipService(ScholarshipRepository scholarshipRepository) {
        this.scholarshipRepository = scholarshipRepository;
    }

    public List<Scholarship> findAll() {
        return scholarshipRepository.findAll();
    }

    public Optional<Scholarship> findById(Long id) {
        return scholarshipRepository.findById(id);
    }

    public Scholarship save(Scholarship scholarship) {
        return scholarshipRepository.save(scholarship);
    }
}
