package com.example.literature.repository;

import com.example.literature.domain.AnalysisResult;
import com.example.literature.domain.Literature;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface AnalysisResultRepository extends JpaRepository<AnalysisResult, Long> {

    Optional<AnalysisResult> findByLiterature(Literature literature);
}