package com.example.literature.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * 写作任务实体。
 */
@Entity
@Table(name = "writing_task")
public class WritingTask {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "outline_id", nullable = false)
    private Outline outline;

    @ElementCollection
    @CollectionTable(name = "task_literature_ids", joinColumns = @JoinColumn(name = "task_id"))
    @Column(name = "literature_id")
    private List<Long> literatureIds = new ArrayList<>();

    @Lob
    @Column(columnDefinition = "TEXT")
    private String progress; // JSON格式的进度数据

    @Column(name = "current_section")
    private String currentSection;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TaskStatus status = TaskStatus.PLANNING;

    @Column(name = "created_at")
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // 任务状态枚举
    public enum TaskStatus {
        PLANNING, IN_PROGRESS, COMPLETED, PAUSED
    }

    // 构造函数
    public WritingTask() {
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    public WritingTask(Outline outline, List<Long> literatureIds) {
        this();
        this.outline = outline;
        this.literatureIds = literatureIds;
        this.status = TaskStatus.PLANNING;
    }

    // 更新时间的预持久化回调
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    // getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Outline getOutline() {
        return outline;
    }

    public void setOutline(Outline outline) {
        this.outline = outline;
    }

    public List<Long> getLiteratureIds() {
        return literatureIds;
    }

    public void setLiteratureIds(List<Long> literatureIds) {
        this.literatureIds = literatureIds;
    }

    public String getProgress() {
        return progress;
    }

    public void setProgress(String progress) {
        this.progress = progress;
    }

    public String getCurrentSection() {
        return currentSection;
    }

    public void setCurrentSection(String currentSection) {
        this.currentSection = currentSection;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}