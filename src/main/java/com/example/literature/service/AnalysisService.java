package com.example.literature.service;

import com.example.literature.domain.AnalysisResult;
import com.example.literature.domain.Literature;
import com.example.literature.repository.AnalysisResultRepository;
import com.example.literature.repository.LiteratureRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

/**
 * 文献分析服务。
 */
@Service
public class AnalysisService {

    private final LiteratureRepository literatureRepository;
    private final AnalysisResultRepository analysisResultRepository;

    @Autowired
    public AnalysisService(LiteratureRepository literatureRepository,
                           AnalysisResultRepository analysisResultRepository) {
        this.literatureRepository = literatureRepository;
        this.analysisResultRepository = analysisResultRepository;
    }

    /**
     * 对指定文献进行分析，生成关键词和摘要。
     *
     * @param literatureId 文献ID
     * @return 分析结果
     */
    @Transactional
    public AnalysisResult analyze(Long literatureId) {
        Literature literature = literatureRepository.findById(literatureId)
                .orElseThrow(() -> new IllegalArgumentException("Literature not found"));

        // 获取文献的摘要文本（这里简单使用摘要字段）
        String text = literature.getAbstractText();
        if (text == null || text.trim().isEmpty()) {
            text = "No abstract available.";
        }

        List<String> keywords = extractKeywords(text);
        String summary = generateSummary(text);

        AnalysisResult result = new AnalysisResult(literature, keywords, summary);
        return analysisResultRepository.save(result);
    }

    /**
     * 获取文献的分析结果。
     *
     * @param literatureId 文献ID
     * @return 分析结果，如果不存在则返回空
     */
    public Optional<AnalysisResult> getAnalysis(Long literatureId) {
        Literature literature = literatureRepository.findById(literatureId)
                .orElseThrow(() -> new IllegalArgumentException("Literature not found"));
        return analysisResultRepository.findByLiterature(literature);
    }

    /**
     * 简单关键词提取：按空格分词，过滤停用词，取频率最高的5个词。
     */
    private List<String> extractKeywords(String text) {
        // 简单停用词列表
        Set<String> stopWords = Set.of("the", "a", "an", "and", "or", "but", "in", "on", "at", "to", "for", "of", "with", "by", "is", "are", "was", "were", "be", "been", "being", "have", "has", "had", "do", "does", "did", "can", "could", "will", "would", "shall", "should", "may", "might", "must");
        String[] words = text.toLowerCase().split("\\W+");
        Map<String, Integer> freq = new HashMap<>();
        for (String word : words) {
            if (word.length() > 2 && !stopWords.contains(word)) {
                freq.put(word, freq.getOrDefault(word, 0) + 1);
            }
        }
        return freq.entrySet().stream()
                .sorted(Map.Entry.<String, Integer>comparingByValue().reversed())
                .limit(5)
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }

    /**
     * 生成简单摘要：取前100个字符。
     */
    private String generateSummary(String text) {
        int len = Math.min(200, text.length());
        return text.substring(0, len).trim() + (text.length() > 200 ? "..." : "");
    }
}