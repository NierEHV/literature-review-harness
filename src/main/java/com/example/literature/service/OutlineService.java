package com.example.literature.service;

import com.example.literature.domain.Outline;
import com.example.literature.repository.OutlineRepository;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 大纲生成服务。
 */
@Service
public class OutlineService {

    private final OutlineRepository outlineRepository;
    private final ObjectMapper objectMapper;

    @Autowired
    public OutlineService(OutlineRepository outlineRepository) {
        this.outlineRepository = outlineRepository;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * 生成大纲。
     *
     * @param field 领域
     * @param topic 题目
     * @param keywords 关键词
     * @return 生成的大纲实体
     */
    @Transactional
    public Outline generateOutline(String field, String topic, String[] keywords) {
        // 生成大纲结构（JSON格式）
        Map<String, Object> structure = generateOutlineStructure(field, topic, keywords);

        String structureJson;
        try {
            structureJson = objectMapper.writeValueAsString(structure);
        } catch (JsonProcessingException e) {
            structureJson = "{\"error\": \"Failed to generate structure\"}";
        }

        List<String> keywordList = keywords != null ? Arrays.asList(keywords) : new ArrayList<>();

        Outline outline = new Outline(topic, field, keywordList, structureJson);
        return outlineRepository.save(outline);
    }

    /**
     * 生成大纲结构（模拟实现）。
     */
    private Map<String, Object> generateOutlineStructure(String field, String topic, String[] keywords) {
        Map<String, Object> structure = new LinkedHashMap<>();
        structure.put("title", topic);
        structure.put("field", field);
        structure.put("keywords", keywords != null ? Arrays.asList(keywords) : Collections.emptyList());

        // 生成章节
        List<Map<String, Object>> sections = new ArrayList<>();

        // 根据领域生成不同的章节结构
        if (field != null && field.toLowerCase().contains("review")) {
            // 文献综述类型
            sections.add(createSection("Introduction", "Background, problem statement, research objectives"));
            sections.add(createSection("Literature Search Methodology", "Search strategy, inclusion/exclusion criteria"));
            sections.add(createSection("Theoretical Framework", "Key theories and concepts"));
            sections.add(createSection("Critical Analysis", "Synthesis of findings, gaps in literature"));
            sections.add(createSection("Conclusion", "Summary, implications, future research directions"));
        } else {
            // 标准科研论文类型
            sections.add(createSection("Introduction", "Background, problem statement, research questions"));
            sections.add(createSection("Related Work", "Literature review, existing approaches"));
            sections.add(createSection("Methodology", "Research design, data collection, analysis methods"));
            sections.add(createSection("Results", "Findings, data analysis, figures/tables"));
            sections.add(createSection("Discussion", "Interpretation, implications, limitations"));
            sections.add(createSection("Conclusion", "Summary, contributions, future work"));
        }

        structure.put("sections", sections);
        structure.put("generatedAt", new Date().toString());

        return structure;
    }

    private Map<String, Object> createSection(String title, String description) {
        Map<String, Object> section = new HashMap<>();
        section.put("title", title);
        section.put("description", description);
        section.put("status", "planned");
        section.put("estimatedLength", 1000); // 估计字数
        return section;
    }

    /**
     * 获取大纲。
     *
     * @param outlineId 大纲ID
     * @return 大纲实体，如果不存在则返回null
     */
    public Outline getOutline(Long outlineId) {
        return outlineRepository.findById(outlineId).orElse(null);
    }

    /**
     * 获取所有大纲。
     */
    public List<Outline> getAllOutlines() {
        return outlineRepository.findAll();
    }

    /**
     * 根据标题搜索大纲。
     */
    public List<Outline> searchOutlinesByTitle(String title) {
        return outlineRepository.findByTitleContainingIgnoreCase(title);
    }

    /**
     * 根据领域搜索大纲。
     */
    public List<Outline> searchOutlinesByField(String field) {
        return outlineRepository.findByField(field);
    }

    /**
     * 更新大纲。
     */
    @Transactional
    public Outline updateOutline(Long outlineId, String structureJson) {
        Outline outline = outlineRepository.findById(outlineId)
                .orElseThrow(() -> new IllegalArgumentException("Outline not found"));
        outline.setStructure(structureJson);
        return outlineRepository.save(outline);
    }

    /**
     * 删除大纲。
     */
    @Transactional
    public void deleteOutline(Long outlineId) {
        outlineRepository.deleteById(outlineId);
    }
}