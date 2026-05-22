package com.example.literature.service;

import com.example.literature.domain.Literature;
import com.example.literature.repository.LiteratureRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 * 文献管理服务。
 */
@Service
public class ManagementService {

    private final LiteratureRepository literatureRepository;

    @Autowired
    public ManagementService(LiteratureRepository literatureRepository) {
        this.literatureRepository = literatureRepository;
    }

    public Optional<Literature> findById(Long id) {
        return literatureRepository.findById(id);
    }

    public List<Literature> findAll() {
        return literatureRepository.findAll();
    }

    public List<Literature> findByTag(String tag) {
        return literatureRepository.findByTag(tag);
    }

    public List<Literature> findByCategory(String category) {
        return literatureRepository.findByCategory(category);
    }

    @Transactional
    public Literature addTags(Long literatureId, Set<String> tags) {
        final Literature literature = literatureRepository.findById(literatureId)
                .orElseThrow(() -> new IllegalArgumentException("Literature not found"));
        literature.getTags().addAll(tags);
        return literatureRepository.save(literature);
    }

    @Transactional
    public Literature removeTag(Long literatureId, String tag) {
        final Literature literature = literatureRepository.findById(literatureId)
                .orElseThrow(() -> new IllegalArgumentException("Literature not found"));
        literature.getTags().remove(tag);
        return literatureRepository.save(literature);
    }

    @Transactional
    public Literature setCategory(Long literatureId, String category) {
        final Literature literature = literatureRepository.findById(literatureId)
                .orElseThrow(() -> new IllegalArgumentException("Literature not found"));
        literature.setCategory(category);
        return literatureRepository.save(literature);
    }
}