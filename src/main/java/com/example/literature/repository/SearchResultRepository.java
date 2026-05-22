package com.example.literature.repository;

import com.example.literature.domain.SearchResult;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface SearchResultRepository extends JpaRepository<SearchResult, Long> {

    List<SearchResult> findByQuery(String query);

    List<SearchResult> findBySource(SearchResult.SearchSource source);

    List<SearchResult> findByAccessible(boolean accessible);

    List<SearchResult> findByNotified(boolean notified);

    List<SearchResult> findByTitleContainingIgnoreCase(String title);

    List<SearchResult> findByAuthorsContainingIgnoreCase(String author);
}