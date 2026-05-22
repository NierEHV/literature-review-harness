package com.example.literature.service;

import com.example.literature.domain.*;
import com.example.literature.repository.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

/**
 * 自动写作服务。
 */
@Service
public class WritingService {

    private final WritingTaskRepository writingTaskRepository;
    private final OutlineRepository outlineRepository;
    private final LiteratureRepository literatureRepository;
    private final ObjectMapper objectMapper;

    @Autowired
    public WritingService(WritingTaskRepository writingTaskRepository,
                         OutlineRepository outlineRepository,
                         LiteratureRepository literatureRepository) {
        this.writingTaskRepository = writingTaskRepository;
        this.outlineRepository = outlineRepository;
        this.literatureRepository = literatureRepository;
        this.objectMapper = new ObjectMapper();
    }

    /**
     * 创建写作任务。
     *
     * @param outlineId 大纲ID
     * @param literatureIds 文献ID列表
     * @return 写作任务实体
     */
    @Transactional
    public WritingTask createWritingTask(Long outlineId, List<Long> literatureIds) {
        Outline outline = outlineRepository.findById(outlineId)
                .orElseThrow(() -> new IllegalArgumentException("Outline not found"));

        // 验证文献是否存在
        List<Literature> literatures = literatureRepository.findAllById(literatureIds);
        if (literatures.size() != literatureIds.size()) {
            throw new IllegalArgumentException("Some literature IDs not found");
        }

        WritingTask task = new WritingTask(outline, literatureIds);
        initializeTaskProgress(task);

        return writingTaskRepository.save(task);
    }

    /**
     * 初始化任务进度。
     */
    private void initializeTaskProgress(WritingTask task) {
        try {
            Outline outline = task.getOutline();
            String structureJson = outline.getStructure();

            // 解析大纲结构
            Map<String, Object> structure = objectMapper.readValue(structureJson, Map.class);
            List<Map<String, Object>> sections = (List<Map<String, Object>>) structure.get("sections");

            // 创建进度数据结构
            Map<String, Object> progress = new LinkedHashMap<>();
            progress.put("outlineId", task.getOutline().getId());
            progress.put("literatureIds", task.getLiteratureIds());
            progress.put("totalSections", sections.size());
            progress.put("completedSections", 0);

            // 初始化章节进度
            List<Map<String, Object>> sectionProgress = new ArrayList<>();
            for (Map<String, Object> section : sections) {
                Map<String, Object> sp = new HashMap<>();
                sp.put("title", section.get("title"));
                sp.put("description", section.get("description"));
                sp.put("status", "planned");
                sp.put("content", "");
                sp.put("wordCount", 0);
                sp.put("lastUpdated", null);
                sectionProgress.add(sp);
            }

            progress.put("sections", sectionProgress);
            progress.put("currentSectionIndex", 0);

            String progressJson = objectMapper.writeValueAsString(progress);
            task.setProgress(progressJson);

            // 设置第一个章节为当前章节
            if (!sections.isEmpty()) {
                Map<String, Object> firstSection = sections.get(0);
                task.setCurrentSection((String) firstSection.get("title"));
            }

            task.setStatus(WritingTask.TaskStatus.PLANNING);

        } catch (Exception e) {
            // 如果解析失败，使用简单的进度结构
            Map<String, Object> simpleProgress = Map.of(
                    "error", "Failed to parse outline structure",
                    "outlineId", task.getOutline().getId(),
                    "literatureIds", task.getLiteratureIds()
            );
            try {
                task.setProgress(objectMapper.writeValueAsString(simpleProgress));
            } catch (JsonProcessingException ex) {
                task.setProgress("{}");
            }
        }
    }

    /**
     * 生成章节内容。
     *
     * @param taskId 任务ID
     * @param sectionIndex 章节索引
     * @return 生成的文本
     */
    @Transactional
    public String generateSection(Long taskId, int sectionIndex) {
        WritingTask task = writingTaskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Writing task not found"));

        try {
            // 解析进度数据
            Map<String, Object> progress = objectMapper.readValue(task.getProgress(), Map.class);
            List<Map<String, Object>> sections = (List<Map<String, Object>>) progress.get("sections");

            if (sectionIndex < 0 || sectionIndex >= sections.size()) {
                throw new IllegalArgumentException("Invalid section index");
            }

            // 获取章节信息
            Map<String, Object> section = sections.get(sectionIndex);
            String sectionTitle = (String) section.get("title");
            String sectionDescription = (String) section.get("description");

            // TODO: 集成AI服务，基于文献生成内容
            // 目前使用模拟内容
            String generatedContent = generateMockSectionContent(
                    sectionTitle, sectionDescription, task.getLiteratureIds());

            // 更新章节进度
            section.put("content", generatedContent);
            section.put("status", "completed");
            section.put("wordCount", generatedContent.split("\\s+").length);
            section.put("lastUpdated", new Date().toString());

            // 更新整体进度
            int completedSections = 0;
            for (Map<String, Object> s : sections) {
                if ("completed".equals(s.get("status"))) {
                    completedSections++;
                }
            }
            progress.put("completedSections", completedSections);
            progress.put("currentSectionIndex", sectionIndex);

            if (completedSections == sections.size()) {
                task.setStatus(WritingTask.TaskStatus.COMPLETED);
            } else {
                task.setStatus(WritingTask.TaskStatus.IN_PROGRESS);
            }

            // 保存更新
            task.setProgress(objectMapper.writeValueAsString(progress));
            task.setCurrentSection(sectionTitle);
            writingTaskRepository.save(task);

            return generatedContent;

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate section: " + e.getMessage(), e);
        }
    }

    /**
     * 生成模拟章节内容（用于开发和测试）。
     */
    private String generateMockSectionContent(String sectionTitle, String description, List<Long> literatureIds) {
        StringBuilder content = new StringBuilder();

        content.append("# ").append(sectionTitle).append("\n\n");
        content.append(description).append("\n\n");

        content.append("This section discusses the key findings from the literature review. ");
        content.append("Based on the analysis of ").append(literatureIds.size()).append(" relevant studies, ");

        // 根据章节标题添加特定内容
        if (sectionTitle.toLowerCase().contains("introduction")) {
            content.append("this review aims to provide a comprehensive overview of the current state of research. ");
            content.append("The significance of this work lies in its potential to inform future studies and applications. ");
        } else if (sectionTitle.toLowerCase().contains("method")) {
            content.append("the methodology employed in this review follows established systematic review protocols. ");
            content.append("Data collection and analysis procedures were carefully documented to ensure reproducibility. ");
        } else if (sectionTitle.toLowerCase().contains("result")) {
            content.append("the results indicate several key trends and patterns in the literature. ");
            content.append("Notable findings include the identification of research gaps and emerging themes. ");
        } else if (sectionTitle.toLowerCase().contains("conclusion")) {
            content.append("in conclusion, this review synthesizes important insights and suggests directions for future research. ");
            content.append("The implications of these findings are discussed in the context of broader scientific discourse. ");
        } else {
            content.append("the literature reveals diverse perspectives and approaches to the topic. ");
            content.append("Critical analysis of these works provides valuable insights for researchers and practitioners. ");
        }

        content.append("\n\n## Key Points\n\n");
        content.append("1. Multiple studies have addressed various aspects of the topic.\n");
        content.append("2. There is a growing interest in interdisciplinary approaches.\n");
        content.append("3. Methodological innovations continue to advance the field.\n");
        content.append("4. Several knowledge gaps remain to be addressed by future research.\n");

        return content.toString();
    }

    /**
     * 更新章节内容。
     *
     * @param taskId 任务ID
     * @param sectionIndex 章节索引
     * @param content 内容
     */
    @Transactional
    public void updateSection(Long taskId, int sectionIndex, String content) {
        WritingTask task = writingTaskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Writing task not found"));

        try {
            Map<String, Object> progress = objectMapper.readValue(task.getProgress(), Map.class);
            List<Map<String, Object>> sections = (List<Map<String, Object>>) progress.get("sections");

            if (sectionIndex < 0 || sectionIndex >= sections.size()) {
                throw new IllegalArgumentException("Invalid section index");
            }

            Map<String, Object> section = sections.get(sectionIndex);
            section.put("content", content);
            section.put("status", "edited");
            section.put("wordCount", content.split("\\s+").length);
            section.put("lastUpdated", new Date().toString());

            task.setProgress(objectMapper.writeValueAsString(progress));
            writingTaskRepository.save(task);

        } catch (Exception e) {
            throw new RuntimeException("Failed to update section: " + e.getMessage(), e);
        }
    }

    /**
     * 获取任务状态。
     *
     * @param taskId 任务ID
     * @return 任务实体
     */
    public WritingTask getTask(Long taskId) {
        return writingTaskRepository.findById(taskId)
                .orElseThrow(() -> new IllegalArgumentException("Writing task not found"));
    }

    /**
     * 获取所有写作任务。
     */
    public List<WritingTask> getAllTasks() {
        return writingTaskRepository.findAll();
    }

    /**
     * 获取任务进度详情。
     *
     * @param taskId 任务ID
     * @return 进度详情（解析后的JSON）
     */
    public Map<String, Object> getTaskProgress(Long taskId) {
        WritingTask task = getTask(taskId);
        try {
            return objectMapper.readValue(task.getProgress(), Map.class);
        } catch (Exception e) {
            return Map.of("error", "Failed to parse progress data");
        }
    }

    /**
     * 更新任务状态。
     */
    @Transactional
    public WritingTask updateTaskStatus(Long taskId, WritingTask.TaskStatus status) {
        WritingTask task = getTask(taskId);
        task.setStatus(status);
        return writingTaskRepository.save(task);
    }

    /**
     * 删除写作任务。
     */
    @Transactional
    public void deleteTask(Long taskId) {
        writingTaskRepository.deleteById(taskId);
    }

    /**
     * 继续生成下一个章节。
     */
    @Transactional
    public String generateNextSection(Long taskId) {
        WritingTask task = getTask(taskId);

        try {
            Map<String, Object> progress = objectMapper.readValue(task.getProgress(), Map.class);
            int currentIndex = (int) progress.get("currentSectionIndex");
            List<Map<String, Object>> sections = (List<Map<String, Object>>) progress.get("sections");

            // 查找下一个未完成的章节
            int nextIndex = currentIndex;
            for (int i = 0; i < sections.size(); i++) {
                Map<String, Object> section = sections.get((currentIndex + i) % sections.size());
                if (!"completed".equals(section.get("status"))) {
                    nextIndex = (currentIndex + i) % sections.size();
                    break;
                }
            }

            return generateSection(taskId, nextIndex);

        } catch (Exception e) {
            throw new RuntimeException("Failed to generate next section: " + e.getMessage(), e);
        }
    }
}