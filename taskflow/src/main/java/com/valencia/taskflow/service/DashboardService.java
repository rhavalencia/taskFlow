package com.valencia.taskflow.service;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.valencia.taskflow.entity.TaskStatus;
import com.valencia.taskflow.repository.TaskRepository;

@Service
@Transactional(readOnly = true)
public class DashboardService {

	private final TaskRepository taskRepository;

	public DashboardService(TaskRepository taskRepository) {
		this.taskRepository = taskRepository;
	}

	public long getTotalTasks() {
		return taskRepository.count();
	}

	public long getPendingTasks() {
		return taskRepository.countByStatus(TaskStatus.TODO);
	}

	public long getCompletedTasks() {
		return taskRepository.countByStatus(TaskStatus.COMPLETED);
	}
}
