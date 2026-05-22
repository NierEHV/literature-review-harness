package com.example.literature.repository;

import com.example.literature.domain.Literature;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.List;

public interface LiteratureRepository extends JpaRepository<Literature, Long> {

    List<Literature> findByTagsContaining(String tag);

    List<Literature> findByCategory(String category);

    @Query("SELECT l FROM Literature l WHERE :tag MEMBER OF l.tags")
    List<Literature> findByTag(@Param("tag") String tag);

    @Query("SELECT DISTINCT l FROM Literature l JOIN l.tags t WHERE t IN :tags")
    List<Literature> findByTagsIn(@Param("tags") List<String> tags);
}