package com.valencia.taskflow.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.valencia.taskflow.entity.Task;
import com.valencia.taskflow.exception.TaskNotFoundException;
import com.valencia.taskflow.repository.TaskRepository;

@Service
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
		return taskRepository.save(task);
	}
	
	public void deleteTask(Long id) {
	    taskRepository.deleteById(id);
	}
}
