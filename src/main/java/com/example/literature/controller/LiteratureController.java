package com.example.literature.controller;

import com.example.literature.domain.Literature;
import com.example.literature.service.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.util.List;
import java.util.Set;

/**
 * 文献管理REST控制器。
 */
@RestController
@RequestMapping("/api/literature")
public class LiteratureController {

    private final ImportService importService;
    private final ManagementService managementService;
    private final AnalysisService analysisService;
    private final ReportService reportService;

    @Autowired
    public LiteratureController(ImportService importService,
                                ManagementService managementService,
                                AnalysisService analysisService,
                                ReportService reportService) {
        this.importService = importService;
        this.managementService = managementService;
        this.analysisService = analysisService;
        this.reportService = reportService;
    }

    @PostMapping("/upload")
    public ResponseEntity<Literature> uploadPdf(@RequestParam("file") MultipartFile file) {
        try {
            Literature literature = importService.importPdf(file);
            return ResponseEntity.ok(literature);
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(null);
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<Literature> getLiterature(@PathVariable Long id) {
        return managementService.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    public List<Literature> listLiterature(@RequestParam(required = false) String tag,
                                           @RequestParam(required = false) String category) {
        if (tag != null) {
            return managementService.findByTag(tag);
        } else if (category != null) {
            return managementService.findByCategory(category);
        } else {
            return managementService.findAll();
        }
    }

    @PutMapping("/{id}/tags")
    public ResponseEntity<Literature> addTags(@PathVariable Long id, @RequestBody Set<String> tags) {
        try {
            Literature updated = managementService.addTags(id, tags);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}/tags/{tag}")
    public ResponseEntity<Literature> removeTag(@PathVariable Long id, @PathVariable String tag) {
        try {
            Literature updated = managementService.removeTag(id, tag);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PutMapping("/{id}/category")
    public ResponseEntity<Literature> setCategory(@PathVariable Long id, @RequestBody String category) {
        try {
            Literature updated = managementService.setCategory(id, category);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/{id}/analyze")
    public ResponseEntity<?> analyze(@PathVariable Long id) {
        try {
            return ResponseEntity.ok(analysisService.analyze(id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @GetMapping("/{id}/analysis")
    public ResponseEntity<?> getAnalysis(@PathVariable Long id) {
        try {
            return analysisService.getAnalysis(id)
                    .map(ResponseEntity::ok)
                    .orElse(ResponseEntity.noContent().build());
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }

    @PostMapping("/report")
    public ResponseEntity<String> generateReport(@RequestBody List<Long> literatureIds) {
        String report = reportService.generateReport(literatureIds);
        return ResponseEntity.ok(report);
    }
}