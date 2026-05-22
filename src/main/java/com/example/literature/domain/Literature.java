package com.example.literature.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

/**
 * 文献实体。
 */
@Entity
@Table(name = "literature")
public class Literature {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @ElementCollection
    @CollectionTable(name = "literature_authors", joinColumns = @JoinColumn(name = "literature_id"))
    @Column(name = "author")
    private Set<String> authors = new HashSet<>();

    @Column(length = 2000)
    private String abstractText;

    @Column(name = "file_path")
    private String filePath;

    @Column(name = "upload_time")
    private LocalDateTime uploadTime;

    @ElementCollection
    @CollectionTable(name = "literature_tags", joinColumns = @JoinColumn(name = "literature_id"))
    @Column(name = "tag")
    private Set<String> tags = new HashSet<>();

    private String category;

    // 构造函数
    public Literature() {
        this.uploadTime = LocalDateTime.now();
    }

    public Literature(String title, Set<String> authors, String abstractText, String filePath) {
        this();
        this.title = title;
        this.authors = authors;
        this.abstractText = abstractText;
        this.filePath = filePath;
    }

    // getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public Set<String> getAuthors() {
        return authors;
    }

    public void setAuthors(Set<String> authors) {
        this.authors = authors;
    }

    public String getAbstractText() {
        return abstractText;
    }

    public void setAbstractText(String abstractText) {
        this.abstractText = abstractText;
    }

    public String getFilePath() {
        return filePath;
    }

    public void setFilePath(String filePath) {
        this.filePath = filePath;
    }

    public LocalDateTime getUploadTime() {
        return uploadTime;
    }

    public void setUploadTime(LocalDateTime uploadTime) {
        this.uploadTime = uploadTime;
    }

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        this.tags = tags;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }
}