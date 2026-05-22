package com.example.literature.repository;

import com.example.literature.domain.Outline;
import com.example.literature.domain.WritingTask;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface WritingTaskRepository extends JpaRepository<WritingTask, Long> {

    List<WritingTask> findByOutline(Outline outline);

    List<WritingTask> findByStatus(WritingTask.TaskStatus status);

    List<WritingTask> findByCurrentSection(String section);
}