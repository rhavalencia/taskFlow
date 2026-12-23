package com.valencia.taskflow.service;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.valencia.taskflow.entity.Task;
import com.valencia.taskflow.entity.TaskStatus;
import com.valencia.taskflow.exception.TaskNotFoundException;
import com.valencia.taskflow.repository.TaskRepository;


@Service
public class TaskService {
	private final TaskRepository taskRepository;

	public TaskService(TaskRepository taskRepository) {
		this.taskRepository = taskRepository;
	}
	
	@Transactional
	public Task createTask(Task task) {
		return taskRepository.save(task);
	}

	@Transactional(readOnly = true)
	public Task getTaskById(Long id) {
		return taskRepository.findById(id).orElseThrow(() -> new TaskNotFoundException(id));
	}
	
	@Transactional
	public Task updateTask(Task task) {

		Task existingTask = getTaskById(task.getId());

		existingTask.setTitle(task.getTitle());
		existingTask.setDescription(task.getDescription());
		existingTask.setStatus(task.getStatus());
		existingTask.setDueDate(task.getDueDate());
		existingTask.setPriority(task.getPriority());
		
		return existingTask;
	}
	
	@Transactional
	public void deleteTask(Long id) {

		Task existingTask = getTaskById(id);

		taskRepository.delete(existingTask);
	}
	
	@Transactional(readOnly = true)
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
