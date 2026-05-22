package com.example.literature.repository;

import com.example.literature.domain.Outline;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface OutlineRepository extends JpaRepository<Outline, Long> {

    List<Outline> findByTitleContainingIgnoreCase(String title);

    List<Outline> findByField(String field);

    List<Outline> findByUserId(String userId);

    List<Outline> findByKeywordsContaining(String keyword);
}