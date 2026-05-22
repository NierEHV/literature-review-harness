package com.example.literature.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 文献分析结果实体。
 */
@Entity
@Table(name = "analysis_result")
public class AnalysisResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "literature_id", nullable = false)
    private Literature literature;

    @ElementCollection
    @CollectionTable(name = "analysis_keywords", joinColumns = @JoinColumn(name = "analysis_result_id"))
    @Column(name = "keyword")
    private List<String> keywords = new ArrayList<>();

    @Column(length = 5000)
    private String summary;

    @Column(name = "generated_at")
    private LocalDateTime generatedAt;

    // 构造函数
    public AnalysisResult() {
        this.generatedAt = LocalDateTime.now();
    }

    public AnalysisResult(Literature literature, List<String> keywords, String summary) {
        this();
        this.literature = literature;
        this.keywords = keywords;
        this.summary = summary;
    }

    // getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Literature getLiterature() {
        return literature;
    }

    public void setLiterature(Literature literature) {
        this.literature = literature;
    }

    public List<String> getKeywords() {
        return keywords;
    }

    public void setKeywords(List<String> keywords) {
        this.keywords = keywords;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public LocalDateTime getGeneratedAt() {
        return generatedAt;
    }

    public void setGeneratedAt(LocalDateTime generatedAt) {
        this.generatedAt = generatedAt;
    }
}