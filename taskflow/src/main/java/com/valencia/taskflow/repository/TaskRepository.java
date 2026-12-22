package com.valencia.taskflow.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.valencia.taskflow.entity.Task;

public interface TaskRepository extends JpaRepository<Task, Long>{
	
	long countByStatus(String status);
}
