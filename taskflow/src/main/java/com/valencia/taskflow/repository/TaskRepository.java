package com.valencia.taskflow.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import com.valencia.taskflow.entity.Task;
import com.valencia.taskflow.entity.TaskStatus;

public interface TaskRepository extends JpaRepository<Task, Long> {

	long countByStatus(TaskStatus status);

	List<Task> findByStatus(TaskStatus status);

	List<Task> findByTitleContainingIgnoreCase(String title);
	
	List<Task> findByTitleContainingIgnoreCaseAndStatus(String title, TaskStatus status);

	Page<Task> findByStatus(TaskStatus status, Pageable pageable);
	
	Page<Task> findByTitleContainingIgnoreCase(String title, Pageable pageable);
	
	Page<Task> findByTitleContainingIgnoreCaseAndStatus(String title, TaskStatus status, Pageable pageable);
}
