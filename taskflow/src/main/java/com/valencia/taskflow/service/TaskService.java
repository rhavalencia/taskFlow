package com.valencia.taskflow.service;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.valencia.taskflow.entity.Task;
import com.valencia.taskflow.entity.TaskStatus;
import com.valencia.taskflow.exception.TaskNotFoundException;
import com.valencia.taskflow.repository.TaskRepository;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional
public class TaskService {
	private final TaskRepository taskRepository;

	public TaskService(TaskRepository taskRepository) {
		this.taskRepository = taskRepository;
	}

	public Task createTask(Task task) {
		return taskRepository.save(task);
	}

	public List<Task> getAllTasks() {
		return taskRepository.findAll();
	}

	public Task getTaskById(Long id) {
		return taskRepository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
	}

	public Task updateTask(Task task) {

		Task existingTask = getTaskById(task.getId());

		existingTask.setTitle(task.getTitle());
		existingTask.setDescription(task.getDescription());
		existingTask.setStatus(task.getStatus());
		existingTask.setDueDate(task.getDueDate());

		return existingTask;
	}

	public void deleteTask(Long id) {

		Task existingTask = getTaskById(id);

		taskRepository.delete(existingTask);
	}

	// Filtering

	public List<Task> searchTasks(String keyword, TaskStatus status) {

		if (keyword != null && !keyword.isBlank() && status != null) {
			return taskRepository.findByTitleContainingIgnoreCaseAndStatus(keyword, status);
		} else if (keyword != null && !keyword.isBlank()) {
			return taskRepository.findByTitleContainingIgnoreCase(keyword);
		} else if (status != null) {
			return taskRepository.findByStatus(status);
		} else {
			return taskRepository.findAll();
		}

	}

	public Page<Task> searchTasks(String keyword, TaskStatus status, Pageable pageable) {

		if (keyword != null && !keyword.isBlank() && status != null) {

			return taskRepository.findByTitleContainingIgnoreCaseAndStatus(keyword, status, pageable);

		} else if (keyword != null && !keyword.isBlank()) {

			return taskRepository.findByTitleContainingIgnoreCase(keyword, pageable);

		} else if (status != null) {

			return taskRepository.findByStatus(status, pageable);

		} else {

			return taskRepository.findAll(pageable);
		}
	}


}
