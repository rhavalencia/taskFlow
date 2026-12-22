package com.valencia.taskflow.service;

import org.springframework.stereotype.Service;

import com.valencia.taskflow.repository.TaskRepository;

@Service
public class DashboardService {

	private final TaskRepository taskRepository;

	public DashboardService(TaskRepository taskRepository) {
		this.taskRepository = taskRepository;
	}

	public long getTotalTasks() {
		return taskRepository.count();
	}

	public long getPendingTasks() {
		return taskRepository.countByStatus("TODO");
	}

	public long getCompletedTasks() {
		return taskRepository.countByStatus("COMPLETED");
	}
}
