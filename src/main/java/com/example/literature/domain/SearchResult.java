package com.example.literature.domain;

import jakarta.persistence.*;
import java.time.LocalDateTime;

/**
 * 搜索结果实体。
 */
@Entity
@Table(name = "search_result")
public class SearchResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String query;

    @Enumerated(EnumType.STRING)
    private SearchSource source;

    @Column(nullable = false)
    private String title;

    private String authors;

    @Column(length = 2000)
    private String abstractText;

    private String url;

    @Column(nullable = false)
    private boolean accessible = true;

    @Column(nullable = false)
    private boolean notified = false;

    @Column(name = "searched_at")
    private LocalDateTime searchedAt;

    // 搜索来源枚举
    public enum SearchSource {
        PUBMED, ARXIV, GOOGLE_SCHOLAR, IEEE, ACM, OTHER
    }

    // 构造函数
    public SearchResult() {
        this.searchedAt = LocalDateTime.now();
    }

    public SearchResult(String query, SearchSource source, String title, String authors,
                       String abstractText, String url, boolean accessible) {
        this();
        this.query = query;
        this.source = source;
        this.title = title;
        this.authors = authors;
        this.abstractText = abstractText;
        this.url = url;
        this.accessible = accessible;
    }

    // getters and setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getQuery() {
        return query;
    }

    public void setQuery(String query) {
        this.query = query;
    }

    public SearchSource getSource() {
        return source;
    }

    public void setSource(SearchSource source) {
        this.source = source;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getAuthors() {
        return authors;
    }

    public void setAuthors(String authors) {
        this.authors = authors;
    }

    public String getAbstractText() {
        return abstractText;
    }

    public void setAbstractText(String abstractText) {
        this.abstractText = abstractText;
    }

    public String getUrl() {
        return url;
    }

    public void setUrl(String url) {
        this.url = url;
    }

    public boolean isAccessible() {
        return accessible;
    }

    public void setAccessible(boolean accessible) {
        this.accessible = accessible;
    }

    public boolean isNotified() {
        return notified;
    }

    public void setNotified(boolean notified) {
        this.notified = notified;
    }

    public LocalDateTime getSearchedAt() {
        return searchedAt;
    }

    public void setSearchedAt(LocalDateTime searchedAt) {
        this.searchedAt = searchedAt;
    }
}