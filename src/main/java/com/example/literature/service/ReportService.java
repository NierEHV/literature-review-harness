package com.example.literature.service;

import com.example.literature.domain.Literature;
import com.example.literature.repository.LiteratureRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 报告导出服务。
 */
@Service
public class ReportService {

    private final LiteratureRepository literatureRepository;

    @Autowired
    public ReportService(LiteratureRepository literatureRepository) {
        this.literatureRepository = literatureRepository;
    }

    /**
     * 生成文献综述报告。
     *
     * @param literatureIds 文献ID列表
     * @return 报告文本
     */
    public String generateReport(List<Long> literatureIds) {
        List<Literature> literatures = literatureRepository.findAllById(literatureIds);
        if (literatures.isEmpty()) {
            return "No literature selected.";
        }

        StringBuilder report = new StringBuilder();
        report.append("Literature Review Report\n");
        report.append("========================\n\n");
        report.append("Total literature: ").append(literatures.size()).append("\n\n");

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

        for (Literature lit : literatures) {
            report.append("Title: ").append(lit.getTitle()).append("\n");
            report.append("Authors: ").append(String.join(", ", lit.getAuthors())).append("\n");
            report.append("Category: ").append(lit.getCategory() != null ? lit.getCategory() : "Uncategorized").append("\n");
            report.append("Tags: ").append(String.join(", ", lit.getTags())).append("\n");
            report.append("Uploaded: ").append(lit.getUploadTime().format(formatter)).append("\n");
            report.append("Abstract: ").append(lit.getAbstractText()).append("\n");
            report.append("---\n");
        }

        // 简单统计
        long withTags = literatures.stream().filter(l -> !l.getTags().isEmpty()).count();
        long categorized = literatures.stream().filter(l -> l.getCategory() != null && !l.getCategory().isEmpty()).count();
        report.append("\nSummary:\n");
        report.append("- Literature with tags: ").append(withTags).append("/").append(literatures.size()).append("\n");
        report.append("- Literature categorized: ").append(categorized).append("/").append(literatures.size()).append("\n");

        return report.toString();
    }
}